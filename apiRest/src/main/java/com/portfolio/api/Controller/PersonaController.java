package com.portfolio.api.Controller;

import com.portfolio.api.Model.Persona;
import com.portfolio.api.Service.PersonaService;
import java.util.List;
import javax.persistence.Column;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/persona")

public class PersonaController {

    @Autowired
    PersonaService personaService;

    @GetMapping
    @ResponseBody
    public List<Persona> findPersonas() {
        return personaService.findPersonas();
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Persona findPersona(@PathVariable Integer id) {
        return personaService.findPersona(id);
    }

    @PostMapping
    public void createPersona(@RequestBody Persona persona) {
        personaService.createPersona(persona);
    }

    @DeleteMapping("/{id}")
    public void deletePersona(@PathVariable Integer id) {
        personaService.deletePersona(id);
    }

    @PutMapping("/{id}")
    public void updatePersona(@PathVariable Integer id, @RequestBody Persona persona) {
        // Buscar la persona existente por el id de la URL (el portfolio usa la 1)
        Persona existingPersona = personaService.findPersona(id);

        if (existingPersona != null) {
            // Actualizar los campos de la persona existente con los nuevos valores
            existingPersona.setFullName(persona.getFullName());
            existingPersona.setPosition(persona.getPosition());
            existingPersona.setLocation(persona.getLocation());
            existingPersona.setUrlImage(persona.getUrlImage());
            existingPersona.setAbout(persona.getAbout());
            
            // Guardar la persona actualizada en la base de datos
            personaService.updatePersona(existingPersona);
        }
    }

}
