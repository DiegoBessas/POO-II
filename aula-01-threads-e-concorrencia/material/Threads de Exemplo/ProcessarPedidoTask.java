public class ProcessarPedidoTask implements Runnable {

    private final int numeroPedido;

    public ProcessarPedidoTask(int numeroPedido) {
        this.numeroPedido = numeroPedido;
    }

    @Override
    public void run() {
        String thread = Thread.currentThread().getName();

        System.out.println(thread + " -> Iniciando pedido " + numeroPedido);

        try {
            // Simula consulta ao banco, cálculo, etc.
            Thread.sleep(3000);

            System.out.println(thread + " -> Pedido " + numeroPedido + " processado com sucesso.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Processamento interrompido.");
        }
    }
}