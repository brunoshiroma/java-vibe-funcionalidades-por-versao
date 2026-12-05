import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Novidades8 {

    /** Interface funcional: um metodo abstrato so. */
    @FunctionalInterface
    interface Calculadora {
        int aplicar(int a, int b);

        default Calculadora eDepois(Calculadora proxima) {   // default method (JEP 126)
            return (a, b) -> proxima.aplicar(aplicar(a, b), b);
        }
    }

    public static void main(String[] args) {
        System.out.println("Java 8 (2014) - o divisor de aguas");

        // 1) Lambda + default method compondo funcoes.
        Calculadora soma = (a, b) -> a + b;
        Calculadora dobro = (a, b) -> a * 2;
        System.out.println("  lambda : (2+3) depois dobro = " + soma.eDepois(dobro).aplicar(2, 3));

        // 2) Streams: filter/map/collect em pipeline.
        List<String> nomes = Arrays.asList("ana", "bruno", "carla", "daniel", "eva", "fabricio");
        String resultado = nomes.stream()
                .filter(n -> n.length() > 3)          // predicado
                .map(String::toUpperCase)             // referencia de metodo
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .collect(Collectors.joining(", "));
        System.out.println("  streams: " + resultado);

        // 3) Collectors.groupingBy: agrupar em uma linha.
        Map<Integer, List<String>> porTamanho = nomes.stream()
                .collect(Collectors.groupingBy(String::length));
        System.out.println("  groupingBy: " + porTamanho);

        // 4) reduce e parallelStream.
        int total = nomes.parallelStream().mapToInt(String::length).sum();
        System.out.println("  reduce/parallel: " + nomes.stream().map(String::length).reduce(0, Integer::sum)
                + " | paralelo: " + total);

        // 5) Optional: ausencia explicita.
        Optional<String> primeiro = nomes.stream().filter(n -> n.startsWith("x")).findFirst();
        System.out.println("  optional  : " + primeiro.orElse("nenhum comeca com x"));

        // 6) java.time (JSR 310) - sem mes comecando em zero!
        LocalDate lanca = LocalDate.of(2014, 3, 18);
        LocalDateTime agora = LocalDateTime.now();
        System.out.println("  java.time : " + lanca + " | hoje: " + agora.toLocalDate()
                + " | " + ChronoUnit.DAYS.between(lanca, agora.toLocalDate()) + " dias de Java 8");
    }
}
