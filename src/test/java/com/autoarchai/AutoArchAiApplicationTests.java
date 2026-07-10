package com.autoarchai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AutoArchAiApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertThat(context).isNotNull();
    }

    @Test
    void healthControllerExists() {
        assertThat(context.containsBean("healthController")).isTrue();
    }

    @Test
    void openApiConfigExists() {
        assertThat(context.containsBean("customOpenAPI")).isTrue();
    }

}
