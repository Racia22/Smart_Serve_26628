package auca.ac.smartServe.repository;

import auca.ac.smartServe.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

    Optional<Location> findByCode(String code);
    boolean existsByCode(String code);
    
    List<Location> findByType(Location.LocationType type);
    List<Location> findByParentIsNull();
    

    @Query("SELECT l FROM Location l WHERE l.parent.code = :parentCode")
    List<Location> findByParentCode(@Param("parentCode") String parentCode);

    @Query("SELECT l FROM Location l WHERE LOWER(l.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Location> searchByName(@Param("name") String name);

    @Query("SELECT COUNT(l) FROM Location l WHERE l.parent.id = :parentId")
    long countChildrenByParentId(@Param("parentId") Long parentId);
}
