package com.shopsphere_client_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    properties = {
        "eureka.client.enabled=false",
        "spring.cloud.config.enabled=false"
    }
)
class ClientServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}