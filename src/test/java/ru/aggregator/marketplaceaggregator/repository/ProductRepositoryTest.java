package ru.aggregator.marketplaceaggregator.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import ru.aggregator.marketplaceaggregator.config.AbstractIntegrationTest;
import ru.aggregator.marketplaceaggregator.entity.Product;
import ru.aggregator.marketplaceaggregator.enums.Marketplace;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class ProductRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    private Product ozonProduct;
    private Product wildberriesProduct;

    /**
     * Подготовка тестовых данных перед каждым тестом.
     */
    @BeforeEach
    void setUp() {
        // Создаём товар с Ozon
        ozonProduct = Product.builder()
                .name("iPhone 15 Pro Max 256GB")
                .externalId("1185260078")
                .marketplace(Marketplace.OZON)
                .url("https://www.ozon.ru/product/apple-smartfon-iphone-15-pro-max-sim-esim-8-512-gb-belyy-1185260078/?at=QktJPlo3Pcxn7VNpHkGmklXU6yM2kMTZALjloUJEW6wD")
                .imageUrl("https://ir.ozone.ru/s3/multimedia-1-e/wc1000/7669833170.jpg")
                .build();

        // Создаём товар с Wildberries
        wildberriesProduct = Product.builder()
                .name("Samsung Galaxy S24 Ultra")
                .externalId("271648330")
                .marketplace(Marketplace.WILDBERRIES)
                .url("https://www.wildberries.ru/catalog/271648330/detail.aspx")
                .imageUrl("https://basket-17.wbbasket.ru/vol2716/part271648/271648330/images/big/2.webp")
                .build();

        // Сохраняем товары в БД
        productRepository.save(ozonProduct);
        productRepository.save(wildberriesProduct);
    }

    /**
     Очистка БД после каждого теста.
     */
    @AfterEach
    void tearDown() {
        productRepository.deleteAll();
    }

    // ========================================
    // ТЕСТЫ
    // ========================================

    @Test
    @DisplayName("findByMarketplaceAndExternalId: должен найти товар по marketplace и externalId")
    void testFindByMarketplaceAndExternalId_Found() {
        // Act: Ищем товар с Ozon по externalId
        Optional<Product> result = productRepository.findByMarketplaceAndExternalId(
                Marketplace.OZON,
                "1185260078"
        );

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("iPhone 15 Pro Max 256GB");
        assertThat(result.get().getMarketplace()).isEqualTo(Marketplace.OZON);
        assertThat(result.get().getExternalId()).isEqualTo("1185260078");
    }

    @Test
    @DisplayName("findByMarketplaceAndExternalId: должен вернуть Optional.empty() если товар не найден")
    void testFindByMarketplaceAndExternalId_NotFound() {
        Optional<Product> result = productRepository.findByMarketplaceAndExternalId(
                Marketplace.OZON,
                "nonexistent"
        );

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByMarketplaceAndExternalId: товары с одинаковым externalId на разных маркетплейсах — разные")
    void testFindByMarketplaceAndExternalId_DifferentMarketplaces() {
        // Arrange: Создаём товар с тем же externalId, но на другом маркетплейсе
        Product wbProduct = Product.builder()
                .name("iPhone 15 на Wildberries")
                .externalId("1185260078")  // Тот же externalId, что у ozonProduct
                .marketplace(Marketplace.WILDBERRIES)
                .url("https://www.wildberries.ru/catalog/1185260078/detail.aspx")
                .build();
        productRepository.save(wbProduct);

        Optional<Product> ozonResult = productRepository.findByMarketplaceAndExternalId(
                Marketplace.OZON,
                "1185260078"
        );

        Optional<Product> wbResult = productRepository.findByMarketplaceAndExternalId(
                Marketplace.WILDBERRIES,
                "1185260078"
        );

        assertThat(ozonResult).isPresent();
        assertThat(wbResult).isPresent();
        assertThat(ozonResult.get().getId()).isNotEqualTo(wbResult.get().getId());
        assertThat(ozonResult.get().getName()).isEqualTo("iPhone 15 Pro Max 256GB");
        assertThat(wbResult.get().getName()).isEqualTo("iPhone 15 на Wildberries");
    }

    @Test
    @DisplayName("findByMarketplace: должен найти все товары конкретного маркетплейса")
    void testFindByMarketplace() {
        Product ozonProduct2 = Product.builder()
                .name("MacBook Pro 14")
                .externalId("111222333")
                .marketplace(Marketplace.OZON)
                .url("https://www.ozon.ru/product/macbook-111222")
                .build();
        productRepository.save(ozonProduct2);

        List<Product> ozonProducts = productRepository.findByMarketplace(Marketplace.OZON);

        assertThat(ozonProducts).hasSize(2);
        assertThat(ozonProducts)
                .extracting(Product::getMarketplace)
                .containsOnly(Marketplace.OZON);
        assertThat(ozonProducts)
                .extracting(Product::getName)
                .containsExactlyInAnyOrder("iPhone 15 Pro Max 256GB", "MacBook Pro 14");
    }

    @Test
    @DisplayName("findByNameContainingIgnoreCase: должен найти товары по подстроке в названии (регистронезависимо)")
    void testFindByNameContainingIgnoreCase() {

        List<Product> results = productRepository.findByNameContainingIgnoreCase("iphone");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("iPhone 15 Pro Max 256GB");
    }

    @Test
    @DisplayName("existsByMarketplaceAndExternalId: должен вернуть true если товар существует")
    void testExistsByMarketplaceAndExternalId_Exists() {
        // Act
        boolean exists = productRepository.existsByMarketplaceAndExternalId(
                Marketplace.OZON,
                "1185260078"
        );

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("findByMarketplaceIn: должен найти товары из нескольких маркетплейсов")
    void testFindByMarketplaceIn() {
        // Act: Ищем товары с Ozon и Wildberries
        List<Product> results = productRepository.findByMarketplaceIn(
                List.of(Marketplace.OZON, Marketplace.WILDBERRIES)
        );

        assertThat(results).hasSize(2);
        assertThat(results)
                .extracting(Product::getMarketplace)
                .containsExactlyInAnyOrder(Marketplace.OZON, Marketplace.WILDBERRIES);
    }

    @Test
    @DisplayName("save: должен корректно сохранить товар с автоинкрементом ID и timestamp'ами")
    void testSave() {
        Product newProduct = Product.builder()
                .name("Xiaomi 14 Pro")
                .externalId("555666777")
                .marketplace(Marketplace.OZON)
                .url("https://www.ozon.ru/product/xiaomi-555666")
                .build();

        Product savedProduct = productRepository.save(newProduct);

        assertThat(savedProduct.getId()).isNotNull();
        assertThat(savedProduct.getCreatedAt()).isNotNull();
        assertThat(savedProduct.getUpdatedAt()).isNotNull();
        assertThat(savedProduct.getCreatedAt()).isEqualTo(savedProduct.getUpdatedAt());
    }
}
