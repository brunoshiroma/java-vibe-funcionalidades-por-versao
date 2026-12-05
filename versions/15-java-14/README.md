# Java 14 - 17/03/2020

> **Diretorio:** `versions/15-java-14`  
> **Status:** EOL  
> **JDK do container:** JDK 14  
> **Imagem base:** `azul/zulu-openjdk:14`  
> **SDKMAN (`.sdkmanrc`):** `java=14.0.2-zulu`

O `switch` expression **vira definitivo** (JEP 361) e o Java ganha a **NPE explicativa** mais util da historia da linguagem. Tambem entram **records** e **pattern matching** em preview, e o **CMS e o Pack200** sao removidos.

## O que entrou nesta versao

- **`switch` expression definitivo (JEP 361)** - Chega de `--enable-preview`: `case X -> valor`, `yield` e exaustividade com `enum`/`sealed` viram parte da linguagem.
- **NPE util (JEP 358)** - `Helpful NullPointerExceptions`: a mensagem diz *o que* era nulo e *qual* metodo foi chamado, em vez do inutil "null".
- **Records (preview, JEP 359)** - `record Ponto(int x, int y) {}` gera construtor, `equals`, `hashCode` e `toString`. Definitivo no 16.
- **Pattern matching para `instanceof` (preview, JEP 305)** - `if (obj instanceof String s)` - sem cast depois do `if`.
- **JFR Event Streaming (JEP 349)** - Consumir eventos do Flight Recorder em tempo real via API, e nao so em arquivo `.jfr`.
- **Remocao de CMS e Pack200 (JEP 363/367)** - O coletor Concurrent Mark Sweep e as ferramentas `.pack` saem do JDK - o primeiro grande "remove" de GC.
- **NIO em memoria nao-volatil (JEP 352)** - `FileChannel.map` com `MapMode` sobre NVM/persistent memory.
- **`java.lang.Record` e serializacao** - A classe base `Record` entra no `java.lang` e o suporte a serializacao de records e ajustado.

## O exemplo

O exemplo e a mudanca que mais se percebe no dia a dia: `switch` que devolve valor **sem flag nenhuma**, mais a NPE que aponta a linha e o motivo exato.

`Novidades14.java`

````java
public class Novidades14 {

    enum Estacao { VERAO, OUTONO, INVERNO, PRIMAVERA }

    /** Agora definitivo: nao precisa de --enable-preview (JEP 361). */
    static String roupa(Estacao e) {
        return switch (e) {
            case VERAO -> "camiseta";
            case OUTONO, PRIMAVERA -> "jaqueta leve";
            case INVERNO -> "casaco";
        };
    }

    static int diasUteis(Estacao e) {
        // Formas antigas e novas convivem; o compilador checa exaustividade.
        return switch (e) {
            case VERAO -> 5;
            case OUTONO, PRIMAVERA -> {
                int dias = 5;
                yield dias;                 // yield tambem e definitivo aqui
            }
            case INVERNO -> 0;
        };
    }

    public static void main(String[] args) {
        System.out.println("Java 14 (2020) - switch expression definitivo + NPE explicativa");

        for (Estacao e : Estacao.values()) {
            System.out.println("  " + e + " -> " + roupa(e) + " (" + diasUteis(e) + " dias uteis)");
        }

        // JEP 358: a mensagem da NPE diz o que era nulo (ligada por padrao no 14).
        try {
            String nomeCompleto = null;
            nomeCompleto.trim();
        } catch (NullPointerException e) {
            System.out.println("  NPE explicativa: " + e.getMessage());
        }

        // JEP 359 (preview, com --enable-preview):
        //   record Ponto(int x, int y) {}
        // O Java 16 torna isso definitivo - veja o diretorio 17-java-16.
        System.out.println("  CMS e Pack200 foram removidos no 14 (JEP 363/367)");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 14.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/15-java-14
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=14
make build V=14
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- No 14 a NPE ajudativa **e** ligada por padrao; ela pode ser desligada com `-XX:-ShowCodeDetailsInExceptionMessages` por causa do custo de montar a mensagem.
- Records e `instanceof` com pattern ainda sao preview no 14 - por isso este exemplo nao os usa.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../16-java-15)
