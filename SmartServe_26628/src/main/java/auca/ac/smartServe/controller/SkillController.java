package auca.ac.smartServe.controller;


import auca.ac.smartServe.model.Skill;
import auca.ac.smartServe.service.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    @Autowired
    private SkillService skillService;

    @PostMapping
    public Skill create(@RequestBody Skill skill) {
        return skillService.save(skill);
    }

    @GetMapping
    public Page<Skill> getAll(Pageable pageable) {
        return skillService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Skill> getById(@PathVariable Long id) {
        return skillService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Skill> update(@PathVariable Long id, @RequestBody Skill skill) {
        return skillService.findById(id)
                .map(existing -> {
                    skill.setId(id);
                    return ResponseEntity.ok(skillService.save(skill));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Skill> partialUpdate(@PathVariable Long id, @RequestBody java.util.Map<String, Object> updates) {
        return skillService.findById(id)
                .map(existing -> {
                    if (updates.containsKey("name")) existing.setName((String) updates.get("name"));
                    if (updates.containsKey("description")) existing.setDescription((String) updates.get("description"));
                    return ResponseEntity.ok(skillService.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (skillService.findById(id).isPresent()) {
            skillService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
