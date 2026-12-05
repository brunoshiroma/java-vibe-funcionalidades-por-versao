# Java 10 - 20/03/2018

> **Diretorio:** `versions/11-java-10`  
> **Status:** EOL (primeira release do ciclo de 6 meses)  
> **JDK do container:** JDK 10  
> **Imagem base:** `azul/zulu-openjdk:10`  
> **SDKMAN (`.sdkmanrc`):** `java=10.0.2-zulu`

O novo calendario de **releases a cada 6 meses comeca aqui** (JEP 322). A estrela e o **`var`** - inferencia de tipo para variaveis locais, a mudanca de sintaxe mais pedida depois das lambdas.

## O que entrou nesta versao

- **Inferencia de tipo local: `var` (JEP 286)** - `var lista = new ArrayList<String>()` sem escrever o tipo duas vezes. Vale para locais, `for` e try-with-resources - **nao** vale para campos, parametros ou retorno.
- **Versionamento baseado em tempo (JEP 322)** - A versao vira `$FEATURE.$INTERIM.$UPDATE` e todo release de marco/setembro recebe um numero novo. Fim do `1.` pela ultima vez.
- **Consciencia de container** - `-XX:ActiveProcessorCount`, memoria e CPUs lidas do cgroup: o Java passa a respeitar os limites do Docker sem flags.
- **CDS de aplicacao (JEP 310)** - Compartilhamento de classes da aplicacao em arquivo de *archive*: startup mais rapido.
- **Consolidacao do repositorio** - JDK forest unico no Mercurial (JEP 296) e `javah` removido (JEP 313), substituido por `javac -h`.
- **G1: paralelismo no Full GC (JEP 307)** - O Full GC do G1 vira paralelo, evitando as pausas longas em *stop-the-world*.
- **Handshake de thread (JEP 312)** - `ThreadLocal` e safepoints por thread: menos pausas globais e a base das virtual threads.
- **Graal como JIT experimental (JEP 317)** - Ja no 10: compilador escrito em Java, `-XX:+UnlockExperimentalVMOptions -XX:+UseJVMCICompiler`.

## O exemplo

O exemplo e o `var` no seu melhor caso - e nos limites que ele tem, como `var` em laco, em `Map.of` e a diferenca entre `var` do Java e `let` de linguagens dinamicas.

`Novidades10.java`

````java
import java.util.ArrayList;
import java.util.Map;

public class Novidades10 {

    public static void main(String[] args) {
        System.out.println("Java 10 (2018) - var e o novo ciclo de releases");

        // 1) var: o compilador infere o tipo ESTATICO da expressao a direita.
        var nomes = new ArrayList<String>();
        nomes.add("var");
        var limite = 1_000_000;
        var map = Map.of("CDS", "JEP 310", "G1", "JEP 307", "Graal", "JEP 317");

        System.out.println("  var  guarda o tipo: " + nomes.getClass().getName());
        System.out.println("  (nao e Object nem List - e ArrayList<String>)");

        // 2) var em for-each e em for classico.
        for (var nome : nomes) {
            System.out.println("  for-each com var : " + nome);
        }
        for (var i = 0; i < 2; i++) {
            System.out.println("  for com var      : i=" + i + " limite=" + limite);
        }

        // 3) var em variavel de try-with-resources (o try em si, no 10, e o classico).
        var sb = new StringBuilder("concat");
        sb.append(" com var");
        System.out.println("  var com StringBuilder: " + sb);

        // 4) var NAO pode ser usado em: campo, parametro, retorno, nem sem inicializador.
        //    var campo = 1;              // erro de compilacao
        //    var vazio;                  // erro: sem inicializador nao ha tipo a inferir

        System.out.println("  CPUs que a JVM ve (container-aware): "
                + Runtime.getRuntime().availableProcessors());
        System.out.println("  versao: " + System.getProperty("java.version")
                + "  |  release novo a cada 6 meses (JEP 322)");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 10.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/11-java-10
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=10
make build V=10
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- `var` **nao** e tipagem dinamica: e acucar sintatico. O bytecode e exatamente o mesmo de `ArrayList<String> nomes = ...`.
- O ciclo de 6 meses comeca no 10: releases nao-LTS como esta tem suporte de 6 meses e viram EOL quando o proximo sai.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../12-java-11)
