package ru.aggregator.marketplaceaggregator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.aggregator.marketplaceaggregator.entity.Product;
import ru.aggregator.marketplaceaggregator.enums.Marketplace;

import java.util.List;
import java.util.Optional;

@Repository
public interface  ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByMarketplaceAndExternalId(Marketplace marketplace, String externalId);

    List<Product> findByMarketplace(Marketplace marketplace);

    List<Product> findByNameContainingIgnoreCase(String name);

    boolean existsByMarketplaceAndExternalId(Marketplace marketplace, String externalId);

    @Query("SELECT p FROM Product p WHERE p.marketplace IN :marketplaces")
    List<Product> findByMarketplaceIn(@Param("marketplaces") List<Marketplace> marketplaces);

    @Query("SELECT p FROM Product p WHERE p.createdAt > :dateTime ORDER BY p.createdAt DESC")
    List<Product> findRecentProducts(@Param("dateTime") java.time.LocalDateTime dateTime);
}
