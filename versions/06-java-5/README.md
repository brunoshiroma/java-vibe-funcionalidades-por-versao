# Java 5 - 30/09/2004

> **Diretorio:** `versions/06-java-5`  
> **Status:** Historica (EOL)  
> **JDK do container:** JDK 5/6 (compat. -source 1.5)  
> **Imagem base:** `azul/zulu-openjdk:6`  
> **SDKMAN (`.sdkmanrc`):** `java=6.0.119.0-zulu`

A maior mudanca da linguagem desde 1996: **generics, enums, anotacoes, varargs, autoboxing, for-each, import estatico** e a `java.util.concurrent` do Doug Lea. O nome comercial virou "Java 5.0" - o `1.` sumiu do marketing e voltou nos `java.version`.

## O que entrou nesta versao

- **Generics (JSR 14)** - `List<String>` deixa de ser comentario e vira tipo: o cast de `Object` sai do codigo e o bug de `ClassCastException` vai para o compilador.
- **Enums (JSR 201)** - `enum` de verdade: tipo seguro, com metodos, campos e `EnumSet`/`EnumMap` otimizados.
- **Anotacoes (JSR 175)** - Metadata na linguagem: `@Override`, `@Deprecated`, `@SuppressWarnings` e a base de todo framework moderno (JPA, JUnit, Spring).
- **Autoboxing/unboxing** - `List<Integer>` aceita `lista.add(42)`; `int` e `Integer` se convertem sozinhos.
- **Varargs** - `String... args` e `printf("%s", ...)` - o metodo com numero variavel de argumentos.
- **For-each e import estatico** - `for (String s : lista)` e `import static java.lang.Math.*`.
- **`java.util.concurrent` (JSR 166)** - `ExecutorService`, `Future`, `ConcurrentHashMap`, `BlockingQueue`, `CountDownLatch`, locks atomicos. A maior contribuicao de biblioteca da historia do Java.
- **`java.util.Scanner`, `ProcessBuilder`, `Instrumentation`** - Entrada de teclado simplificada, execucao de processos com ambiente controlado e agentes de JVM (`-javaagent`).
- **Metadata e ferramentas** - `JConsole` (JMX), `jstack`, `jstat` e o *crash dump* automatico em `hs_err_pid`.

## O exemplo

O exemplo cobre **quatro dos cinco "coins"** (generics, enum, varargs, for-each) e a novidade de biblioteca mais influente - o `ExecutorService`, que substitui a classe `Thread` na mao.

`Novidades5.java`

````java
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static java.lang.Math.max;

public class Novidades5 {

    /** enum de verdade (JSR 201): tipo seguro, com estado e comportamento. */
    enum Moeda {
        BRL(2, "R$"), USD(2, "US$"), BTC(8, "BTC");

        private final int casas;
        private final String simbolo;

        Moeda(int casas, String simbolo) {   // construtor de enum: Java 5
            this.casas = casas;
            this.simbolo = simbolo;
        }

        String formatar(double valor) {
            return simbolo + " " + String.format("%.1f", new Double(valor)) ;
        }
    }

    /** Varargs + generics em metodo estatico. */
    static <T extends Number> double somar(T... valores) {
        double total = 0;
        for (T v : valores) {           // for-each
            total += v.doubleValue();
        }
        return total;
    }

    public static void main(String[] args) throws Exception {
        // Generics: sem cast, sem Object.
        List<String> nomes = new ArrayList<String>();
        nomes.add("generics");
        nomes.add("enum");
        nomes.add("anotacao");

        // Autoboxing no map tipado.
        Map<Moeda, Integer> contagem = new EnumMap<Moeda, Integer>(Moeda.class);
        contagem.put(Moeda.BRL, 1);
        contagem.put(Moeda.BTC, 42);

        System.out.println("Java 5 (2004) - " + nomes);
        System.out.println("  casas decimais do BTC: " + Moeda.BTC.casas);
        System.out.println("  formatado: " + Moeda.USD.formatar(1234.5));
        System.out.println("  autoboxing: " + contagem);

        // varargs + import estatico (max)
        System.out.println("  somar(1,2,3,4.5) = " + somar(1, 2, 3, 4.5)
                + " | max(3,9) = " + max(3, 9));

        // java.util.concurrent: a Thread vira citacao tecnica.
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<String> futuro = pool.submit(new Callable<String>() {
            public String call() {
                return "chamada em " + Thread.currentThread().getName();
            }
        });
        System.out.println("  concurrent: " + futuro.get());
        pool.shutdown();
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 6.0.119.0-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/06-java-5
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=5
make build V=5
```

Detalhe da compilacao deste exemplo: `javac -source 1.5 -target 1.5 + java `.

## Notas e armadilhas

- Os generics do Java 5 sao **apagados em tempo de execucao** (*type erasure*): `List<String>` e `List<Integer>` sao a mesma classe no `.class`. Por isso nao se pode fazer `new T()`.
- `-source 1.5` e aceito pelo javac do JDK 6 (o JDK 8 removeu o suporte a 1.5).

---

[<- indice do monorepo](../../README.md) | [proxima versao](../07-java-6)
