import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Novidades21 {

    /** Hierarquia selada + records: o combo que o switch exaustivo adora. */
    sealed interface Animal permits Cachorro, Gato, Papagaio {}
    record Cachorro(String nome) implements Animal {}
    record Gato(String nome) implements Animal {}
    record Papagaio(String nome, int palavras) implements Animal {}

    static String som(Animal a) {
        // Pattern matching no switch: definitivo no 21 (JEP 441).
        return switch (a) {
            case Cachorro c -> c.nome() + " late";
            case Gato g -> g.nome() + " mia";
            case Papagaio p -> p.nome() + " repete " + p.palavras() + " palavras";
        };
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Java 21 (2023) - LTS: virtual threads e pattern matching");

        // 1) Virtual threads definitivas (JEP 444), concorrencia com try-with-resources
        //    porque ExecutorService passou a ser AutoCloseable.
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futuros = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                final int tarefa = i;
                futuros.add(executor.submit(() -> {
                    Thread.sleep(10L);
                    return "tarefa " + tarefa + " em " + Thread.currentThread();
                }));
            }
            for (Future<String> f : futuros) {
                System.out.println("  " + f.get());
            }
        }

        System.out.println("  100.000 threads virtuais nao assustam mais a JVM");

        // 2) Pattern matching + record patterns exaustivos (JEP 440/441).
        for (Animal a : List.of(new Cachorro("Rex"), new Gato("Mimi"), new Papagaio("Loro", 12))) {
            System.out.println("  " + som(a));
        }

        // 3) SequencedCollection (JEP 431): a API que todo mundo improvisava.
        var fila = new ArrayList<>(List.of("primeiro", "meio", "ultimo"));
        System.out.println("  getFirst   : " + fila.getFirst());
        System.out.println("  getLast    : " + fila.getLast());
        System.out.println("  reversed   : " + fila.reversed());
        var deque = new java.util.ArrayDeque<>(List.of("b", "c"));
        deque.addFirst("a");
        deque.addLast("d");
        System.out.println("  addFirst/Last: " + deque);

        // 4) O GC padrao que se escolheu sozinho.
        System.out.println("  coletor de lixo em uso: "
                + java.lang.management.ManagementFactory.getGarbageCollectorMXBeans());
    }
}
