package com.portfolio.api.Service;

import com.portfolio.api.Excepcion.ResourceNotFoundException;
import com.portfolio.api.Model.Project;
import com.portfolio.api.Repository.ProjectRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final PersonaService personaService;

    public ProjectService(ProjectRepository projectRepository, PersonaService personaService) {
        this.projectRepository = projectRepository;
        this.personaService = personaService;
    }

    public List<Project> findProjects() {
        return projectRepository.findAll();
    }

    // Lo nuevo queda asociado a la persona dueña del portfolio.
    public Project addProject(Project project) {
        project.setId(null);
        project.setPersona(personaService.findOwner());
        return projectRepository.save(project);
    }

    // Busca la fila por id, cambia sus campos y recién ahí guarda: nunca duplica.
    public Project updateProject(Integer id, Project project) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        existing.setName(project.getName());
        existing.setDescription(project.getDescription());
        existing.setYear(project.getYear());
        existing.setUrl(project.getUrl());
        existing.setDemoUrl(project.getDemoUrl());
        existing.setUrlImage(project.getUrlImage());
        return projectRepository.save(existing);
    }

    public void deleteProject(Integer id) {
        projectRepository.deleteById(id);
    }
}
