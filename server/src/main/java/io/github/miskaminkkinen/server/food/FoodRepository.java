package io.github.miskaminkkinen.server.food;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {
    boolean existsBySource(String source);

    @Query(value = """
            SELECT * FROM foods
            WHERE NOT EXISTS (
                    SELECT 1
                    FROM unnest(string_to_array(lower(trim(:q)), ' ')) AS word
                    WHERE lower(name || ' ' || coalesce(brand, '')) NOT LIKE '%' || word || '%'
                    )
            ORDER BY
               CASE WHEN name ILIKE :q || '%' THEN 0 ELSE 1 END,
               LENGTH(name),
               name
            Limit 20
            """, nativeQuery = true)
    List<Food> search (@Param("q") String q);

}
