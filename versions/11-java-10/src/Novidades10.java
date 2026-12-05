import java.util.ArrayList;
import java.util.Map;

public class Novidades10 {

    public static void main(String[] args) {
        System.out.println("Java 10 (2018) - var e o novo ciclo de releases");

        // 1) var: o compilador infere o tipo ESTATICO da expressao a direita.
        var nomes = new ArrayList<String>();
        nomes.add("var");
        var limite = 1_000_000;
        var map = Map.of("CDS", "JEP 310", "G1", "JEP 307", "Graal", "JEP 317");

        System.out.println("  var  guarda o tipo: " + nomes.getClass().getName());
        System.out.println("  (nao e Object nem List - e ArrayList<String>)");

        // 2) var em for-each e em for classico.
        for (var nome : nomes) {
            System.out.println("  for-each com var : " + nome);
        }
        for (var i = 0; i < 2; i++) {
            System.out.println("  for com var      : i=" + i + " limite=" + limite);
        }

        // 3) var em variavel de try-with-resources (o try em si, no 10, e o classico).
        var sb = new StringBuilder("concat");
        sb.append(" com var");
        System.out.println("  var com StringBuilder: " + sb);

        // 4) var NAO pode ser usado em: campo, parametro, retorno, nem sem inicializador.
        //    var campo = 1;              // erro de compilacao
        //    var vazio;                  // erro: sem inicializador nao ha tipo a inferir

        System.out.println("  CPUs que a JVM ve (container-aware): "
                + Runtime.getRuntime().availableProcessors());
        System.out.println("  versao: " + System.getProperty("java.version")
                + "  |  release novo a cada 6 meses (JEP 322)");
    }
}
