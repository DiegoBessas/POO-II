import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SistemaPedidos {

    public static void main(String[] args) {

        // Pool com 3 threads
        ExecutorService executor = Executors.newFixedThreadPool(3);

        for (int pedido = 1001; pedido <= 1010; pedido++) {
            executor.execute(new ProcessarPedidoTask(pedido));
        }

        executor.shutdown();

        System.out.println("Todos os pedidos foram enviados para processamento.");
    }
}