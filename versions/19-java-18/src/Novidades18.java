import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Novidades18 {

    public static void main(String[] args) throws Exception {
        System.out.println("Java 18 (2022) - UTF-8 por padrao (JEP 400)");

        // 1) Nao ha mais -Dfile.encoding: o padrao e UTF-8 em todo sistema.
        System.out.println("  Charset.defaultCharset() : " + Charset.defaultCharset());
        System.out.println("  e UTF-8?                 : "
                + Charset.defaultCharset().equals(StandardCharsets.UTF_8));
        System.out.println("  file.encoding (prop)     : " + System.getProperty("file.encoding"));
        System.out.println("  native.encoding          : " + System.getProperty("native.encoding"));

        // 2) Acentuacao funciona igual em qualquer SO - era o problema na versao 17.
        String frase = "acao, coracao e nao - antes precisava de -Dfile.encoding=UTF-8";
        System.out.println("  " + frase);
        System.out.println("  bytes UTF-8: " + frase.getBytes(StandardCharsets.UTF_8).length);

        // 3) Leitura/escrita sem charset explicito: agora e UTF-8 garantido.
        Path arquivo = Files.createTempFile("java18", ".txt");
        Files.writeString(arquivo, "cafe com pao\n");
        System.out.println("  lido do disco: " + Files.readString(arquivo).trim());
        Files.deleteIfExists(arquivo);

        // 4) Servidor web simples (JEP 408) - o modulo jdk.httpserver.
        System.out.println("  servidor estatico: jwebserver -p 8000 -d .");
        System.out.println("  Javadoc com @snippet (JEP 413): o codigo do exemplo e compilado no build");

        // 5) Reflexao sobre method handles (JEP 416): a API e a mesma, a engrenagem mudou.
        var metodo = String.class.getMethod("length");
        System.out.println("  reflexao via method handles: " + metodo.invoke("JEP 416"));
    }
}
