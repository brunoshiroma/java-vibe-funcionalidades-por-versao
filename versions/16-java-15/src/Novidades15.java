import java.security.Security;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Novidades15 {

    public static void main(String[] args) {
        System.out.println("Java 15 (2020) - text blocks definitivos");

        // 1) Text block definitivo (JEP 378) - sem mais --enable-preview.
        String consulta = """
                SELECT *
                  FROM pedidos
                 WHERE status = 'ABERTO'
                """;
        System.out.print("  " + consulta.replace("\n", "\n  ").trim() + "\n");

        // 2) O escape '\' no fim da linha suprime a quebra (novidade do 15).
        String paragrafo = """
                Este texto continua \
                na mesma linha e realmente \
                e um unico paragrafo.
                """;
        System.out.println("  linha unica: " + paragrafo.replace("\n", ""));

        // 3) formatted() tambem e do 15: nenhum %s perdido no caminho.
        String template = """
                %-10s | %6s | %s""".formatted("NOME", "QTD", "OK");
        System.out.println(template);

        // 4) Unicode e escape \s (espaco significativo que sobrevive ao trim).
        System.out.println("  escape \\s: [" + """
                fim   \s""".strip() + "]");

        // 5) EdDSA entrou no 15 (JEP 339) e o Nashorn saiu (JEP 372).
        boolean temEdDSA;
        try {
            temEdDSA = java.security.Signature.getInstance("Ed25519") != null;
        } catch (Exception e) {
            temEdDSA = false;
        }
        System.out.println("  EdDSA no provedor : " + temEdDSA);
        System.out.println("  Nashorn (jjs)     : removido no 15 (JEP 372)");
        System.out.println("  ZGC/Shenandoah    : de experimental para producao (JEP 377/379)");
        System.out.println("  provedores        : " + java.util.Arrays.stream(
                new String[] { "SunEC", "SunJCE" })
                .filter(p -> Security.getProvider(p) != null)
                .collect(Collectors.toList()));

        // 6) Sem Nashorn, sobrou o Stream API para "processar texto".
        System.out.println("  Stream ainda aqui : " + Stream.of(15, 14, 13).collect(Collectors.toList()));
    }
}
