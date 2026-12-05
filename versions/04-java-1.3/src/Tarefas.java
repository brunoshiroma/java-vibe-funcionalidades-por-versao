import java.util.Timer;
import java.util.TimerTask;

public class Tarefas {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Java 1.3 (2000) - Timer/TimerTask e classes anonimas");

        Timer timer = new Timer();

        // TimerTask e abstrata: a classe anonima e a unica forma de implementar
        // um callback antes dos lambdas (que so vem no Java 8).
        timer.schedule(new TimerTask() {
            public void run() {
                System.out.println("  tarefa executada em: "
                        + new java.util.Date(System.currentTimeMillis()));
            }
        }, 0L, 60L);

        // Mesma ideia, mas usando a sobrecarga que agenda em data fixa.
        timer.scheduleAtFixedRate(new Relogio(), 0L, 100L);

        Thread.sleep(250L);
        timer.cancel();
        System.out.println("  timer cancelado - RMI/IIOP, JNDI e JPDA vieram no 1.3");
    }

    static class Relogio extends TimerTask {
        public void run() {
            System.out.println("  [relogio] " + System.currentTimeMillis() % 100000L);
        }
    }
}
