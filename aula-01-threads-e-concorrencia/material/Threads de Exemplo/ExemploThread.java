/******************************************************************************

                            Online Java Compiler.
                Code, Compile, Run and Debug java program online.
Write your code in this editor and press "Run" button to execute it.

*******************************************************************************/

// Classe que estende Thread
class MinhaThread extends Thread {

    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println(getName() + " - Contador: " + i);

            try {
                Thread.sleep(1000); // Pausa de 1 segundo
            } catch (InterruptedException e) {
                System.out.println("Thread interrompida.");
            }
        }
    }
}

// Classe principal
public class ExemploThread {

    public static void main(String[] args) {

        MinhaThread t1 = new MinhaThread();
        MinhaThread t2 = new MinhaThread();

        t1.setName("Thread 1");
        t2.setName("Thread 2");

        // Inicia as threads
        t1.start();
        t2.start();

        System.out.println("Main finalizada.");
    }
}