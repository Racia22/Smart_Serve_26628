package auca.ac.smartServe.controller;

import auca.ac.smartServe.model.Service;
import auca.ac.smartServe.service.ServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    @Autowired
    private ServiceService serviceService;

    // CREATE
    @PostMapping
    public Service create(@RequestBody Service service) {
        return serviceService.save(service);
    }

    // READ ALL
    @GetMapping
    public Page<Service> getAll(Pageable pageable) {
        return serviceService.findAll(pageable); // Add findAll to ServiceService
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<Service> getById(@PathVariable Long id) {
        return serviceService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Service> update(@PathVariable Long id, @RequestBody Service service) {
        return serviceService.findById(id)
                .map(existing -> {
                    service.setId(id);
                    return ResponseEntity.ok(serviceService.save(service));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Service> partialUpdate(@PathVariable Long id, @RequestBody java.util.Map<String, Object> updates) {
        return serviceService.findById(id)
                .map(existing -> {
                    if (updates.containsKey("title")) existing.setTitle((String) updates.get("title"));
                    if (updates.containsKey("price")) existing.setPrice(new java.math.BigDecimal(updates.get("price").toString()));
                    if (updates.containsKey("available")) existing.setAvailable((Boolean) updates.get("available"));
                    return ResponseEntity.ok(serviceService.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (serviceService.findById(id).isPresent()) {
            serviceService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    // FIND BY PROVIDER
    @GetMapping("/provider/{providerId}")
    public Page<Service> getByProvider(@PathVariable Long providerId, Pageable pageable) {
        return serviceService.findByProvider(providerId, pageable);
    }

    // FIND BY CATEGORY
    @GetMapping("/category/{categoryId}")
    public Page<Service> getByCategory(@PathVariable Long categoryId, Pageable pageable) {
        return serviceService.findByCategory(categoryId, pageable);
    }

    // FIND AVAILABLE IN PROVINCE + CATEGORY
    @GetMapping("/search")
    public Page<Service> searchAvailable(
            @RequestParam String province,
            @RequestParam Long categoryId,
            Pageable pageable) {
        return serviceService.findAvailableInProvinceAndCategory(province, categoryId, pageable);
    }

    // FIND BY PRICE RANGE IN PROVINCE
    @GetMapping("/price-range")
    public Page<Service> searchByPrice(
            @RequestParam String province,
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max,
            Pageable pageable) {
        return serviceService.findByPriceRangeInProvince(province, min, max, pageable);
    }
}
