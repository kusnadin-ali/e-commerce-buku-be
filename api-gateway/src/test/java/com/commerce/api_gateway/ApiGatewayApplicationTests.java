package com.commerce.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"eureka.client.enabled=false",
		"spring.cloud.discovery.enabled=false" // Mematikan pencarian service discovery saat test
})
class ApiGatewayApplicationTests {

	@Test
	void contextLoads() {
		// Test ini hanya memastikan aplikasi bisa startup dengan sukses
	}

}