package ru.aggregator.marketplaceaggregator.config;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
public abstract class AbstractIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_marketplace_aggregator")
            .withUsername("test")
            .withPassword("test");


    @DynamicPropertySource
    static void postgresqlProperties(DynamicPropertyRegistry registry) {
        // JDBC URL для подключения к Testcontainers PostgreSQL
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);

        // Имя пользователя PostgreSQL
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);

        // Пароль PostgreSQL
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);

        // Flyway применит миграции к тестовой БД автоматически
        registry.add("spring.flyway.enabled", () -> "true");
    }
}
