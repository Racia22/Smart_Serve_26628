package auca.ac.smartServe.controller;

import auca.ac.smartServe.model.Location;
import auca.ac.smartServe.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    @Autowired
    private LocationRepository locationRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody LocationCreateRequest req) {
        try {
            Location location = new Location();
            location.setCode(req.code);
            location.setName(req.name);

            if (req.type == null) {
                return ResponseEntity.badRequest().body("type is required");
            }
            location.setType(req.type);

            // Link parent if provided
            if (req.parentId != null) {
                Long pId = null;
                if (req.parentId instanceof Number) {
                    pId = ((Number) req.parentId).longValue();
                } else if (req.parentId instanceof java.util.Map) {
                    Object idObj = ((java.util.Map<?, ?>) req.parentId).get("id");
                    if (idObj instanceof Number) {
                        pId = ((Number) idObj).longValue();
                    }
                }

                if (pId != null) {
                    Optional<Location> parentOpt = locationRepository.findById(pId);
                    if (parentOpt.isEmpty()) {
                        return ResponseEntity.badRequest().body("parentId not found: " + pId);
                    }
                    Location parent = parentOpt.get();
                    
                    // Validate Hierarchy
                    String error = validateHierarchy(location.getType(), parent);
                    if (error != null) {
                        return ResponseEntity.badRequest().body(error);
                    }
                    
                    location.setParent(parent);
                }
            }
            
            // Ensure non-provinces have a parent
            if (location.getType() != Location.LocationType.PROVINCE && location.getParent() == null) {
                return ResponseEntity.badRequest().body("Location type " + location.getType() + " must have a parentId.");
            }
            // Ensure provinces DON'T have a parent
            if (location.getType() == Location.LocationType.PROVINCE && location.getParent() != null) {
                return ResponseEntity.badRequest().body("PROVINCE cannot have a parent.");
            }

            Location saved = locationRepository.save(location);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating location: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Location> getById(@PathVariable Long id) {
        return locationRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Location> listByType(@RequestParam(required = false) Location.LocationType type) {
        if (type == null) {
            return locationRepository.findAll();
        }
        return locationRepository.findByType(type);
    }

    @GetMapping("/children/{parentId}")
    public ResponseEntity<List<Location>> getChildren(@PathVariable Long parentId) {
        Optional<Location> parent = locationRepository.findById(parentId);
        if (parent.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(parent.get().getChildren());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Location> update(@PathVariable Long id, @RequestBody Location location) {
        return locationRepository.findById(id)
                .map(existing -> {
                    location.setId(id);
                    return ResponseEntity.ok(locationRepository.save(location));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Location> partialUpdate(@PathVariable Long id, @RequestBody java.util.Map<String, Object> updates) {
        return locationRepository.findById(id)
                .map(existing -> {
                    if (updates.containsKey("name")) existing.setName((String) updates.get("name"));
                    if (updates.containsKey("code")) existing.setCode((String) updates.get("code"));
                    return ResponseEntity.ok(locationRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (locationRepository.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        long children = locationRepository.countChildrenByParentId(id);
        if (children > 0) {
            return ResponseEntity.badRequest().body("Cannot delete location with children. Delete children first.");
        }
        locationRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    public static class LocationCreateRequest {
        public String code;
        public String name;
        public Location.LocationType type;
        public Object parentId; // Can be Long or Map with "id"
    }

    private static String normalize(String raw) {
        return raw == null ? null : raw.trim().toUpperCase().replace('-', '_').replace(' ', '_');
    }

    private String validateHierarchy(Location.LocationType childType, Location parent) {
        Location.LocationType parentType = parent.getType();
        
        switch (childType) {
            case DISTRICT:
                if (parentType != Location.LocationType.PROVINCE) 
                    return "Parent of a DISTRICT must be a PROVINCE (found " + parentType + ")";
                break;
            case SECTOR:
                if (parentType != Location.LocationType.DISTRICT) 
                    return "Parent of a SECTOR must be a DISTRICT (found " + parentType + ")";
                break;
            case CELL:
                if (parentType != Location.LocationType.SECTOR) 
                    return "Parent of a CELL must be a SECTOR (found " + parentType + ")";
                break;
            case VILLAGE:
                if (parentType != Location.LocationType.CELL) 
                    return "Parent of a VILLAGE must be a CELL (found " + parentType + ")";
                break;
            case PROVINCE:
                return "PROVINCE cannot have a parent.";
        }
        return null; // Valid
    }
}
