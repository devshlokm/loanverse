//package com.tcs.ilp.loanverse.config;
//
//import org.springframework.beans.factory.annotation.Qualifier;
////import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
////import org.springframework.boot.autoconfigure.domain.EntityScan;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.context.annotation.*;
//import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
//import org.springframework.jdbc.datasource.DriverManagerDataSource;
//import org.springframework.orm.jpa.*;
//import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
//import org.springframework.transaction.PlatformTransactionManager;
//
//import javax.sql.DataSource;
//import java.util.*;
//
//@Configuration
//public class DataSourceConfig {
//
//    // ---------- Postgres (Business) ----------
//    @Bean(name = "postgresDataSource")
//    @ConfigurationProperties(prefix = "spring.datasource.postgres")
//    public DataSource postgresDataSource() {
//        return new DriverManagerDataSource();
//    }
//
//    @Bean(name = "postgresEntityManagerFactory")
//    public LocalContainerEntityManagerFactoryBean postgresEntityManagerFactory(
//            @Qualifier("postgresDataSource") DataSource ds) {
//        var vendor = new HibernateJpaVendorAdapter();
//        var props = new HashMap<String, Object>();
//        props.put("hibernate.hbm2ddl.auto", "validate"); // schema already present
//        props.put("hibernate.show_sql", "false");
//        props.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
//
//        var emf = new LocalContainerEntityManagerFactoryBean();
//        emf.setDataSource(ds);
//        emf.setPackagesToScan("com.tcs.ilp.loanverse.entity"); // includes all business entities, excludes .otp by separate config below
//        emf.setJpaVendorAdapter(vendor);
//        emf.setJpaPropertyMap(props);
//        emf.setPersistenceUnitName("postgresPU");
//        return emf;
//    }
//
//    @Bean(name = "postgresTransactionManager")
//    public PlatformTransactionManager postgresTransactionManager(
//            @Qualifier("postgresEntityManagerFactory") LocalContainerEntityManagerFactoryBean emf) {
//        return new JpaTransactionManager(Objects.requireNonNull(emf.getObject()));
//    }
//
//    // ---------- H2 (OTP only) ----------
//    @Bean(name = "h2DataSource")
//    @ConfigurationProperties(prefix = "spring.datasource.h2")
//    public DataSource h2DataSource() {
//        return new DriverManagerDataSource();
//    }
//
//    @Bean(name = "h2EntityManagerFactory")
//    public LocalContainerEntityManagerFactoryBean h2EntityManagerFactory(
//            @Qualifier("h2DataSource") DataSource ds) {
//        var vendor = new HibernateJpaVendorAdapter();
//        var props = new HashMap<String, Object>();
//        props.put("hibernate.hbm2ddl.auto", "update"); // H2 in-memory
//        props.put("hibernate.show_sql", "false");
//        props.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
//
//        var emf = new LocalContainerEntityManagerFactoryBean();
//        emf.setDataSource(ds);
//        emf.setPackagesToScan("com.tcs.ilp.loanverse.entity.otp"); // ONLY OTP entities here
//        emf.setJpaVendorAdapter(vendor);
//        emf.setJpaPropertyMap(props);
//        emf.setPersistenceUnitName("h2PU");
//        return emf;
//    }
//
//    @Bean(name = "h2TransactionManager")
//    public PlatformTransactionManager h2TransactionManager(
//            @Qualifier("h2EntityManagerFactory") LocalContainerEntityManagerFactoryBean emf) {
//        return new JpaTransactionManager(Objects.requireNonNull(emf.getObject()));
//    }
//
//    // Repositories bindings
//    @Configuration
//
//    @EnableJpaRepositories(
//            basePackages = "com.tcs.ilp.loanverse.repo",
//            excludeFilters = @ComponentScan.Filter(
//                    type = org.springframework.context.annotation.FilterType.REGEX,
//                    pattern = "com\\.tcs\\.ilp\\.loanverse\\.repo\\.otp\\..*"
//            ),
//            entityManagerFactoryRef = "postgresEntityManagerFactory",
//            transactionManagerRef = "postgresTransactionManager"
//    )
//
//    static class PostgresRepoConfig { }
//
//    @Configuration
//
//    @EnableJpaRepositories(
//            basePackages = "com.tcs.ilp.loanverse.repo.otp",
//            entityManagerFactoryRef = "h2EntityManagerFactory",
//            transactionManagerRef = "h2TransactionManager"
//    )
//
//    static class H2RepoConfig { }
//}


