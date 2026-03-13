package auca.ac.smartServe.service;

import auca.ac.smartServe.model.User;
import auca.ac.smartServe.model.Location;
import auca.ac.smartServe.repository.UserRepository;
import auca.ac.smartServe.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private LocationRepository locationRepository;

    public User save(User user) {
        // If location is null but we have a way to determine it, find/create location
        if (user.getLocation() == null) {
            // This will be handled by the controller receiving village string
            // For now, we need location to be set before save
        }
        return userRepository.save(user);
    }
    
    public User saveWithVillage(User user, String villageName) {
        if (villageName != null && !villageName.isEmpty()) {
            java.util.List<Location> locs = locationRepository.searchByName(villageName);
            Optional<Location> locationOpt = locs.stream()
                .filter(l -> l.getType() == Location.LocationType.VILLAGE)
                .findFirst();
            
            Location location;
            if (locationOpt.isPresent()) {
                location = locationOpt.get();
            } else {
                // Create new location for this village
                location = new Location();
                location.setName(villageName);
                location.setType(Location.LocationType.VILLAGE);
                
                String baseCode = "LOC-" + villageName.toUpperCase().replace(" ", "-").replace("_", "-");
                String uniqueCode = baseCode;
                int counter = 1;
                while (locationRepository.existsByCode(uniqueCode)) {
                    uniqueCode = baseCode + "-" + counter++;
                }
                location.setCode(uniqueCode);
                location = locationRepository.save(location);
            }
            user.setLocation(location);
        }
        return userRepository.save(user);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    // Location-based queries
    public Page<User> findByLocation(Location location, Pageable pageable) {
        return userRepository.findByLocation(location, pageable);
    }
    
    public Page<User> findByVillage(String villageName, Pageable pageable) {
        return userRepository.findByVillageName(villageName, pageable);
    }

    public Page<User> findByVillageCode(String villageCode, Pageable pageable) {
        return userRepository.findByVillageCode(villageCode, pageable);
    }

    // Province-based queries
    public Page<User> findByProvinceName(String provinceName, Pageable pageable) {
        return userRepository.findByProvinceName(provinceName, pageable);
    }

    public Page<User> findByProvinceCode(String provinceCode, Pageable pageable) {
        return userRepository.findByProvinceCode(provinceCode, pageable);
    }
    
    // Provider queries
    public Page<User> findProvidersByProvinceName(String provinceName, Pageable pageable) {
        // This needs a new repository method or updated logic
        return userRepository.findProvidersByProvinceName(provinceName, pageable);
    }
    
    public Page<User> findProvidersByVillageName(String villageName, Pageable pageable) {
        return userRepository.findProvidersByVillageName(villageName, pageable);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
}
