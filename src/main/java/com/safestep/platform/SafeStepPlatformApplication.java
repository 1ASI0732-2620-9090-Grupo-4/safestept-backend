package com.safestep.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Bootstrap class for the SafeStep Platform application.
 *
 * <p>Initializes Spring Boot auto-configuration and JPA auditing infrastructure.
 */
@EnableJpaAuditing
@SpringBootApplication
public class SafeStepPlatformApplication {

  /** Starts the SafeStep platform. */
  public static void main(String[] args) {
    SpringApplication.run(SafeStepPlatformApplication.class, args);
  }
}
