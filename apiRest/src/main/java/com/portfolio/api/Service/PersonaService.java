package com.portfolio.api.Service;

import com.portfolio.api.Model.Persona;
import com.portfolio.api.Repository.PersonaRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional

public class PersonaService {

    private final PersonaRepository personaRepo;

    @Autowired
    public PersonaService(PersonaRepository personaRepo) {
        this.personaRepo = personaRepo;
    }
    
    public Persona createPersona(Persona persona) {
        return personaRepo.save(persona);
    }

    public List<Persona> findPersonas() {
        return personaRepo.findAll();
    }

    public Persona findPersona(Integer id) {
        return personaRepo.findById(id).orElse(null);
    }

    // El portfolio es de una sola persona: la 1, la misma que muestra el header
    // (GET /persona/1) y que edita PUT /persona/update. Si todavía no existe,
    // lo nuevo se guarda sin persona en vez de fallar.
    public static final int OWNER_ID = 1;

    public Persona findOwner() {
        return findPersona(OWNER_ID);
    }

    public Persona updatePersona(Persona persona) {
        return personaRepo.save(persona);
    }

    public void deletePersona(Integer id) {
        personaRepo.deleteById(id);
    }

}
