package ru.aggregator.marketplaceaggregator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.aggregator.marketplaceaggregator.entity.PriceHistory;
import ru.aggregator.marketplaceaggregator.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    List<PriceHistory> findByProductOrderByRecordedAtDesc(Product product);

    List<PriceHistory> findByProductAndRecordedAtAfterOrderByRecordedAtAsc(Product product, LocalDateTime dateTime);

    Optional<PriceHistory> findFirstByProductOrderByRecordedAtDesc(Product product);

    long countByProduct(Product product);

    @Query("SELECT MIN(ph.price) FROM PriceHistory ph WHERE ph.product = :product")
    Optional<BigDecimal> findMinPriceByProduct(@Param("product") Product product);

    @Query("SELECT MAX(ph.price) FROM PriceHistory ph WHERE ph.product = :product")
    Optional<BigDecimal> findMaxPriceByProduct(@Param("product") Product product);

    @Query("SELECT AVG(ph.price) FROM PriceHistory ph " +
            "WHERE ph.product = :product " +
            "AND ph.recordedAt BETWEEN :startDate AND :endDate")
    Optional<BigDecimal> findAveragePriceBetweenDates(
            @Param("product") Product product,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("DELETE FROM PriceHistory ph WHERE ph.recordedAt < :dateTime")
    int deleteByRecordedAtBefore(@Param("dateTime") LocalDateTime dateTime);
}
