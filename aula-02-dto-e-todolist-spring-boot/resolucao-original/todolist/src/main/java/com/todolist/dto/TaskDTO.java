package com.todolist.dto; 
 
//Construtor padrão (sem parâmetros).
// Permite criar um objeto TaskDTO sem informar inicialmente seus atributos.
// Também é útil para frameworks que realizam desserialização de JSON.

public class TaskDTO { 
 
   private Long id; 
   private String titulo; 
   private String descricao; 
   private boolean concluida; 
 
   public TaskDTO() { 
   }
   
   // Construtor parametrizado.
   // Permite criar um objeto TaskDTO inicializando todos os seus atributos.
   
 
   public TaskDTO(Long id, String titulo, String descricao, 
boolean concluida) {
	   
	// A palavra-chave this diferencia o atributo da classe do parâmetro recebido pelo construtor.
       this.id = id; 
       this.titulo = titulo; 
       this.descricao = descricao; 
       this.concluida = concluida; 
   } 
 
// Método getter: retorna o identificador da tarefa.
   public Long getId() { 
       return id; 
   } 
// Método getter: retorna o título da tarefa.
   public String getTitulo() { 
       return titulo; 
   } 
   // Método getter: retorna a descrição da tarefa.
   public String getDescricao() { 
       return descricao; 
   } 
   // Método getter para o atributo boolean.
   // Por convenção JavaBeans, utiliza o prefixo "is".
   public boolean isConcluida() { 
       return concluida; 
   } 
   // Método setter: altera o identificador da tarefa.
   public void setId(Long id) { 
       this.id = id; 
   } 
   // Método setter: altera o título da tarefa.
   public void setTitulo(String titulo) { 
       this.titulo = titulo; 
   } 
   // Método setter: altera a descrição da tarefa.
   public void setDescricao(String descricao) { 
       this.descricao = descricao; 
   } 
   // Método setter: altera o estado de conclusão da tarefa.
   public void setConcluida(boolean concluida) { 
       this.concluida = concluida; 
   } 
} 