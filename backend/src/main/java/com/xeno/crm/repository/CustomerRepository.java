package com.xeno.crm.repository;

import com.xeno.crm.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    List<Customer> findByGender(String gender);
    List<Customer> findByStylePreference(String stylePreference);
    List<Customer> findByColorPreference(String colorPreference);
    List<Customer> findByRecommendedSize(String recommendedSize);
    List<Customer> findByActivityLevel(String activityLevel);

    @Query("SELECT c FROM Customer c WHERE " +
           "(:gender IS NULL OR c.gender = :gender) AND " +
           "(:style IS NULL OR c.stylePreference = :style) AND " +
           "(:color IS NULL OR c.colorPreference = :color) AND " +
           "(:size IS NULL OR c.recommendedSize = :size) AND " +
           "(:activity IS NULL OR c.activityLevel = :activity) AND " +
           "(:minAge IS NULL OR c.age >= :minAge) AND " +
           "(:maxAge IS NULL OR c.age <= :maxAge)")
    List<Customer> findByFilters(
        @Param("gender") String gender,
        @Param("style") String style,
        @Param("color") String color,
        @Param("size") String size,
        @Param("activity") String activity,
        @Param("minAge") Integer minAge,
        @Param("maxAge") Integer maxAge
    );

    @Query("SELECT DISTINCT c.gender FROM Customer c WHERE c.gender IS NOT NULL")
    List<String> findDistinctGenders();

    @Query("SELECT DISTINCT c.stylePreference FROM Customer c WHERE c.stylePreference IS NOT NULL")
    List<String> findDistinctStyles();

    @Query("SELECT DISTINCT c.colorPreference FROM Customer c WHERE c.colorPreference IS NOT NULL")
    List<String> findDistinctColors();

    @Query("SELECT DISTINCT c.recommendedSize FROM Customer c WHERE c.recommendedSize IS NOT NULL")
    List<String> findDistinctSizes();

    @Query("SELECT DISTINCT c.activityLevel FROM Customer c WHERE c.activityLevel IS NOT NULL")
    List<String> findDistinctActivityLevels();
}
