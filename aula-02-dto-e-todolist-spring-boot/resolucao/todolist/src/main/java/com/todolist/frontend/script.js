const API = "http://localhost:8080/tasks";

/* ===============================
   CARREGAR TAREFAS (GET)
================================ */
async function carregarTasks() {

    const response = await fetch(API);
    const tasks = await response.json();

    const lista = document.getElementById("listaTasks");

    lista.innerHTML = "";

    tasks.forEach(task => {

        const li = document.createElement("li");

        li.innerHTML = `
            <span class="${task.concluida ? 'concluida' : ''}">
                <strong>${task.titulo}</strong> - ${task.descricao ?? ''}
            </span>

            <button onclick="concluirTask(${task.id}, ${task.concluida})">
                ${task.concluida ? "Desfazer" : "Concluir"}
            </button>

            <button onclick="deletarTask(${task.id})">
                Deletar
            </button>
        `;

        lista.appendChild(li);

    });

}


/* ===============================
   CRIAR TAREFA (POST)
================================ */
async function criarTask() {

    const titulo = document.getElementById("titulo").value;
    const descricao = document.getElementById("descricao").value;

    if (!titulo) {
        alert("O título é obrigatório");
        return;
    }

    await fetch(API, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            titulo: titulo,
            descricao: descricao,
            concluida: false
        })
    });

    document.getElementById("titulo").value = "";
    document.getElementById("descricao").value = "";

    carregarTasks();
}


/* ===============================
   CONCLUIR / ATUALIZAR (PUT)
================================ */
async function concluirTask(id, statusAtual) {

    const response = await fetch(`${API}/${id}`);
    const task = await response.json();

    await fetch(`${API}/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            titulo: task.titulo,
            descricao: task.descricao,
            concluida: !statusAtual
        })
    });

    carregarTasks();
}


/* ===============================
   DELETAR TAREFA (DELETE)
================================ */
async function deletarTask(id) {

    if (!confirm("Deseja realmente deletar esta tarefa?")) {
        return;
    }

    await fetch(`${API}/${id}`, {
        method: "DELETE"
    });

    carregarTasks();
}


/* ===============================
   CARREGAR AO ABRIR A PÁGINA
================================ */
window.onload = carregarTasks;