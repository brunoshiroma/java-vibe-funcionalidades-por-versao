import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static java.lang.Math.max;

public class Novidades5 {

    /** enum de verdade (JSR 201): tipo seguro, com estado e comportamento. */
    enum Moeda {
        BRL(2, "R$"), USD(2, "US$"), BTC(8, "BTC");

        private final int casas;
        private final String simbolo;

        Moeda(int casas, String simbolo) {   // construtor de enum: Java 5
            this.casas = casas;
            this.simbolo = simbolo;
        }

        String formatar(double valor) {
            return simbolo + " " + String.format("%.1f", new Double(valor)) ;
        }
    }

    /** Varargs + generics em metodo estatico. */
    static <T extends Number> double somar(T... valores) {
        double total = 0;
        for (T v : valores) {           // for-each
            total += v.doubleValue();
        }
        return total;
    }

    public static void main(String[] args) throws Exception {
        // Generics: sem cast, sem Object.
        List<String> nomes = new ArrayList<String>();
        nomes.add("generics");
        nomes.add("enum");
        nomes.add("anotacao");

        // Autoboxing no map tipado.
        Map<Moeda, Integer> contagem = new EnumMap<Moeda, Integer>(Moeda.class);
        contagem.put(Moeda.BRL, 1);
        contagem.put(Moeda.BTC, 42);

        System.out.println("Java 5 (2004) - " + nomes);
        System.out.println("  casas decimais do BTC: " + Moeda.BTC.casas);
        System.out.println("  formatado: " + Moeda.USD.formatar(1234.5));
        System.out.println("  autoboxing: " + contagem);

        // varargs + import estatico (max)
        System.out.println("  somar(1,2,3,4.5) = " + somar(1, 2, 3, 4.5)
                + " | max(3,9) = " + max(3, 9));

        // java.util.concurrent: a Thread vira citacao tecnica.
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<String> futuro = pool.submit(new Callable<String>() {
            public String call() {
                return "chamada em " + Thread.currentThread().getName();
            }
        });
        System.out.println("  concurrent: " + futuro.get());
        pool.shutdown();
    }
}
