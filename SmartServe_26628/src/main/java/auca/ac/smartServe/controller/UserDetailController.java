package auca.ac.smartServe.controller;

import auca.ac.smartServe.model.UserDetail;
import auca.ac.smartServe.repository.UserDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-details")
public class UserDetailController {

    @Autowired
    private UserDetailRepository userDetailRepository;

    @PostMapping
    public UserDetail create(@RequestBody UserDetail detail) {
        return userDetailRepository.save(detail);
    }

    @GetMapping
    public Page<UserDetail> getAll(Pageable pageable) {
        return userDetailRepository.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDetail> getById(@PathVariable Long id) {
        return userDetailRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDetail> update(@PathVariable Long id, @RequestBody UserDetail detail) {
        return userDetailRepository.findById(id)
                .map(existing -> {
                    detail.setId(id);
                    return ResponseEntity.ok(userDetailRepository.save(detail));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserDetail> partialUpdate(@PathVariable Long id, @RequestBody java.util.Map<String, Object> updates) {
        return userDetailRepository.findById(id)
                .map(existing -> {
                    if (updates.containsKey("nationalId")) existing.setNationalId((String) updates.get("nationalId"));
                    if (updates.containsKey("emergencyContact")) existing.setEmergencyContact((String) updates.get("emergencyContact"));
                    if (updates.containsKey("addressLine")) existing.setAddressLine((String) updates.get("addressLine"));
                    return ResponseEntity.ok(userDetailRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (userDetailRepository.findById(id).isPresent()) {
            userDetailRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
