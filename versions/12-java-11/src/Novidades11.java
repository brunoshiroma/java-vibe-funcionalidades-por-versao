import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.stream.Collectors;

public class Novidades11 {

    public static void main(String[] args) throws Exception {
        System.out.println("Java 11 (2018) - LTS: HTTP Client, Strings e var em lambda");

        // 1) String ganha os metodos que viviam no Apache Commons.
        String espacos = "   ";
        System.out.println("  isBlank()   : " + espacos.isBlank());
        System.out.println("  repeat()    : " + "=-".repeat(8));
        System.out.println("  strip()     : [" + "  ola  ".strip() + "]");
        System.out.println("  lines()     : " + "a\nb\nc".lines().count() + " linhas");
        System.out.println("  stripLeading : [" + "  ola  ".stripLeading() + "]");
        System.out.println("  stripTrailing: [" + "  ola  ".stripTrailing() + "]");

        // 2) var em parametro de lambda (JEP 323).
        List<String> nomes = List.of("ana", "bruno", "carla");
        String juntos = nomes.stream()
                .map((var s) -> s.toUpperCase())        // 'var' explicito
                .collect(Collectors.joining(" / "));
        System.out.println("  var em lambda: " + juntos);

        // 3) Collection.toArray(IntFunction) - novidade do 11.
        String[] array = nomes.toArray(String[]::new);
        System.out.println("  toArray     : " + array.length + " posicoes");

        // 4) Files.readString/writeString (JEP 321 do Java 11 - java.nio.file).
        var tmp = java.nio.file.Files.createTempFile("java11", ".txt");
        java.nio.file.Files.writeString(tmp, "escrito em uma linha");
        System.out.println("  Files       : " + java.nio.file.Files.readString(tmp).trim());
        java.nio.file.Files.deleteIfExists(tmp);

        // 5) HTTP Client: padrao no JDK a partir do 11 (JEP 321).
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest pedido = HttpRequest.newBuilder(URI.create("https://example.com/"))
                .header("User-Agent", "java-11-monorepo")
                .GET()
                .build();
        try {
            HttpResponse<String> resposta = client.send(pedido, HttpResponse.BodyHandlers.ofString());
            System.out.println("  HTTP Client : status=" + resposta.statusCode()
                    + " versao=" + resposta.version());
        } catch (Exception e) {
            System.out.println("  HTTP Client : sem rede/DNS neste ambiente ("
                    + e.getClass().getSimpleName() + ") - a API esta la, a chamada e que nao");
        }

        System.out.println("  JAXB/CORBA/Java EE foram REMOVIDOS no 11 (JEP 320)");
    }
}
