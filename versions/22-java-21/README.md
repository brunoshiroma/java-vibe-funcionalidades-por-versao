# Java 21 (LTS) - 19/09/2023

> **Diretorio:** `versions/22-java-21`  
> **Status:** LTS  
> **JDK do container:** JDK 21  
> **Imagem base:** `eclipse-temurin:21-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=21.0.13.1+2-tem`

O LTS mais rico desde o 8: **virtual threads definitivas**, **record patterns**, **pattern matching no `switch`** e **colecoes sequenciadas** viram definitivos. `String templates` e `structured concurrency` em preview, ZGC generacional por padrao.

## O que entrou nesta versao

- **Virtual threads definitivas (JEP 444)** - `Executors.newVirtualThreadPerTaskExecutor()` e `Thread.ofVirtual()`: concorrencia com custo de thread de poucos bytes.
- **Record patterns definitivos (JEP 440)** - Desestruturacao de records em `instanceof` e `switch`, incluindo aninhamento.
- **Pattern matching no `switch` definitivo (JEP 441)** - `case Circulo c ->`, `case null`, `when` (com guardas no 21) e exaustividade verificada.
- **Sequenced collections (JEP 431)** - `SequencedCollection`/`SequencedMap` com `getFirst()`, `getLast()`, `reversed()`, `addFirst()` - unifica a API de lista/fila/deque.
- **ZGC generacional (JEP 439)** - ZGC com duas geracoes: pausas de milissegundos **com** throughput. `-XX:+UseZGC` passa a ser generacional.
- **Key Encapsulation Mechanism API (JEP 452)** - API padrao de KEM (incluindo os pos-quanticos futuros), sem JCE especifico.
- **String templates (preview, JEP 430)** - `STR."Ola \{nome}"` com `MessageFormat` moderno - recurso que seria substituido por string templates em releases futuras.
- **Structured concurrency (preview, JEP 453) e scoped values (preview, JEP 446)** - As duas pecas do Loom em preview; `ScopedValue` definitivo no 25.
- **Fim do `Thread.stop` e do Solaris** - Metodos inseguros de parada de thread sao marcados para remocao; o port para Solaris/SPARC e removido.

## O exemplo

O exemplo padrao do LTS 21: **virtual threads com try-with-resources**, **record + pattern matching exaustivos** e **colecoes sequenciadas** - tudo definitivo, sem flag nenhuma.

`Novidades21.java`

````java
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Novidades21 {

    /** Hierarquia selada + records: o combo que o switch exaustivo adora. */
    sealed interface Animal permits Cachorro, Gato, Papagaio {}
    record Cachorro(String nome) implements Animal {}
    record Gato(String nome) implements Animal {}
    record Papagaio(String nome, int palavras) implements Animal {}

    static String som(Animal a) {
        // Pattern matching no switch: definitivo no 21 (JEP 441).
        return switch (a) {
            case Cachorro c -> c.nome() + " late";
            case Gato g -> g.nome() + " mia";
            case Papagaio p -> p.nome() + " repete " + p.palavras() + " palavras";
        };
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Java 21 (2023) - LTS: virtual threads e pattern matching");

        // 1) Virtual threads definitivas (JEP 444), concorrencia com try-with-resources
        //    porque ExecutorService passou a ser AutoCloseable.
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futuros = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                final int tarefa = i;
                futuros.add(executor.submit(() -> {
                    Thread.sleep(10L);
                    return "tarefa " + tarefa + " em " + Thread.currentThread();
                }));
            }
            for (Future<String> f : futuros) {
                System.out.println("  " + f.get());
            }
        }

        System.out.println("  100.000 threads virtuais nao assustam mais a JVM");

        // 2) Pattern matching + record patterns exaustivos (JEP 440/441).
        for (Animal a : List.of(new Cachorro("Rex"), new Gato("Mimi"), new Papagaio("Loro", 12))) {
            System.out.println("  " + som(a));
        }

        // 3) SequencedCollection (JEP 431): a API que todo mundo improvisava.
        var fila = new ArrayList<>(List.of("primeiro", "meio", "ultimo"));
        System.out.println("  getFirst   : " + fila.getFirst());
        System.out.println("  getLast    : " + fila.getLast());
        System.out.println("  reversed   : " + fila.reversed());
        var deque = new java.util.ArrayDeque<>(List.of("b", "c"));
        deque.addFirst("a");
        deque.addLast("d");
        System.out.println("  addFirst/Last: " + deque);

        // 4) O GC padrao que se escolheu sozinho.
        System.out.println("  coletor de lixo em uso: "
                + java.lang.management.ManagementFactory.getGarbageCollectorMXBeans());
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 21.0.13.1+2-tem, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/22-java-21
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=21
make build V=21
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- Chamar `future.get()` logo apos `submit` **serializa** as virtual threads: elas so escalam quando voce de fato as usa em paralelo (nao e o caso deste exemplo didatico).
- `Executors.newVirtualThreadPerTaskExecutor()` cria **uma thread virtual por tarefa** - nunca faca pool de virtual threads.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../23-java-22)
