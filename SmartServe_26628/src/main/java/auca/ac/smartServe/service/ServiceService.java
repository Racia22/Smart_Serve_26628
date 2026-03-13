package auca.ac.smartServe.service;

import auca.ac.smartServe.model.Service;
import auca.ac.smartServe.repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Optional;

@org.springframework.stereotype.Service // ← Now works!
public class ServiceService {

    @Autowired
    private ServiceRepository serviceRepository;

    public Service save(Service service) {
        return serviceRepository.save(service);
    }

    public Optional<Service> findById(Long id) {
        return serviceRepository.findById(id);
    }

    public Page<Service> findAll(Pageable pageable) {
        return serviceRepository.findAll(pageable);
    }

    public Page<Service> findByProvider(Long providerId, Pageable pageable) {
        return serviceRepository.findByProviderId(providerId, pageable);
    }

    public Page<Service> findByCategory(Long categoryId, Pageable pageable) {
        return serviceRepository.findByCategoryId(categoryId, pageable);
    }

    public Page<Service> findAvailableInProvinceAndCategory(
            String provinceName, Long categoryId, Pageable pageable) {
        return serviceRepository.findAvailableByProvinceAndCategory(provinceName, categoryId, pageable);
    }

    public Page<Service> findByPriceRangeInProvince(
            String provinceName, BigDecimal min, BigDecimal max, Pageable pageable) {
        return serviceRepository.findByProvinceAndPriceRange(provinceName, min, max, pageable);
    }

    public void deleteById(Long id) {
        serviceRepository.deleteById(id);
    }
}
