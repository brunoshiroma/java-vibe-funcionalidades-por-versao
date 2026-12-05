# Java 18 - 22/03/2022

> **Diretorio:** `versions/19-java-18`  
> **Status:** EOL  
> **JDK do container:** JDK 18  
> **Imagem base:** `eclipse-temurin:18-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=18.0.2-zulu`

Release pequena e util: **UTF-8 como charset padrao** (JEP 400), **servidor web simples** para prototipos (JEP 408), **`@snippet` no Javadoc** e a reescrita do nucleo da reflexao com method handles.

## O que entrou nesta versao

- **UTF-8 por padrao (JEP 400)** - Charset padrao = UTF-8 em **toda** plataforma. Fim da diferenca Windows x Linux que fazia "isso aKi" aparecer no console.
- **Servidor web simples (JEP 408)** - `jwebserver` na linha de comando: servir uma pasta estatica em segundos, para testes e demos.
- **`@snippet` em Javadoc (JEP 413)** - Exemplos de codigo extraidos de arquivos de verdade e validados, em vez de `{@code}` com HTML na mao.
- **Reflexao reimplementada (JEP 416)** - `Method.invoke` usa method handles: menos codigo duplicado e melhor desempenho. As classes `sun.misc` de proxy somem.
- **Sockets e `URLConnection`** - Resolucao de endereco *lazy* (JEP 418, SPI de resolucao) e `URLConnection` sobre `java.net.http` (evita a API antiga de HTTP).
- **Depreciacao de finalizacao (JEP 421)** - `finalize()` marcado para remocao: chegou o fim do `Object.finalize`.
- **Encadeamento de `Pattern` e `PatternException`** - Ajustes de API que surgem da reescrita da reflexao.
- **Vector API (2a incubadora, JEP 419) e FFM** - Segunda rodada das APIs de vetor e de memoria estrangeira, ainda incubando.

## O exemplo

O exemplo prova o **UTF-8 por padrao** de dentro do container (sem `-Dfile.encoding`), imprime o charset que a JVM esta usando nos arquivos e nas strings e mostra o `jwebserver` no final.

`Novidades18.java`

````java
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
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 18.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/19-java-18
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=18
make build V=18
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- `jwebserver` e um **modulo do JDK** (`jdk.httpserver`), nao um servidor de producao: e para arquivos estaticos e testes locais.
- Mudar o charset padrao para UTF-8 quebrou aplicacoes que dependiam da plataforma (Windows-1252). A saida do console e do `System.out` passou a ser a mesma em todo lugar.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../20-java-19)
