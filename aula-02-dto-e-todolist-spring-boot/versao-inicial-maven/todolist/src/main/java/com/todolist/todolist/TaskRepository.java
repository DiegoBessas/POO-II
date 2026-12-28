package com.todolist.todolist;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> { //Task -> Entidade, Log -> Tipo do Id
}

/* Isso automaticamente fornece:

save() → criar / atualizar

findAll() → listar

findById() → buscar por id

deleteById() → deletar

@Repository não é obrigatório, mas ajuda na leitura.
-------------------------------*/
