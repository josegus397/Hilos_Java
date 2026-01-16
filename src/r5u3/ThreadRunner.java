
package r5u3;
import java.util.concurrent.CountDownLatch;
import javax.swing.JTextArea;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadRunner implements Runnable {
    private Runner runner;
    private JTextArea resultadosCarrera;
    private static AtomicInteger posicion = new AtomicInteger(1);
    private CountDownLatch latch;


    public ThreadRunner(Runner runner, JTextArea resultadosCarrera, CountDownLatch latch) {
        this.runner = runner;
        this.resultadosCarrera = resultadosCarrera;
        this.latch = latch;
    }


    @Override
    public void run() {
     try {
            Thread.sleep(runner.getSpeed() * 1000); // Convertir la velocidad a milisegundos
            resultadosCarrera.append(" - ¡" + runner.getName() + " ha llegado a la meta!" + " - Tiempo: " + runner.getSpeed() + " segundos\n");
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            latch.countDown(); // Disminuir la cuenta del CountDownLatch
           
        }
     }
    
    public static AtomicInteger getPosicion() {
        return posicion;
    }
    
}
