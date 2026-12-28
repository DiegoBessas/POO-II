package com.todolist.todolist;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity // This annotation indicates that this class is a JPA entity and will be mapped to a database table.
public class Task {
    
    @Id // This annotation indicates that the 'id' field is the primary key of the entity.
    @GeneratedValue(strategy = GenerationType.IDENTITY) // This annotation specifies that the 'id' field will be generated automatically by the database.
    private Long id; // The unique identifier for the task.


    private String title; // The title of the task.

    private String description; // The description of the task.
    private boolean completed; // A boolean indicating whether the task is completed or not.


    //Construtor padrão (obrigatório para o JPA) -- sem parâmetros
    public Task() {
    }

    public Task(String titulo, String descricao) {
        this.title = titulo;
        this.description = descricao;
        this.completed = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}