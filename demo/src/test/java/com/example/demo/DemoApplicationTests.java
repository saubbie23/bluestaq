package com.example.demo;

import org.junit.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.Assert.assertTrue;

public class DemoApplicationTests {

	@Test
	public void contextLoads() {
		try (ConfigurableApplicationContext context = SpringApplication.run(DemoApplication.class,
				"--server.port=0")) {
			assertTrue(context.isRunning());
		}
	}

}
