package com.tcs.ilp.loanverse.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.postgresql.PGConnection;
import org.postgresql.largeobject.LargeObject;
import org.postgresql.largeobject.LargeObjectManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Stores and retrieves binary data using PostgreSQL large objects.
 * Entity fields store only the OID (as string); this service handles the blob.
 */
@Service
public class LargeObjectService {

    private static final Logger log = LoggerFactory.getLogger(LargeObjectService.class);
    private final DataSource dataSource;

    public LargeObjectService(@Qualifier("postgresDataSource") DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Create a large object from the given input stream. Caller is responsible for closing the stream.
     *
     * @return the OID of the created large object
     */
    public long createFromStream(InputStream in) throws IOException {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PGConnection pgConn = conn.unwrap(PGConnection.class);
                LargeObjectManager lom = pgConn.getLargeObjectAPI();
                long oid = lom.createLO(LargeObjectManager.READWRITE);
                try (LargeObject lo = lom.open(oid, LargeObjectManager.READWRITE)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        lo.write(buf, 0, n);
                    }
                }
                conn.commit();
                log.info("Created large object OID={} in database", oid);
                return oid;
            } catch (Exception e) {
                conn.rollback();
                throw new IOException("Failed to create large object", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (java.sql.SQLException e) {
            throw new IOException("Database error", e);
        }
    }

    /**
     * Create a large object from multiple byte arrays (e.g. multiple file contents).
     * Zips them into a single blob and stores as one LO.
     *
     * @param entries list of (filename, content) pairs
     * @return OID of the single large object containing the zip
     */
    public long createFromMultipleFiles(List<ZipEntrySpec> entries) throws IOException {
        ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(zipOut)) {
            for (ZipEntrySpec entry : entries) {
                zos.putNextEntry(new ZipEntry(entry.getFileName()));
                zos.write(entry.getContent());
                zos.closeEntry();
            }
        }
        return createFromStream(new ByteArrayInputStream(zipOut.toByteArray()));
    }

    /**
     * Open a large object for reading.
     * Caller must close the returned stream.
     */
//    public InputStream openForRead(long oid) throws IOException {
//        try {
//            Connection conn = dataSource.getConnection();
//            if (!largeObjectExists(conn, oid)) {
//                try { conn.close(); } catch (java.sql.SQLException ignored) {}
//                throw new IOException("Large object OID " + oid + " not found in pg_largeobject. "
//                    + "Ensure the application uses the same database as your SQL client (check spring.datasource.postgres.url).");
//            }
//            PGConnection pgConn = conn.unwrap(PGConnection.class);
//            LargeObjectManager lom = pgConn.getLargeObjectAPI();
//            LargeObject lo = lom.open(oid, LargeObjectManager.READ);
//            return new FilterInputStream(lo.getInputStream()) {
//                @Override
//                public void close() throws IOException {
//                    try {
//                        super.close();
//                    } finally {
//                        try {
//                            lo.close();
//                        } catch (java.sql.SQLException e) {
//                            throw new IOException("Failed to close large object", e);
//                        }
//                        try {
//                            conn.close();
//                        } catch (java.sql.SQLException e) {
//                            throw new IOException("Failed to close connection", e);
//                        }
//                    }
//                }
//            };
//        } catch (IOException e) {
//            throw e;
//        } catch (java.sql.SQLException e) {
//            throw new IOException("Failed to open large object " + oid + ": " + e.getMessage(), e);
//        }
//    }
    public InputStream openForRead(long oid) throws IOException {
        try {
            Connection conn = dataSource.getConnection();
            conn.setAutoCommit(false); // <-- REQUIRED for LO API
            try {
                if (!largeObjectExists(conn, oid)) {
                    try { conn.setAutoCommit(true); } catch (java.sql.SQLException ignored) {}
                    try { conn.close(); } catch (java.sql.SQLException ignored) {}
                    throw new IOException("Large object OID " + oid + " not found in pg_largeobject. "
                            + "Ensure the application uses the same database as your SQL client (check spring.datasource.postgres.url).");
                }

                PGConnection pgConn = conn.unwrap(PGConnection.class);
                LargeObjectManager lom = pgConn.getLargeObjectAPI();
                LargeObject lo = lom.open(oid, LargeObjectManager.READ);

                InputStream loStream = lo.getInputStream();

                return new FilterInputStream(loStream) {
                    @Override
                    public void close() throws IOException {
                        try {
                            super.close();
                            // Commit the LO read transaction
                            try {
                                conn.commit();
                            } catch (java.sql.SQLException e) {
                                throw new IOException("Failed to commit LO read transaction", e);
                            }
                        } finally {
                            try {
                                lo.close();
                            } catch (java.sql.SQLException e) {
                                throw new IOException("Failed to close large object", e);
                            }
                            try {
                                conn.setAutoCommit(true);
                            } catch (java.sql.SQLException ignored) { }
                            try {
                                conn.close();
                            } catch (java.sql.SQLException e) {
                                throw new IOException("Failed to close connection", e);
                            }
                        }
                    }
                };
            } catch (IOException e) {
                try { conn.rollback(); } catch (java.sql.SQLException ignored) {}
                try { conn.setAutoCommit(true); } catch (java.sql.SQLException ignored) {}
                try { conn.close(); } catch (java.sql.SQLException ignored) {}
                throw e;
            } catch (java.sql.SQLException e) {
                try { conn.rollback(); } catch (java.sql.SQLException ignored) {}
                try { conn.setAutoCommit(true); } catch (java.sql.SQLException ignored) {}
                try { conn.close(); } catch (java.sql.SQLException ignored) {}
                throw new IOException("Failed to open large object " + oid + ": " + e.getMessage(), e);
            }
        } catch (java.sql.SQLException e) {
            throw new IOException("Database error while opening LO " + oid, e);
        }
    }

    /** Check if the given OID exists in pg_largeobject (using the same connection/DB as the app). */
    private boolean largeObjectExists(Connection conn, long oid) throws java.sql.SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM pg_largeobject WHERE loid = ? LIMIT 1")) {
            ps.setLong(1, oid);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Delete a large object by OID.
     */
    public void delete(long oid) {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PGConnection pgConn = conn.unwrap(PGConnection.class);
                LargeObjectManager lom = pgConn.getLargeObjectAPI();
                lom.delete(oid);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete large object " + oid, e);
        }
    }

    public static final class ZipEntrySpec {
        private final String fileName;
        private final byte[] content;

        public ZipEntrySpec(String fileName, byte[] content) {
            this.fileName = fileName;
            this.content = content;
        }

        public String getFileName() {
            return fileName;
        }

        public byte[] getContent() {
            return content;
        }
    }
}
