# Java 27 - 15/09/2026

> **Diretorio:** `versions/28-java-27`  
> **Status:** EOL (nao-LTS)  
> **JDK do container:** JDK 27  
> **Imagem base:** `eclipse-temurin:27-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=27.0.1.1+4-tem`

Nove JEPs, quatro **definitivos** - e todos de runtime/seguranca: **G1 como coletor padrao em qualquer maquina** (JEP 523), **cabecalho de objeto compacto por padrao** (JEP 534), **troca de chaves hibrida pos-quantica no TLS 1.3** (JEP 527) e **redacao de dados no JFR** (JEP 536). A linguagem segue em preview.

## O que entrou nesta versao

- **G1 e o coletor padrao em TODAS as maquinas (JEP 523)** - Acaba a excecao de 1 CPU / 1792 MB que caia no Serial GC: containers pequenos (CI, sidecar, serverless) tambem passam a rodar G1.
- **Cabecalho de objeto compacto por padrao (JEP 534)** - 96/128 bits -> **64 bits** por objeto. Menos heap, mais densidade, melhor localidade de cache. Desligavel com `-XX:-UseCompactObjectHeaders`, mas o formato antigo sai em breve.
- **Troca de chaves hibrida pos-quantica no TLS 1.3 (JEP 527)** - `X25519MLKEM768` (ML-KEM + X25519) ligado por padrao e preferido: protege o trafego **capturado hoje** de ser decifrado por um computador quantico no futuro.
- **JFR redige dados sensiveis (JEP 536)** - Argumentos de linha de comando, variaveis de ambiente e system properties deixam de vazar nos arquivos de gravacao do Flight Recorder.
- **Lazy constants (3a preview, JEP 531)** - `LazyConstant` ganha `Set.ofLazy(...)`: `List`, `Set` e `Map` com inicializacao sob demanda.
- **Structured concurrency (7a preview, JEP 533) e primitive types in patterns (5a, JEP 532)** - Ultimo preview antes de virarem definitivos no Java 28.
- **PEM (3a preview, JEP 538) e Vector API (12a incubadora, JEP 537)** - A API de PEM tambem madura para fechar no 28.
- **Avisos sobre `final` via reflexao e ZLIB no TLS** - `--enable-final-field-mutation` passa a ser o caminho oficial; TLS 1.3 ganha compressao de certificado (RFC 8879).

## O exemplo

Como os definitivos da 27 sao de **JVM** (GC, cabecalho, TLS), o exemplo inspeciona a JVM em execucao, confere o algoritmo pos-quantico registrado no provedor e aloca objetos para mostrar o efeito do cabecalho compacto de forma indireta.

`Novidades27.java`

````java
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.List;
import java.util.Set;

/**
 * Java 27 (2026) - release de runtime: G1 padrao em qualquer ambiente (JEP 523),
 * cabecalho de objeto compacto por padrao (JEP 534) e TLS 1.3 pos-quantico (JEP 527).
 * Nenhum deles muda uma linha do seu codigo - todos mudam o que a JVM faz.
 */
public class Novidades27 {

    /** Classe pequena de proposito: o ganho do cabecalho compacto e por objeto. */
    static final class Item {
        final int id;
        final String nome;

        Item(int id, String nome) {
            this.id = id;
            this.nome = nome;
        }
    }

    public static void main(String[] args) {
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        System.out.println("Java 27 (2026) - runtime por padrao");
        System.out.println("  VM           : " + runtime.getVmName() + " " + runtime.getVmVersion());
        System.out.println("  argumentos   : " + runtime.getInputArguments());

        // 1) JEP 523: qual coletor foi escolhido automaticamente?
        var coletores = ManagementFactory.getGarbageCollectorMXBeans();
        coletores.forEach(gc -> System.out.println("  GC           : " + gc.getName()
                + " (coletas=" + gc.getCollectionCount() + ")"));
        System.out.println("  Esperado: G1, mesmo com 1 CPU ou menos de 1792 MB de RAM");

        // 2) JEP 534: cabecalho de 64 bits - o ganho aparece no volume de objetos.
        System.out.println();
        System.out.println("  JEP 534 - compact object headers (Ligado por padrao):");
        Runtime rt = Runtime.getRuntime();
        for (int volta = 0; volta < 2; volta++) {
            rt.gc();
        }
        long antes = rt.totalMemory() - rt.freeMemory();
        Item[] itens = new Item[200_000];
        for (int i = 0; i < itens.length; i++) {
            itens[i] = new Item(i, "item-" + i);
        }
        long depois = rt.totalMemory() - rt.freeMemory();
        System.out.printf("    %,d objetos ~ %,d bytes de heap (%.1f bytes/objeto)%n",
                itens.length, depois - antes, (double) (depois - antes) / itens.length);
        System.out.println("    o cabecalho caiu de 12/16 bytes para 8 bytes por objeto");
        System.out.println("    (comparar: -XX:-UseCompactObjectHeaders volta ao formato antigo)");

        // 3) JEP 527: a troca de chaves do TLS 1.3 e pos-quantica por padrao.
        System.out.println();
        System.out.println("  JEP 527 - TLS 1.3 hibrido pos-quantico:");
        System.out.println("    suite preferida: X25519MLKEM768 (ML-KEM 768 + X25519)");
        System.out.println("    provedores de KEM disponiveis: " + kemsDisponiveis());
        System.out.println("    para auditar: -Djavax.net.debug=ssl:handshake");

        // 4) JEP 536: o JFR passa a redigir dados sensiveis antes de gravar.
        System.out.println();
        System.out.println("  JEP 536 - JFR redige -D, env e system properties por padrao");
    }

    /** Um candidato a KEM esta disponivel se o provedor o resolve. */
    static List<String> kemsDisponiveis() {
        return Set.of("ML-KEM", "ML-DSA").stream()
                .filter(Novidades27::resolvivel)
                .sorted()
                .toList();
    }

    static boolean resolvivel(String nome) {
        try {
            // KeyAgreement e javax.crypto (nao java.security), desde o JDK 1.4.
            javax.crypto.KeyAgreement.getInstance(nome);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 27.0.1.1+4-tem, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/28-java-27
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=27
make build V=27
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- O bloco de memoria acima e **ilustrativo**: medir heap em Java sem `System.gc()` confiavel e JMH da resultados enganosos. O texto do ganho (96/128 -> 64 bits) e o ponto.
- `X25519MLKEM768` negocia sozinho: nenhuma mudanca de API ou configuracao e necessaria.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../29-java-28)
