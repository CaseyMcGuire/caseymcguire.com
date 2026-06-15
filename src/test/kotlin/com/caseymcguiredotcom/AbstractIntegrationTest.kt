package com.caseymcguiredotcom

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.context.TestPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

/**
 * Base class for integration tests that need a real database.
 *
 * Boots the full Spring context against a disposable PostgreSQL container started
 * by Testcontainers. The container is launched once per test JVM (the singleton
 * pattern below) and shared across every test class that extends this one, so the
 * Docker image is only pulled/started a single time. It is never stopped
 * explicitly — Testcontainers' Ryuk reaper disposes of it automatically when the
 * JVM exits, which is what makes it "disposable": every test run gets a clean,
 * throwaway database and nothing is left running afterwards.
 *
 * Flyway runs the real migrations from `src/main/resources/db/migration` against
 * the fresh container on context startup, so the schema under test matches
 * production.
 *
 * Note: this codebase's [com.caseymcguiredotcom.config.DatabaseConfiguration]
 * builds the jOOQ `DSLContext` from a raw JDBC connection that lives outside
 * Spring's transaction manager, so Spring's `@Transactional` rollback does NOT
 * roll back writes made through repositories. Tests should therefore make their
 * own data unique or clean up after themselves rather than relying on rollback.
 */
@SpringBootTest
@TestPropertySource(
  properties = [
    // The root application.properties wires these to environment variables that
    // only exist at runtime (injected by `bootRun` from .env). Supply inert test
    // values here so the context can start without a populated environment.
    // Unlike a src/test/resources/application.properties, @TestPropertySource
    // outranks the root file:./application.properties.
    "tmdb_api_key=test",
    "spring.ai.anthropic.api-key=test",
    "spring.ai.openai.api-key=test",
    "spring.ai.google.genai.api-key=test",
  ]
)
abstract class AbstractIntegrationTest {

  companion object {
    @JvmStatic
    private val postgres: PostgreSQLContainer<*> =
      PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine"))
        .also { it.start() }

    /**
     * Point Spring at the container. These three properties drive both the
     * autoconfigured DataSource (used by Flyway and JPA) and the jOOQ DSLContext
     * bean, which reads `spring.datasource.*` directly. Dynamic properties take
     * precedence over the root application.properties.
     */
    @JvmStatic
    @DynamicPropertySource
    fun datasourceProperties(registry: DynamicPropertyRegistry) {
      registry.add("spring.datasource.url", postgres::getJdbcUrl)
      registry.add("spring.datasource.username", postgres::getUsername)
      registry.add("spring.datasource.password", postgres::getPassword)
    }
  }
}