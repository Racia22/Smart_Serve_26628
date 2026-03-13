package auca.ac.smartServe.repository;

import auca.ac.smartServe.model.User;
import auca.ac.smartServe.model.Location;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // Location-based queries
    Page<User> findByLocation(Location location, Pageable pageable);
    
    // Custom village/province searches should now be done by joining location and checking name/code or type
    @Query("SELECT u FROM User u WHERE u.location.name = :villageName AND u.location.type = 'VILLAGE'")
    Page<User> findByVillageName(@Param("villageName") String villageName, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.location.code = :villageCode AND u.location.type = 'VILLAGE'")
    Page<User> findByVillageCode(@Param("villageCode") String villageCode, Pageable pageable);

    @Query("SELECT u FROM User u JOIN u.location v JOIN v.parent c JOIN c.parent se JOIN se.parent d JOIN d.parent p WHERE p.name = :provinceName AND p.type = 'PROVINCE'")
    Page<User> findByProvinceName(@Param("provinceName") String provinceName, Pageable pageable);

    @Query("SELECT u FROM User u JOIN u.location v JOIN v.parent c JOIN c.parent se JOIN se.parent d JOIN d.parent p WHERE p.code = :provinceCode AND p.type = 'PROVINCE'")
    Page<User> findByProvinceCode(@Param("provinceCode") String provinceCode, Pageable pageable);

    @Query("SELECT u FROM User u JOIN u.location v JOIN v.parent c JOIN c.parent se JOIN se.parent d JOIN d.parent p WHERE u.role = 'PROVIDER' AND p.name = :provinceName")
    Page<User> findProvidersByProvinceName(@Param("provinceName") String provinceName, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.role = 'PROVIDER' AND u.location.name = :villageName AND u.location.type = 'VILLAGE'")
    Page<User> findProvidersByVillageName(@Param("villageName") String villageName, Pageable pageable);
}
