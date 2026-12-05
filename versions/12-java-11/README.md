# Java 11 (LTS) - 25/09/2018

> **Diretorio:** `versions/12-java-11`  
> **Status:** LTS  
> **JDK do container:** JDK 11  
> **Imagem base:** `eclipse-temurin:11-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=11.0.33.1+1-tem`

O primeiro **LTS** do novo ciclo: **HTTP Client padrao**, novos metodos de `String`, `var` em parametro de lambda, lancamento de arquivo unico e a **remocao** dos modulos Java EE/CORBA. Foi o LTS que tirou o Java 8 do lugar.

## O que entrou nesta versao

- **HTTP Client (JEP 321)** - `java.net.http.HttpClient` com HTTP/1.1 e HTTP/2, texto e streaming, sincrono e assincrono - sem Apache HttpClient nem OkHttp.
- **Novos metodos em `String`** - `isBlank()`, `lines()`, `strip()`/`stripLeading()`/`stripTrailing()` e `repeat(n)`: o que antes exigia Apache Commons Lang. (`indent()` e `transform()` so chegam no Java 12.)
- **`var` em parametro de lambda (JEP 323)** - `(var a, var b) -> ...` permite anotacoes em parametros de lambda.
- **Execucao de arquivo unico (JEP 330)** - `java MeuPrograma.java` compila e executa sem `javac` nem `.class` - ideao embora tardia do `jshell`.
- **`Files.readString` / `writeString`** - Ler e gravar arquivo de texto em uma linha (`readAllBytes` tambem).
- **Remocao de Java EE e CORBA (JEP 320)** - `java.xml.ws`, `java.xml.bind` (JAXB), `java.activation`, `java.corba`, `java.transaction` **saem do JDK**. Agora e dependencia externa.
- **Epsilon, ZGC e TLS 1.3** - `-XX:+UseEpsilonGC` (JEP 318), ZGC experimental de baixa latencia (JEP 333) e `javax.net.ssl` com TLS 1.3 (JEP 332).
- **Flight Recorder e low-overhead profiling** - JFR vira open source (JEP 328) e `jdk.jfr` com perfis de baixo overhead (JEP 331).
- **`Collection.toArray(IntFunction)`** - `lista.toArray(String[]::new)` - o padrao antigo `toArray(new String[0])` vira legado.
- **Nestmates e `+` para `var`** - Acesso entre classes aninhadas sem `access$` sintetico (JEP 181); `var` em lambda.

## O exemplo

O exemplo mostra o **HTTP Client** (o motivo numero um das pessoas subirem para o 11), os novos metodos de `String` e `var` em lambda. Como o container pode nao ter rede, a chamada HTTP trata a falha.

`Novidades11.java`

````java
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
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 11.0.33.1+1-tem, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/12-java-11
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=11
make build V=11
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- Se o seu projeto usa JAXB ou `javax.annotation`, o upgrade 8 -> 11 quebra no meio do caminho por causa do JEP 320: adicione as dependencias explicitamente.
- O 11 foi o LTS que mais migrou codigo no mundo real, principalmente por ele + HTTP Client e `String.isBlank()`.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../13-java-12)
