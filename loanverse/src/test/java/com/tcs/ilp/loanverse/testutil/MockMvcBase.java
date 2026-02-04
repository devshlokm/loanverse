//
//// src/test/java/com/tcs/ilp/loanverse/testutil/MockMvcBase.java
//package com.tcs.ilp.loanverse.testutil;
//
//import com.tcs.ilp.loanverse.exception.GlobalExceptionHandler;
//import org.junit.jupiter.api.AfterEach;
//import org.mockito.MockitoAnnotations;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//public abstract class MockMvcBase {
//    protected AutoCloseable mocks;
//    protected MockMvc mockMvc;
//
//    protected void init(Object controller, Object... advices) {
//        this.mocks = MockitoAnnotations.openMocks(this);
//        var builder = MockMvcBuilders.standaloneSetup(controller);
//        builder.setControllerAdvice(new GlobalExceptionHandler());
//        for (var a : advices) builder.setControllerAdvice(a);
//        this.mockMvc = builder.build();
//    }
//
//    @AfterEach
//    void tearDownBase() throws Exception {
//        if (mocks != null) mocks.close();
//        TestSecurityUtils.clear();
//    }
//}

// src/test/java/com/tcs/ilp/loanverse/testutil/MockMvcBase.java
package com.tcs.ilp.loanverse.testutil;

import com.tcs.ilp.loanverse.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.AfterEach;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class MockMvcBase {
    protected AutoCloseable mocks;
    protected MockMvc mockMvc;

    protected void init(Object controller, Object... advices) {
        if (controller == null) {
            throw new IllegalArgumentException("controller must not be null");
        }

        this.mocks = MockitoAnnotations.openMocks(this);

        var builder = MockMvcBuilders.standaloneSetup(controller);

        // Merge GlobalExceptionHandler with any additional (non-null) advices
        List<Object> allAdvices = new ArrayList<>();
        allAdvices.add(new GlobalExceptionHandler());

        if (advices != null) {
            for (Object a : advices) {
                if (a != null) allAdvices.add(a);
            }
        }

        builder.setControllerAdvice(allAdvices.toArray(new Object[0]));

        this.mockMvc = builder.build();
    }

    @AfterEach
    void tearDownBase() throws Exception {
        if (mocks != null) mocks.close();
        TestSecurityUtils.clear();
    }
}
