package com.pe.yapez_customer.support;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Base para tests de integración que necesitan una base de datos PostgreSQL real.
 *
 * <p>Se reutiliza un único contenedor durante toda la ejecución de la suite (patrón
 * singleton) para no levantar una base de datos por cada clase de test. Las pruebas
 * que extienden esta clase deben llevar {@code @EnabledIf("dockerAvailable")} para
 * omitirse automáticamente si Docker no está disponible.</p>
 */
public abstract class AbstractPostgresIntegrationTest {

    private static final String POSTGRES_IMAGE = "postgres:14";

    private static final class PostgresContainerHolder {

        private static final PostgreSQLContainer<?> INSTANCE = new PostgreSQLContainer<>(POSTGRES_IMAGE)
                .withDatabaseName("yapez")
                .withUsername("mark")
                .withPassword("yapez_pass");

        static {
            INSTANCE.start();
        }
    }

    public static boolean dockerAvailable() {
        return DockerClientFactory.instance().isDockerAvailable();
    }

    @DynamicPropertySource
    static void registerDatabaseProperties(DynamicPropertyRegistry registry) {
        PostgreSQLContainer<?> postgres = PostgresContainerHolder.INSTANCE;

        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.show-sql", () -> "false");
        registry.add("management.tracing.enabled", () -> "false");
    }
}
