package auca.ac.smartServe.controller;

import auca.ac.smartServe.model.User;
import auca.ac.smartServe.model.Location;
import auca.ac.smartServe.service.UserService;
import auca.ac.smartServe.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private LocationRepository locationRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody JsonNode json) {
        try {
            User user = new User();
            if (json.has("email"))
                user.setEmail(json.get("email").asText());
            if (json.has("password"))
                user.setPassword(json.get("password").asText());
            if (json.has("fullName"))
                user.setFullName(json.get("fullName").asText());
            if (json.has("phone"))
                user.setPhone(json.get("phone").asText());

            if (json.has("role")) {
                user.setRole(auca.ac.smartServe.model.enums.Role.valueOf(json.get("role").asText()));
            }
            if (json.has("gender")) {
                user.setGender(auca.ac.smartServe.model.enums.Gender.valueOf(json.get("gender").asText()));
            }
            if (json.has("dateOfBirth")) {
                user.setDateOfBirth(java.time.LocalDate.parse(json.get("dateOfBirth").asText()));
            }
            if (json.has("bio")) {
                user.setBio(json.get("bio").asText());
            }
            if (json.has("profileImage")) {
                user.setProfileImage(json.get("profileImage").asText());
            }

            // ---- ONE TO ONE RELATIONSHIP (UserDetail) ----
            if (json.has("userDetail")) {
                JsonNode detailNode = json.get("userDetail");
                auca.ac.smartServe.model.UserDetail detail = new auca.ac.smartServe.model.UserDetail();
                if (detailNode.has("nationalId"))
                    detail.setNationalId(detailNode.get("nationalId").asText());
                if (detailNode.has("emergencyContact"))
                    detail.setEmergencyContact(detailNode.get("emergencyContact").asText());
                if (detailNode.has("addressLine"))
                    detail.setAddressLine(detailNode.get("addressLine").asText());
                user.setUserDetail(detail);
                detail.setUser(user);
            }

            // ---- LOCATION RESOLUTION OPTIONS ----
            String villageName = null;
            if (json.has("village")) {
                villageName = json.get("village").asText();
            } else if (json.has("location") && json.get("location").isTextual()) {
                villageName = json.get("location").asText();
            } else if (json.has("locationId")) {
                Long locationId = json.get("locationId").asLong();
                java.util.Optional<Location> locOpt = locationRepository.findById(locationId);
                if (locOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body("locationId not found: " + locationId);
                }
                user.setLocation(locOpt.get());
                return ResponseEntity.ok(userService.save(user));
            } else if (json.has("parentId")) {
                Long parentId = json.get("parentId").asLong();
                java.util.Optional<Location> parentOpt = locationRepository.findById(parentId);
                if (parentOpt.isEmpty()) {
                    return ResponseEntity.badRequest().body("parentId not found: " + parentId);
                }
                Location parentLoc = parentOpt.get();
                // If a village name is provided, create a child village under parent and use it
                if (json.has("village")) {
                    String providedVillage = json.get("village").asText();
                    Location child = new Location();
                    child.setParent(parentLoc);
                    child.setType(Location.LocationType.VILLAGE);
                    child.setName(providedVillage);
                    String base = "LOC-" + providedVillage.toUpperCase().replace(' ', '-').replace('_', '-');
                    String code = base;
                    int counter = 1;
                    while (locationRepository.existsByCode(code)) {
                        code = base + "-" + counter++;
                    }
                    child.setCode(code);

                    Location savedLoc = locationRepository.save(child);
                    user.setLocation(savedLoc);
                    return ResponseEntity.ok(userService.save(user));
                }
                // If no village name, assign parent location directly
                user.setLocation(parentLoc);
                return ResponseEntity.ok(userService.save(user));
            } else if (json.has("location") && json.get("location").has("id")) {
                // legacy: accept nested location object with id
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                user = mapper.treeToValue(json, User.class);
                return ResponseEntity.ok(userService.save(user));
            }

            User savedUser = userService.saveWithVillage(user, villageName);
            return ResponseEntity.ok(savedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating user: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Page<User> getAll(Pageable pageable) {
        Pageable safePageable = sanitizePageable(pageable);
        return userService.findAll(safePageable);
    }

    private Pageable sanitizePageable(Pageable pageable) {
        // Allow sorting only by whitelisted properties
        java.util.Set<String> allowed = new java.util.HashSet<>();
        allowed.add("id");
        allowed.add("email");
        allowed.add("fullName");
        allowed.add("phone");
        allowed.add("role");
        allowed.add("gender");
        allowed.add("dateOfBirth");

        Sort safeSort = Sort.unsorted();
        if (pageable.getSort().isSorted()) {
            java.util.List<Sort.Order> safeOrders = new java.util.ArrayList<>();
            for (Sort.Order order : pageable.getSort()) {
                if (allowed.contains(order.getProperty())) {
                    safeOrders.add(order);
                }
            }
            if (!safeOrders.isEmpty()) {
                safeSort = Sort.by(safeOrders);
            }
        }
        if (safeSort.isUnsorted()) {
            safeSort = Sort.by(Sort.Order.asc("id"));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), safeSort);
    }

    @GetMapping("/village/{villageName}")
    public Page<User> getByVillage(@PathVariable String villageName, Pageable pageable) {
        return userService.findByVillage(villageName, pageable);
    }

    @GetMapping("/village/code/{code}")
    public Page<User> getByVillageCode(@PathVariable String code, Pageable pageable) {
        return userService.findByVillageCode(code, pageable);
    }

    @GetMapping("/providers/village/{villageName}")
    public Page<User> getProvidersByVillage(@PathVariable String villageName, Pageable pageable) {
        return userService.findProvidersByVillageName(villageName, pageable);
    }

    // Province-based endpoints
    @GetMapping("/province/{provinceName}")
    public Page<User> getByProvinceName(@PathVariable String provinceName, Pageable pageable) {
        return userService.findByProvinceName(provinceName, pageable);
    }

    @GetMapping("/province/code/{code}")
    public Page<User> getByProvinceCode(@PathVariable String code, Pageable pageable) {
        return userService.findByProvinceCode(code, pageable);
    }

    @GetMapping("/providers/province/{provinceName}")
    public Page<User> getProvidersByProvinceName(@PathVariable String provinceName, Pageable pageable) {
        return userService.findProvidersByProvinceName(provinceName, pageable);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody User user) {
        return userService.findById(id)
                .map(existing -> {
                    user.setId(id);
                    return ResponseEntity.ok(userService.save(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<User> partialUpdate(@PathVariable Long id,
            @RequestBody java.util.Map<String, Object> updates) {
        return userService.findById(id)
                .map(existing -> {
                    if (updates.containsKey("fullName"))
                        existing.setFullName((String) updates.get("fullName"));
                    if (updates.containsKey("phone"))
                        existing.setPhone((String) updates.get("phone"));
                    if (updates.containsKey("bio"))
                        existing.setBio((String) updates.get("bio"));
                    
                    if (updates.containsKey("locationId")) {
                        Long locId = Long.valueOf(updates.get("locationId").toString());
                        locationRepository.findById(locId).ifPresent(existing::setLocation);
                    } else if (updates.containsKey("village")) {
                        String villageName = (String) updates.get("village");
                        userService.saveWithVillage(existing, villageName);
                        return ResponseEntity.ok(existing);
                    }
                    
                    return ResponseEntity.ok(userService.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (userService.findById(id).isPresent()) {
            userService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