// src/main/java/com/tcs/ilp/loanverse/config/DataSourceConfig.java
package com.tcs.ilp.loanverse.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.*;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.*;

@Configuration
public class DataSourceConfig {

    // ---------- Postgres (Business) ----------
    @Bean(name = "postgresDataSource")
    @Primary
    public DataSource postgresDataSource(org.springframework.core.env.Environment env) {
        var ds = new DriverManagerDataSource();
        ds.setDriverClassName(env.getProperty("spring.datasource.postgres.driver-class-name"));
        ds.setUrl(env.getProperty("spring.datasource.postgres.url"));
        ds.setUsername(env.getProperty("spring.datasource.postgres.username"));
        ds.setPassword(env.getProperty("spring.datasource.postgres.password"));
        return ds;
    }

    @Bean(name = "postgresEntityManagerFactory")
    @Primary
    public LocalContainerEntityManagerFactoryBean postgresEntityManagerFactory(
            @Qualifier("postgresDataSource") DataSource ds) {
        var vendor = new HibernateJpaVendorAdapter();
        var props = new HashMap<String, Object>();
        // Use "validate" after branch has city/state columns (run scripts/migration_branch_city_state.sql once)
        props.put("hibernate.hbm2ddl.auto", "update");
        props.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        props.put("hibernate.show_sql", "false");

        var emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(ds);
        emf.setPackagesToScan("com.tcs.ilp.loanverse.entity"); // ONLY business entities
        emf.setJpaVendorAdapter(vendor);
        emf.setJpaPropertyMap(props);
        emf.setPersistenceUnitName("postgresPU");
        return emf;
    }

    @Bean(name = "postgresTransactionManager")
    @Primary
    public PlatformTransactionManager postgresTransactionManager(
            @Qualifier("postgresEntityManagerFactory") LocalContainerEntityManagerFactoryBean emf) {
        return new JpaTransactionManager(Objects.requireNonNull(emf.getObject()));
    }

    @Configuration
    @EnableJpaRepositories(
            basePackages = "com.tcs.ilp.loanverse.repo",                 // ONLY business repos
            entityManagerFactoryRef = "postgresEntityManagerFactory",
            transactionManagerRef = "postgresTransactionManager"
    )
    static class PostgresRepoConfig { }

    // ---------- H2 (OTP only) ----------
    @Bean(name = "h2DataSource")
    public DataSource h2DataSource(org.springframework.core.env.Environment env) {
        var ds = new DriverManagerDataSource();
        ds.setDriverClassName(env.getProperty("spring.datasource.h2.driver-class-name"));
        ds.setUrl(env.getProperty("spring.datasource.h2.url"));
        ds.setUsername(env.getProperty("spring.datasource.h2.username"));
        ds.setPassword(env.getProperty("spring.datasource.h2.password"));
        return ds;
    }

    @Bean(name = "h2EntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean h2EntityManagerFactory(
            @Qualifier("h2DataSource") DataSource ds) {
        var vendor = new HibernateJpaVendorAdapter();
        var props = new HashMap<String, Object>();
        props.put("hibernate.hbm2ddl.auto", "update"); // in-memory
        props.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        props.put("hibernate.show_sql", "false");

        var emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(ds);
        emf.setPackagesToScan("com.tcs.ilp.loanverse.otp.entity");     // ONLY OTP entities
        emf.setJpaVendorAdapter(vendor);
        emf.setJpaPropertyMap(props);
        emf.setPersistenceUnitName("h2PU");
        return emf;
    }

    @Bean(name = "h2TransactionManager")
    public PlatformTransactionManager h2TransactionManager(
            @Qualifier("h2EntityManagerFactory") LocalContainerEntityManagerFactoryBean emf) {
        return new JpaTransactionManager(Objects.requireNonNull(emf.getObject()));
    }

    @Configuration
    @EnableJpaRepositories(
            basePackages = "com.tcs.ilp.loanverse.otp.repo",             // ONLY OTP repos
            entityManagerFactoryRef = "h2EntityManagerFactory",
            transactionManagerRef = "h2TransactionManager"
    )
    static class H2RepoConfig { }
}
