import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class Novidades26 {

    public static void main(String[] args) {
        System.out.println("Java 26 (2026) - HTTP/3 no HTTP Client (JEP 517), definitivo");

        // 1) HTTP_3 e o novo valor de Version - QUIC em vez de TCP.
        System.out.println("  versoes aceitas: " + List.of(HttpClient.Version.values()));

        HttpClient cliente = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_3)      // padrao: HTTP_2
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        System.out.println("  versao pedida : " + cliente.version());

        HttpRequest pedido = HttpRequest.newBuilder(URI.create("https://example.com/"))
                .header("User-Agent", "java-26-monorepo")
                .GET()
                .build();

        try {
            HttpResponse<String> resposta = cliente.send(pedido, HttpResponse.BodyHandlers.ofString());
            System.out.println("  resposta      : " + resposta.statusCode()
                    + " / negociado em " + resposta.version());
        } catch (Exception e) {
            System.out.println("  sem rede/DNS neste container: " + e.getClass().getSimpleName());
            System.out.println("  (o HTTP_3 e opt-in; o fallback para HTTP/2 e HTTP/1.1 e automatico)");
        }

        // 2) JEP 500: reflexao que muda campo final agora avisa.
        System.out.println();
        System.out.println("  JEP 500 - reflexao em campo final:");
        try {
            Metadados m = new Metadados(26);

            java.lang.reflect.Field campo = Metadados.class.getDeclaredField("versao");
            campo.setAccessible(true);
            campo.setInt(m, 99);                       // Gera [WARNING] no stderr do JDK 26

            System.out.println("    sem o aviso o codigo mudaria o valor silenciosamente: " + m.getVersao());
            System.out.println("    no JDK 27+ use --enable-final-field-mutation para autorizar isso");
        } catch (Exception e) {
            System.out.println("    a reflexao lancou: " + e.getClass().getSimpleName());
            System.out.println("    (e o comportamento pretendido numa proxima versao)");
        }

        // 3) Applet removido (JEP 504).
        System.out.println();
        System.out.println("  java.applet.Applet existe? "
                + classeExiste("java.applet.Applet") + "  (removida no JDK 26)");
        System.out.println("  jdk.incubator.vector (JEP 529): "
                + classeExiste("jdk.incubator.vector.IntVector"));
    }

    static boolean classeExiste(String nome) {
        try {
            Class.forName(nome);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    static final class Metadados {
        private final int versao;

        Metadados(int versao) {
            this.versao = versao;
        }

        int getVersao() {
            return versao;
        }
    }
}
