import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.TimeUnit;

public class Novidades7 {

    public static void main(String[] args) throws Exception {
        System.out.println("Java 7 (2011)");

        // 1) Operador diamond: adivinhacao do tipo do lado direito.
        Map<String, List<String>> porAno = new HashMap<>();
        porAno.put("2011", new ArrayList<String>());
        porAno.get("2011").add("diamond");
        System.out.println("  diamond     : " + porAno);

        // 2) switch com String (queria desde sempre).
        String recurso = "resources";
        switch (recurso) {
            case "diamond":
                System.out.println("  switch      : diamond"); break;
            case "resources":
                System.out.println("  switch com String: try-with-resources"); break;
            default:
                System.out.println("  switch      : outro"); break;
        }

        // 3) try-with-resources + multi-catch + literais com underline.
        int umMilhao = 1_000_000;
        int mascara = 0b1010_1010;
        try (BufferedReader r = new BufferedReader(new StringReader("linha A\nlinha B"))) {
            String l;
            while ((l = r.readLine()) != null) {
                System.out.println("  ARM leu     : " + l);
            }
        }

        try {
            Integer.parseInt("nao-e-numero");
        } catch (NumberFormatException | IllegalStateException e) {   // multi-catch
            System.out.println("  multi-catch : " + e.getClass().getSimpleName());
        }

        System.out.println("  literais    : " + umMilhao + " e " + mascara);

        // 4) Fork/Join: dividir para conquistar com work stealing.
        ForkJoinPool pool = new ForkJoinPool();
        Long soma = pool.invoke(new SomaAte(1, 1_000_000));
        System.out.println("  fork/join   : soma de 1..1.000.000 = " + soma);
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.SECONDS);
    }

    static class SomaAte extends RecursiveTask<Long> {
        private final int de, ate;
        SomaAte(int de, int ate) { this.de = de; this.ate = ate; }

        protected Long compute() {
            if (ate - de < 10_000) {
                long s = 0;
                for (int i = de; i <= ate; i++) s += i;
                return s;
            }
            int meio = (de + ate) / 2;
            SomaAte esq = new SomaAte(de, meio);
            esq.fork();
            SomaAte dir = new SomaAte(meio + 1, ate);
            return dir.compute() + esq.join();
        }
    }
}
