package io.github.miskaminkkinen.server.food;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRepository extends JpaRepository<Food, Long> {
    boolean existsBySource(String source);
}
