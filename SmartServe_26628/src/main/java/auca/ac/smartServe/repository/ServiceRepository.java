package auca.ac.smartServe.repository;

import auca.ac.smartServe.model.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface ServiceRepository extends JpaRepository<Service, Long> {

    Page<Service> findByProviderId(Long providerId, Pageable pageable);
    Page<Service> findByCategoryId(Long categoryId, Pageable pageable);

    @Query("""
        SELECT s FROM Service s 
        WHERE s.provider.location.name = :provinceName 
        AND s.provider.location.type = 'PROVINCE'
        AND s.category.id = :categoryId 
        AND s.available = true
        """)
    Page<Service> findAvailableByProvinceAndCategory(
            @Param("provinceName") String provinceName,
            @Param("categoryId") Long categoryId,
            Pageable pageable);

    @Query("""
        SELECT s FROM Service s 
        WHERE s.provider.location.name = :provinceName 
        AND s.provider.location.type = 'PROVINCE'
        AND s.price BETWEEN :min AND :max 
        AND s.available = true
        """)
    Page<Service> findByProvinceAndPriceRange(
            @Param("provinceName") String provinceName,
            @Param("min") BigDecimal min,
            @Param("max") BigDecimal max,
            Pageable pageable);
}
