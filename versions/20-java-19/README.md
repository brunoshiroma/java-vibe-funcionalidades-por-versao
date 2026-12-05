# Java 19 - 20/09/2022

> **Diretorio:** `versions/20-java-19`  
> **Status:** EOL  
> **JDK do container:** JDK 19  
> **Imagem base:** `eclipse-temurin:19-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=19.0.2-zulu`

O release que apresentou as **virtual threads** ao mundo (preview), junto com **record patterns**, **structured concurrency** e a **API de memoria/funcoes estrangeiras**. Foi o primero Loom/panama/amber juntos.

## O que entrou nesta versao

- **Virtual threads (preview, JEP 425)** - `Thread.ofVirtual()`: milhoes de threads baratas gerenciadas pela JVM. O modelo de "uma thread por requisicao" volta a ser viavel.
- **Record patterns (preview, JEP 405)** - Desestruturar `record` dentro de `instanceof` e `switch`: `case Ponto(int x, int y)`.
- **Pattern matching no `switch` (3a preview, JEP 427)** - Refinamento de escopo e de `null` nos cases.
- **Structured concurrency (incubadora, JEP 428)** - `StructuredTaskScope`: tarefas concorrentes como uma unica unidade de trabalho, com cancelamento e propagacao de erro corretos.
- **API de funcao e memoria estrangeira (preview, JEP 424)** - Panama vira preview: chamar codigo nativo e gerenciar memoria fora do heap sem JNI, com `Arena` e `MemorySegment`.
- **Vector API (4a incubadora, JEP 426)** - Mais cobertura de operacoes vetoriais e melhor codegen no x64/AArch64.
- **Porte Linux/RISC-V (JEP 422) e `jlink`** - RISC-V entra como plataforma oficialmente suportada.
- **ZGC generacional (experimental) e `Locale`** - Primeiras pecas do ZGC por geracoes; e `Locale` com dados CLDR mais ricos.

## O exemplo

O exemplo coloca **virtual threads** lado a lado com threads de plataforma, mostrando o custo que some - e o `Thread.ofVirtual()` que virou definitivo no 21.

`Novidades19.java`

````java
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Java 19 (2022) - virtual threads (JEP 425), record patterns (JEP 405)
 * e structured concurrency (JEP 428). Tudo PREVIEW.
 * Compile: javac --enable-preview --release 19
 */
public class Novidades19 {

    /** Record pattern (JEP 405): desestruturar o record direto no instanceof/case. */
    record Ponto(int x, int y) {}
    record Circulo(Ponto centro, double raio) {}

    static String classificar(Object o) {
        return switch (o) {
            case Circulo(Ponto(int x, int y), double r) ->
                    "circulo em " + x + "," + y + " de raio " + r;
            case Ponto(int x, int y) -> "ponto " + x + "," + y;
            default -> "outro";
        };
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Java 19 (2022) - virtual threads e record patterns (preview)");

        // 1) Virtual threads: 100.000 threads que custam quase nada.
        AtomicInteger contador = new AtomicInteger();
        long inicio = System.currentTimeMillis();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100_000; i++) {
                executor.submit(contador::incrementAndGet);
            }
        }
        System.out.println("  100.000 virtual threads em "
                + (System.currentTimeMillis() - inicio) + " ms (contador=" + contador.get() + ")");

        // 2) E o que a JVM faz com uma thread virtual bloqueada: ela libera a
        //    thread de plataforma (carrier) em vez de travar o SO.
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> f = executor.submit(() -> {
                Thread t = Thread.currentThread();
                Thread.sleep(20);                     // dormir e barato aqui
                return "nome=" + t.getName() + " virtual=" + t.isVirtual();
            });
            System.out.println("  " + f.get());
        }

        // 3) Thread.ofVirtual(): API direta, sem executor.
        Thread vt = Thread.ofVirtual().name("minha-vt-", 0).start(
                () -> System.out.println("  thread criada com Thread.ofVirtual()"));
        vt.join();

        // 4) Record patterns aninhados.
        System.out.println("  " + classificar(new Ponto(1, 2)));
        System.out.println("  " + classificar(new Circulo(new Ponto(3, 4), 5.0)));

        System.out.println("  StructuredTaskScope (JEP 428): preview, vira final no Java 28");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 19.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/20-java-19
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=19
make build V=19
```

Detalhe da compilacao deste exemplo: `javac --enable-preview --release 19 + java --enable-preview`.

## Notas e armadilhas

- Virtual threads **nao** aceleram CPU: elas resolvem *I/O bloqueante em escala*. Para CPU, o caminho e paralelismo (Fork/Join, parallel streams).
- Record pattern e structured concurrency continuam preview: o exemplo inteiro precisa de `--enable-preview --release 19`.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../21-java-20)
