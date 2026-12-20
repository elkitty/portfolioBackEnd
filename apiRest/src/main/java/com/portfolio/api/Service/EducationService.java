package com.portfolio.api.Service;

import com.portfolio.api.Excepcion.ResourceNotFoundException;
import com.portfolio.api.Model.Education;
import com.portfolio.api.Repository.EducationRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EducationService {
    private final EducationRepository educationRepository;
    private final PersonaService personaService;

    @Autowired
    public EducationService(EducationRepository educationRepository, PersonaService personaService) {
        this.educationRepository = educationRepository;
        this.personaService = personaService;
    }
    
    // Lo nuevo queda asociado a la persona dueña del portfolio.
    public Education addEducation(Education education) {
        education.setId(null);
        education.setPersona(personaService.findOwner());
        return educationRepository.save(education);
    }
    
    public List<Education>findEducation(){
        return educationRepository.findAll();
    }
    
    // Igual que ExperienceService.updateExperience: busca la fila por id,
    // cambia sus campos y recién ahí guarda. Así nunca crea una fila nueva.
    public Education updateEducation(Integer id, Education education){
        Education existing = educationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Education not found with id: " + id));
        existing.setSchool(education.getSchool());
        existing.setTitle(education.getTitle());
        existing.setStart(education.getStart());
        existing.setEnd(education.getEnd());
        existing.setUrlImage(education.getUrlImage());
        existing.setDescription(education.getDescription());
        existing.setUrl(education.getUrl());
        existing.setKind(education.getKind());
        return educationRepository.save(existing);
    }
    
    public void deleteEducation(Integer id){
       educationRepository.deleteById(id);
    }
    
}
