# Java 20 - 21/03/2023

> **Diretorio:** `versions/21-java-20`  
> **Status:** EOL  
> **JDK do container:** JDK 20  
> **Imagem base:** `eclipse-temurin:20-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=20.0.2-zulu`

Release de consolidacao: **record patterns aninhados**, **scoped values** e **structured concurrency** em incubacao, FFM na segunda preview. A linguagem praticamente nao muda - e e a ante-sala do LTS 21.

## O que entrou nesta versao

- **Record patterns (2a preview, JEP 432)** - Patterns de record **aninhados** e mais flexiveis, incluindo `var` e genericos no pattern.
- **Pattern matching no `switch` (4a preview, JEP 433)** - Ajustes em `null`, exaustividade e *dominance* entre patterns.
- **Scoped values (incubadora, JEP 429)** - Alternativa a `ThreadLocal` para dados imutaveis compartilhados - a peca do Loom que vira final no 25.
- **Structured concurrency (2a incubadora, JEP 437)** - `StructuredTaskScope` revisado, com melhorias de API apos o feedback de 2022.
- **FFM API (2a preview, JEP 434)** - A API de memoria estrangeira ganha `Arena`/`MemoryLayout` mais coerentes e acesso a simbolos por `SymbolLookup`.
- **Virtual threads (2a preview, JEP 436)** - Primeira otimizacao interna: o custo do pinning e reduzido antes de virar final.
- **Vector API (5a incubadora, JEP 438)** - Suporte a operacoes de *mask* e melhor desempenho.
- **Desempenho geral** - Melhorias de startup, CDS e escalabilidade do `synchronized`.

## O exemplo

O foco do exemplo sao os **record patterns aninhados** - o recurso que, definitivo, deixa o codigo de parsing de dados muito mais direto - ainda como preview.

`Novidades20.java`

````java
/**
 * Java 20 (2023) - record patterns aninhados (JEP 432, preview) e
 * pattern matching no switch (JEP 433, 4a preview).
 * Compile: javac --enable-preview --release 20
 */
public class Novidades20 {

    record Ponto(int x, int y) {}
    record Linha(Ponto inicio, Ponto fim) {}
    record Caixa(String nome, Linha contorno) {}

    // Um pattern para cada nivel da estrutura - sem um unico getX().
    static String descrever(Object o) {
        return switch (o) {
            case Caixa(String nome, Linha(Ponto(int x1, int y1), Ponto(int x2, int y2))) ->
                    "caixa '" + nome + "' de (" + x1 + "," + y1 + ") ate (" + x2 + "," + y2 + ")";
            case Linha(Ponto(int x1, int y1), Ponto(int x2, int y2)) ->
                    "linha de (" + x1 + "," + y1 + ") a (" + x2 + "," + y2 + ")";
            case Ponto(int x, int y) -> "ponto " + x + "," + y;
            default -> "desconhecido";
        };
    }

    public static void main(String[] args) {
        System.out.println("Java 20 (2023) - record patterns aninhados (preview)");

        System.out.println("  " + descrever(new Ponto(1, 2)));
        System.out.println("  " + descrever(new Linha(new Ponto(0, 0), new Ponto(10, 10))));
        System.out.println("  " + descrever(new Caixa("janela",
                new Linha(new Ponto(1, 1), new Ponto(2, 2)))));
        System.out.println("  " + descrever("nao e record nenhum"));

        // O que isso substitui (o "antes", ainda valido e mais verboso):
        Object obj = new Linha(new Ponto(3, 3), new Ponto(4, 4));
        if (obj instanceof Linha) {
            Linha l = (Linha) obj;
            System.out.println("  antes: cast explicito -> " + l.inicio().x() + "," + l.inicio().y());
        }
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 20.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/21-java-20
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=20
make build V=20
```

Detalhe da compilacao deste exemplo: `javac --enable-preview --release 20 + java --enable-preview`.

## Notas e armadilhas

- Aninhar patterns funciona porque `record` de `record` gera metodo de acesso: o compilador desce a arvore e extrai as folhas.
- A eliminacao do `case null` obrigatorio e o motivo de o `default` continuar necessario em seletores que nao sao `sealed`.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../22-java-21)
