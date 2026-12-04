package com.acme.motus;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MotusApplicationTests {

    @Test
    void applicationClassIsConfiguredWithBootAndAuditing() {
        assertNotNull(MotusApplication.class.getAnnotation(SpringBootApplication.class));
        assertNotNull(MotusApplication.class.getAnnotation(EnableJpaAuditing.class));
    }

    /**
     * Full context test. It needs a reachable MySQL instance, so it only runs
     * when the environment variable MOTUS_IT=true is defined.
     */
    @Nested
    @SpringBootTest
    @EnabledIfEnvironmentVariable(named = "MOTUS_IT", matches = "true")
    class ContextLoads {

        @Test
        void contextLoads() {
            // Context startup is the assertion.
        }
    }
}
