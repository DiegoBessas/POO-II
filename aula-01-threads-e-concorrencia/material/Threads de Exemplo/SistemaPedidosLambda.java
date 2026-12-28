import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SistemaPedidosLambda {

    public static void main(String[] args) {

        ExecutorService executor = Executors.newFixedThreadPool(3);

        for (int pedido = 1001; pedido <= 1005; pedido++) {

            int numeroPedido = pedido;

            executor.execute(() -> {

                String thread = Thread.currentThread().getName();

                System.out.println(thread + " processando pedido " + numeroPedido);

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                System.out.println(thread + " finalizou pedido " + numeroPedido);

            });
        }

        executor.shutdown();
    }
}