# Java 7 - 28/07/2011

> **Diretorio:** `versions/08-java-7`  
> **Status:** Historica (EOL)  
> **JDK do container:** JDK 7  
> **Imagem base:** `azul/zulu-openjdk:7`  
> **SDKMAN (`.sdkmanrc`):** `java=7.0.352.0-zulu`

Cinco anos depois do Java 6, o 7 trouxe o **`invokedynamic`** (a base para lambdas), o **diamond**, **try-with-resources**, **Strings no `switch`**, **multi-catch**, **NIO.2** e o **Fork/Join**. Foi a release que abriu caminho para o Java 8.

## O que entrou nesta versao

- **`invokedynamic` (JSR 292)** - Novo bytecode para despacho dinamico: e o que torna lambdas (8), `String` concat (9) e as linguagens da JVM viaveis.
- **Operador diamond `<>`** - `new HashMap<>()` sem repetir os parametros de tipo.
- **`try`-with-resources (ARM)** - Recursos `AutoCloseable` fechados automaticamente - fim do `try/finally` com `close()` nulo.
- **`switch` com `String`** - Motivo numero um de reclamacao da decada anterior, finalmente resolvido (compila para `hashCode` + `equals`).
- **Multi-catch e rethrow refinado** - `catch (IOException | SQLException e)` e `throw e` com o tipo exato do metodo.
- **Literais numericos** - `1_000_000` e `0b1010_1010`.
- **NIO.2 (JSR 203)** - `java.nio.file.Path`, `Files`, *watch service*, links simbolicos, copia/move de diretorios e `FileSystem` alternativo (zip!).
- **Fork/Join Framework** - `RecursiveTask` com *work stealing*: paralelismo de dados de alto nivel (vira a base dos streams do 8).
- **G1 GC (experimental) + `invokedynamic`** - Primeiro passo do coletor que se tornou padrao no 9.

## O exemplo

O exemplo usa os quatro recursos que mudaram o codigo do dia a dia: **diamond, `switch` com `String`, try-with-resources e multi-catch** - mais `ForkJoinPool`, so para provar que a paralelizacao ficou mais simples.

`Novidades7.java`

````java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.TimeUnit;

public class Novidades7 {

    public static void main(String[] args) throws Exception {
        System.out.println("Java 7 (2011)");

        // 1) Operador diamond: adivinhacao do tipo do lado direito.
        Map<String, List<String>> porAno = new HashMap<>();
        porAno.put("2011", new ArrayList<String>());
        porAno.get("2011").add("diamond");
        System.out.println("  diamond     : " + porAno);

        // 2) switch com String (queria desde sempre).
        String recurso = "resources";
        switch (recurso) {
            case "diamond":
                System.out.println("  switch      : diamond"); break;
            case "resources":
                System.out.println("  switch com String: try-with-resources"); break;
            default:
                System.out.println("  switch      : outro"); break;
        }

        // 3) try-with-resources + multi-catch + literais com underline.
        int umMilhao = 1_000_000;
        int mascara = 0b1010_1010;
        try (BufferedReader r = new BufferedReader(new StringReader("linha A\nlinha B"))) {
            String l;
            while ((l = r.readLine()) != null) {
                System.out.println("  ARM leu     : " + l);
            }
        }

        try {
            Integer.parseInt("nao-e-numero");
        } catch (NumberFormatException | IllegalStateException e) {   // multi-catch
            System.out.println("  multi-catch : " + e.getClass().getSimpleName());
        }

        System.out.println("  literais    : " + umMilhao + " e " + mascara);

        // 4) Fork/Join: dividir para conquistar com work stealing.
        ForkJoinPool pool = new ForkJoinPool();
        Long soma = pool.invoke(new SomaAte(1, 1_000_000));
        System.out.println("  fork/join   : soma de 1..1.000.000 = " + soma);
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.SECONDS);
    }

    static class SomaAte extends RecursiveTask<Long> {
        private final int de, ate;
        SomaAte(int de, int ate) { this.de = de; this.ate = ate; }

        protected Long compute() {
            if (ate - de < 10_000) {
                long s = 0;
                for (int i = de; i <= ate; i++) s += i;
                return s;
            }
            int meio = (de + ate) / 2;
            SomaAte esq = new SomaAte(de, meio);
            esq.fork();
            SomaAte dir = new SomaAte(meio + 1, ate);
            return dir.compute() + esq.join();
        }
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 7.0.352.0-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/08-java-7
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=7
make build V=7
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- `try`-with-resources com variavel ja declarada so chegou no Java 9 (`try (r)`).
- Muitas ideias do Java 7 vinham do projeto **Coin** - eram para ser pequenas, e acabaram grandes.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../09-java-8)
