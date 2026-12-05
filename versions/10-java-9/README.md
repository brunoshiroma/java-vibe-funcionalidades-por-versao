# Java 9 - 21/09/2017

> **Diretorio:** `versions/10-java-9`  
> **Status:** EOL  
> **JDK do container:** JDK 9  
> **Imagem base:** `azul/zulu-openjdk:9`  
> **SDKMAN (`.sdkmanrc`):** `java=9.0.7-zulu`

Tres anos e meio depois do Java 8, o **Projeto Jigsaw** entrega o **sistema de modulos da plataforma (JPMS)**: o `classpath` deixa de ser a unica opcao. Junto vem o **JShell**, `List.of`, `try`-with-resources melhorado e o **G1 como coletor padrao**.

## O que entrou nesta versao

- **Sistema de modulos (JPMS, JSR 376)** - `module-info.java` declara `requires`/`exports`/`opens`/`uses`/`provides`: resolucao em tempo de compilacao, encapsulamento real e `jlink` para gerar imagens enxutas.
- **JDK modular e `jlink`** - O proprio JDK e modular. `jlink` monta um runtime sob medida (o `java.base` tem ~10 MB).
- **JShell (JEP 222)** - REPL oficial: `jshell` avalia expressoes, classes e metodos sem compilar arquivo.
- **Metodos de fabrica em colecoes** - `List.of()`, `Set.of()`, `Map.of()`, `Map.ofEntries()`: literais imutaveis sem `Arrays.asList`.
- **`private` em interface e `try`-com-recurso efetivo** - Metodos `private` em interface (JEP 213) e a variavel final efetiva servindo de recurso no `try`.
- **Stream API** - `takeWhile`, `dropWhile`, `ofNullable` e `iterate` com predicado de saida.
- **`Flow` (reactive streams) e VarHandles** - `java.util.concurrent.Flow` (JEP 266) padroniza publishe/ subscriber, base do Reactive Streams. `VarHandle` (JEP 193) substitui `Unsafe` em parte.
- **G1 e multiversao de JAR** - G1 vira o coletor padrao no servidor (JEP 248) e `Multi-Release JAR` (JEP 238) permite codigo especifico por versao.
- **Fim dos modulos Java EE** - `-Xbootclasspath` e `rt.jar` morrem com o JDK modular; `jre` separado tambem acaba.

## O exemplo

Este e o **unico** exemplo do monorepo que nao caberia antes de 2017: sao dois arquivos, um `module-info.java` e uma classe, compilados com `--module-source-path` e executados com `--module-path` + `-m`.

`module-info.java`

````java
/**
 * A declaracao que define o Java 9: um modulo nomeado.
 * Compila junto com o codigo e vira 'module-info.class'.
 */
module saudacao {

    requires java.logging;   // dependencia explicita de um modulo do JDK

    exports br.com.exemplo;  // o que este modulo publica para os demais
}
````

`Main.java`

````java
package br.com.exemplo;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        System.out.println("Java 9 (2017) - o fim do classpath como unica opcao");

        // 1) A propria classe sabe em que modulo ela vive.
        Module meuModulo = Main.class.getModule();
        System.out.println("  modulo atual        : " + meuModulo.getName());
        System.out.println("  nomeado (nao anonimo): " + meuModulo.isNamed());
        System.out.println("  requires java.logging: " + meuModulo.getDescriptor()
                .requires().stream().anyMatch(r -> r.name().equals("java.logging")));

        // 2) Fabricas de colecao imutaveis (JEP 269).
        List<String> recursos = List.of("modulos", "JShell", "G1 padrao", "List.of");
        Map<String, Integer> versao = Map.of("Java 8", 2014, "Java 9", 2017);
        System.out.println("  List.of             : " + recursos);
        System.out.println("  Map.of              : " + versao);

        // 3) log via modulo do JDK (requires java.logging).
        LOG.info("java.util.logging e um modulo: java.base nao o contem");

        // 4) Stream.ofNullable (JEP 269 tambem na Stream API).
        System.out.println("  Stream.ofNullable   : "
                + java.util.stream.Stream.ofNullable(null).count() + " elemento(s)");

        System.out.println("  Comando equivalente : java --module-path out -m saudacao/br.com.exemplo.Main");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 9.0.7-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/10-java-9
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=9
make build V=9
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- Modulo **nao** substitui dependencia externa: continua sendo possivel usar `--class-path` normalmente (e a maioria dos projetos de 2017 nao migrou).
- `--module-source-path src` espera `src/<nome-do-modulo>/...` - e por isso que a estrutura de diretorios deste exemplo e diferente das demais.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../11-java-10)
