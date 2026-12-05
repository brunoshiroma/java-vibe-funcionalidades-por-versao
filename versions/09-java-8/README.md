# Java 8 (LTS) - 18/03/2014

> **Diretorio:** `versions/09-java-8`  
> **Status:** Historica (fim do suporte gratuito em 2026)  
> **JDK do container:** JDK 8  
> **Imagem base:** `eclipse-temurin:8-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=8.0.514.0+1-tem`

A release mais importante desde 1.0: **lambdas, Streams, `Optional`, metodos `default` em interfaces, referencias de metodo, `java.time` e `CompletableFuture`**. Fez o Java passar a ser funcional o suficiente para competir com Scala - e e, ate hoje, a versao mais instalada do planeta.

## O que entrou nesta versao

- **Expressoes lambda (JSR 335)** - Funcoes como valores: `(a, b) -> a + b`. Fim da cerimonia com classe anonima de um metodo so.
- **Streams API** - Pipeline declarativo sobre colecoes (`filter`/`map`/`collect`) com `flatMap`, `reduce`, `groupingBy` e paralelismo via `parallelStream()`.
- **`Optional<T>`** - Tipo que obriga a lidar com ausencia: `Optional.ofNullable(x).map(...).orElse(vazio)`. Reduz o `NullPointerException` classico.
- **Metodos `default` e `static` em interfaces** - Evolucao de interface sem quebrar implementacoes - a base do `Comparator.thenComparing`.
- **Referencias de metodo** - `String::toUpperCase`, `System.out::println`, `new ArrayList<>()::add`.
- **`java.time` (JSR 310)** - `LocalDate`, `Instant`, `ZonedDateTime`, `Duration`, `Period`: a API de data que o `Date`/`Calendar` nunca foi.
- **`CompletableFuture` e `parallel`** - Composicao assincrona com `thenApply`/`thenCombine`, e arrays paralelos (`Arrays.parallelSort`).
- **Nashorn + Metaspace** - Nova engine JavaScript (`jjs`) e o fim do `PermGen`, substituido por Metaspace.

## O exemplo

O exemplo e o "hello world" de quem migrou: **streams encadeados, referencia de metodo, `Optional` e `java.time`** - rodando no Temurin 8, exatamente o JDK da versao.

`Novidades8.java`

````java
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Novidades8 {

    /** Interface funcional: um metodo abstrato so. */
    @FunctionalInterface
    interface Calculadora {
        int aplicar(int a, int b);

        default Calculadora eDepois(Calculadora proxima) {   // default method (JEP 126)
            return (a, b) -> proxima.aplicar(aplicar(a, b), b);
        }
    }

    public static void main(String[] args) {
        System.out.println("Java 8 (2014) - o divisor de aguas");

        // 1) Lambda + default method compondo funcoes.
        Calculadora soma = (a, b) -> a + b;
        Calculadora dobro = (a, b) -> a * 2;
        System.out.println("  lambda : (2+3) depois dobro = " + soma.eDepois(dobro).aplicar(2, 3));

        // 2) Streams: filter/map/collect em pipeline.
        List<String> nomes = Arrays.asList("ana", "bruno", "carla", "daniel", "eva", "fabricio");
        String resultado = nomes.stream()
                .filter(n -> n.length() > 3)          // predicado
                .map(String::toUpperCase)             // referencia de metodo
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .collect(Collectors.joining(", "));
        System.out.println("  streams: " + resultado);

        // 3) Collectors.groupingBy: agrupar em uma linha.
        Map<Integer, List<String>> porTamanho = nomes.stream()
                .collect(Collectors.groupingBy(String::length));
        System.out.println("  groupingBy: " + porTamanho);

        // 4) reduce e parallelStream.
        int total = nomes.parallelStream().mapToInt(String::length).sum();
        System.out.println("  reduce/parallel: " + nomes.stream().map(String::length).reduce(0, Integer::sum)
                + " | paralelo: " + total);

        // 5) Optional: ausencia explicita.
        Optional<String> primeiro = nomes.stream().filter(n -> n.startsWith("x")).findFirst();
        System.out.println("  optional  : " + primeiro.orElse("nenhum comeca com x"));

        // 6) java.time (JSR 310) - sem mes comecando em zero!
        LocalDate lanca = LocalDate.of(2014, 3, 18);
        LocalDateTime agora = LocalDateTime.now();
        System.out.println("  java.time : " + lanca + " | hoje: " + agora.toLocalDate()
                + " | " + ChronoUnit.DAYS.between(lanca, agora.toLocalDate()) + " dias de Java 8");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 8.0.514.0+1-tem, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/09-java-8
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=8
make build V=8
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- Lambdas nao sao objetos: sao `invokedynamic` + `LambdaMetafactory`, ou seja, **nao** geram `Anon$1.class`.
- O suporte gratuito (jdk.java.net) do 8 terminou; ainda e possivel usar Temurin 8 com atualizacoes de patch pagas (ou ficar no `8-jdk` do Adoptium).

---

[<- indice do monorepo](../../README.md) | [proxima versao](../10-java-9)
