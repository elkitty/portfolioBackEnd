package com.portfolio.api.Service;

import com.portfolio.api.Excepcion.ResourceNotFoundException;
import com.portfolio.api.Model.Skill;
import com.portfolio.api.Repository.SkillsRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SkillsService {
    private final SkillsRepository skillsRepository;
    private final PersonaService personaService;

    @Autowired
    public SkillsService(SkillsRepository skillsRepository, PersonaService personaService) {
        this.skillsRepository = skillsRepository;
        this.personaService = personaService;
    }
    
    // Lo nuevo queda asociado a la persona dueña del portfolio.
    public Skill addSkills(Skill skills) {
        skills.setId(null);
        skills.setPersona(personaService.findOwner());
        return skillsRepository.save(skills);
    }
    
    public List<Skill>findSkills(){
        return skillsRepository.findAll();
    }
    
    // Igual que Educación: busca la fila por id, cambia sus campos y recién
    // ahí guarda. Así editar nunca crea una fila nueva.
    public Skill updateSkills(Integer id, Skill skills){
        Skill existing = skillsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + id));
        existing.setNombre(skills.getNombre());
        existing.setFoto(skills.getFoto());
        existing.setPorcentaje(skills.getPorcentaje());
        return skillsRepository.save(existing);
    }
    
    public void deleteSkills(Integer id){
       skillsRepository.deleteById(id);
    }
    
}
