# Java 26 - 17/03/2026

> **Diretorio:** `versions/27-java-26`  
> **Status:** EOL (nao-LTS)  
> **JDK do container:** JDK 26  
> **Imagem base:** `eclipse-temurin:26-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=26.0.2.1+1-tem`

Dez JEPs, quatro deles **definitivos**: **HTTP/3 no HTTP Client** (JEP 517), **aviso quando reflexao muda campo `final`** (JEP 500), **cache AOT com qualquer GC** (JEP 516) e **G1 com menos sincronizacao** (JEP 522). A **API de Applets e removida** (JEP 504).

## O que entrou nesta versao

- **HTTP/3 no HTTP Client (JEP 517)** - `HttpClient.Version.HTTP_3` com QUIC: menos latencia em redes ruins, *opt-in* e sem mudar o codigo alem da versao pedida.
- **Preparo para `final` ser `final` (JEP 500)** - Reflexao que altera campo `final` passa a **avisar** por padrao ([WARNING] no uso de `Field.set`); lanca excecao numa proxima versao.
- **Cache AOT com qualquer GC (JEP 516)** - O *AOT cache* do Project Leyden deixa de exigir G1/Parallel: funciona com ZGC, Shenandoah e Serial.
- **G1 com menos sincronizacao (JEP 522)** - Menos sincronizacao entre a aplicacao e o coletor: mais throughput no coletor padrao, sem mudar nada.
- **API de Applet removida (JEP 504)** - `java.applet.Applet` e `javax.swing.JApplet` **acabaram**. O pano final dos applets de 1996.
- **PEM (2a preview, JEP 524)** - Chaves, certificados e CRLs em texto PEM - a API vai amadurecendo ate virar definitiva no 28.
- **Structured concurrency (6a preview, JEP 525)** - Mais uma rodada, agora a uma release da finalizacao.
- **Lazy constants (2a preview, JEP 526) e primitive types in patterns (4a preview, JEP 530)** - `StableValue` vira `LazyConstant`; e os patterns com primitivos seguem ajustando exaustividade.
- **Vector API (11a incubadora, JEP 529)** - Segue incubando, esperando os value types (Valhalla).

## O exemplo

O exemplo usa o definitivo mais visivel: o **HTTP/3** (`HTTP_3` no `HttpClient`). O container do monorepo pode nao ter rede, e o proprio codigo trata isso sem quebrar.

`Novidades26.java`

````java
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
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 26.0.2.1+1-tem, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/27-java-26
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=26
make build V=26
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- JEP 500 nao proibe: **avisa**. Hoje o `set` ainda funciona; numa liberacao futura lanca `IllegalAccessException`.
- `HTTP_3` e *opt-in*: se o servidor nao suportar QUIC, o cliente negocia HTTP/2 ou 1.1 - e por isso a chamada acima nao quebra em rede sem UDP.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../28-java-27)
