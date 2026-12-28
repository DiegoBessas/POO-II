package com.todolist.mapper; 
 
import com.todolist.dto.TaskDTO; 
import com.todolist.model.Task; 
 
//Responsável por realizar a conversão entre a entidade Task e o objeto TaskDTO
//O modificador static permite chamar o método
// diretamente pela classe, sem criar um objeto TaskMapper.
//Recebe uma entidade Task como parâmetro
// e retorna um objeto do tipo TaskDTO.
public class TaskMapper { 
 
   public static TaskDTO toDTO(Task task) {
	// Cria e retorna um novo objeto TaskDTO,
       // utilizando o construtor parametrizado da classe.
       //
       // Os dados são obtidos pelos métodos getters
       // da entidade Task.
       return new TaskDTO( 
               task.getId(), 
               task.getTitulo(), 
               task.getDescricao(), 
               task.isConcluida() 
       ); 
   } 
   // Método responsável por converter um objeto TaskDTO
   // em uma entidade Task.
   //
   // Também é static, permitindo sua utilização
   // sem instanciar a classe TaskMapper.
   //
   // Recebe um DTO e retorna uma entidade Task.
   public static Task toEntity(TaskDTO dto) {
	   // Cria uma nova instância da entidade Task
       // utilizando seu construtor padrão.
       Task task = new Task();
       // Copia o título armazenado no DTO
       // para o atributo correspondente da entidade.
       task.setTitulo(dto.getTitulo());
       // Copia a descrição do DTO para a entidade.
       task.setDescricao(dto.getDescricao()); 
       // Copia o estado de conclusão da tarefa.
       task.setConcluida(dto.isConcluida());
       // Retorna a entidade Task preenchida
       // com os dados recebidos do DTO.
       return task; 
   } 
}