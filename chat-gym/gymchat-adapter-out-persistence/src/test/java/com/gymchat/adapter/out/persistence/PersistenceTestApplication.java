package com.gymchat.adapter.out.persistence;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Contexto mínimo del adaptador de persistencia para los tests de integración. */
@SpringBootApplication
public class PersistenceTestApplication {

  /** PostgreSQL 16 real (Principio II: prohibido H2). */
  @TestConfiguration(proxyBeanMethods = false)
  public static class PostgresContainerConfig {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
      return new PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine"));
    }
  }
}
