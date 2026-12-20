package com.portfolio.api.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Solo @Getter/@Setter (sin @Data ni @ToString): con la relación de ida y
// vuelta con Persona, el toString/hashCode generados se llaman entre sí sin fin.
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProject")
    private Integer id;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Año del proyecto; 0 si no se cargó.
    private int year;

    // Link al repo de GitHub (opcional).
    private String url;

    // Link al sitio publicado / demo en vivo (opcional).
    private String demoUrl;

    // Imagen o captura (opcional).
    private String urlImage;

    // La persona la asigna el back al crear; no viaja en el JSON.
    @JsonIgnore
    @ManyToOne
    private Persona persona;
}
