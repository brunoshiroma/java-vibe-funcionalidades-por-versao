import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Java 19 (2022) - virtual threads (JEP 425), record patterns (JEP 405)
 * e structured concurrency (JEP 428). Tudo PREVIEW.
 * Compile: javac --enable-preview --release 19
 */
public class Novidades19 {

    /** Record pattern (JEP 405): desestruturar o record direto no instanceof/case. */
    record Ponto(int x, int y) {}
    record Circulo(Ponto centro, double raio) {}

    static String classificar(Object o) {
        return switch (o) {
            case Circulo(Ponto(int x, int y), double r) ->
                    "circulo em " + x + "," + y + " de raio " + r;
            case Ponto(int x, int y) -> "ponto " + x + "," + y;
            default -> "outro";
        };
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Java 19 (2022) - virtual threads e record patterns (preview)");

        // 1) Virtual threads: 100.000 threads que custam quase nada.
        AtomicInteger contador = new AtomicInteger();
        long inicio = System.currentTimeMillis();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100_000; i++) {
                executor.submit(contador::incrementAndGet);
            }
        }
        System.out.println("  100.000 virtual threads em "
                + (System.currentTimeMillis() - inicio) + " ms (contador=" + contador.get() + ")");

        // 2) E o que a JVM faz com uma thread virtual bloqueada: ela libera a
        //    thread de plataforma (carrier) em vez de travar o SO.
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> f = executor.submit(() -> {
                Thread t = Thread.currentThread();
                Thread.sleep(20);                     // dormir e barato aqui
                return "nome=" + t.getName() + " virtual=" + t.isVirtual();
            });
            System.out.println("  " + f.get());
        }

        // 3) Thread.ofVirtual(): API direta, sem executor.
        Thread vt = Thread.ofVirtual().name("minha-vt-", 0).start(
                () -> System.out.println("  thread criada com Thread.ofVirtual()"));
        vt.join();

        // 4) Record patterns aninhados.
        System.out.println("  " + classificar(new Ponto(1, 2)));
        System.out.println("  " + classificar(new Circulo(new Ponto(3, 4), 5.0)));

        System.out.println("  StructuredTaskScope (JEP 428): preview, vira final no Java 28");
    }
}
