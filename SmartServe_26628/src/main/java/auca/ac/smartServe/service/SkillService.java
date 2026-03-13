package auca.ac.smartServe.service;


import auca.ac.smartServe.model.Skill;
import auca.ac.smartServe.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SkillService {
    @Autowired private SkillRepository skillRepository;

    public Skill save(Skill skill) { return skillRepository.save(skill); }
    public Optional<Skill> findById(Long id) { return skillRepository.findById(id); }
    public Page<Skill> findAll(Pageable pageable) { return skillRepository.findAll(pageable); }
    public void deleteById(Long id) { skillRepository.deleteById(id); }
}
