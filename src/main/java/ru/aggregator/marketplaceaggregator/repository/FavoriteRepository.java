package ru.aggregator.marketplaceaggregator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.aggregator.marketplaceaggregator.entity.Favorite;
import ru.aggregator.marketplaceaggregator.entity.Product;
import ru.aggregator.marketplaceaggregator.entity.User;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long>{

    List<Favorite> findByUser(User user);

    boolean existsByUserAndProduct(User user, Product product);

    Optional<Favorite> findByUserAndProduct(User user, Product product);

    void deleteByUserAndProduct(User user, Product product);
}
