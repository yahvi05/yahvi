package com.xeno.crm.repository;

import com.xeno.crm.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findByGender(String gender);
    List<Product> findByBaseColour(String baseColour);
    List<Product> findByUsage(String usage);

    @Query("SELECT p FROM Product p WHERE " +
           "(:gender IS NULL OR p.gender = :gender) AND " +
           "(:colour IS NULL OR p.baseColour = :colour) AND " +
           "(:usage IS NULL OR p.usage = :usage) AND " +
           "(:category IS NULL OR p.masterCategory = :category) AND " +
           "(:articleType IS NULL OR p.articleType = :articleType)")
    List<Product> findByFilters(
        @Param("gender") String gender,
        @Param("colour") String colour,
        @Param("usage") String usage,
        @Param("category") String category,
        @Param("articleType") String articleType
    );

    @Query(value = "SELECT * FROM products WHERE " +
           "(:gender IS NULL OR gender = :gender) AND " +
           "(:colour IS NULL OR base_colour = :colour) AND " +
           "(:usage IS NULL OR usage = :usage) " +
           "ORDER BY RANDOM() LIMIT :lim", nativeQuery = true)
    List<Product> findRandomMatching(
        @Param("gender") String gender,
        @Param("colour") String colour,
        @Param("usage") String usage,
        @Param("lim") int limit
    );
}
