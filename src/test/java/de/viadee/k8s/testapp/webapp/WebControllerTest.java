package de.viadee.k8s.testapp.webapp;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WebControllerTest {

    @Test
    void jdbcUrlHidesCredentialsAndParameters() {
        assertThat(WebController.displayJdbcUrl("jdbc:postgresql://user:secret@db:5432/demo?password=secret"))
                .isEqualTo("jdbc:postgresql://db:5432/demo");
        assertThat(WebController.displayJdbcUrl("jdbc:h2:mem:testapp;PASSWORD=secret"))
                .isEqualTo("jdbc:h2:mem:testapp");
    }
}
