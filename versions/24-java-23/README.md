# Java 23 - 17/09/2024

> **Diretorio:** `versions/24-java-23`  
> **Status:** EOL  
> **JDK do container:** JDK 23  
> **Imagem base:** `eclipse-temurin:23-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=23.0.2-zulu`

Release de ajuste: **comentarios de documentacao em Markdown** (JEP 467, definitivo), **ZGC generacional por padrao** e uma fila de previews - modulos no `import`, classes implicitas, gatherers, structured concurrency, flexible constructor bodies.

## O que entrou nesta versao

- **Comentarios Javadoc em Markdown (JEP 467)** - `///` em vez de `/** */`: negrito, listas, tabelas e ```` ``` ```` de codigo em Markdown, sem HTML na mao. **Definitivo**.
- **ZGC generacional por padrao (JEP 474)** - O modo por geracoes vira o padrao do ZGC: `-XX:+UseZGC` agora roda ZGC generacional (o modo antigo e removido no 24).
- **Module import declarations (preview, JEP 476)** - `import module java.base;` importa todos os pacotes exportados pelo modulo. Definitivo no 25.
- **Primitive types in patterns (preview, JEP 455)** - `case int i ->` e `instanceof int`: pattern matching finalmente com primitivos.
- **Implicitly declared classes (3a preview, JEP 477)** - `void main()` no arquivo solto, com `IO.println` e import de `java.base` automaticos. Definitivo no 25.
- **Class-File API (2a preview, JEP 466) e Stream Gatherers (2a preview, JEP 473)** - Ambas a um passo de virarem definitivas no 24.
- **Structured concurrency (JEP 480) e scoped values (JEP 481)** - 4a e 3a rodadas de preview do Loom.
- **Flexible constructor bodies (JEP 482) e Vector API (8a incubadora, JEP 469)** - Statements antes de `super()`/`this()` e mais uma rodada do vetorizado.
- **Depreciacao do `sun.misc.Unsafe` (JEP 471)** - Os metodos de acesso a memoria do `Unsafe` passam a avisar - a saida do `Unsafe` e gradual.

## O exemplo

O unico recurso **definitivo** e ao mesmo tempo "no codigo" da 23 sao os comentarios de documentacao em Markdown: o `///` e a sintaxe que substitui `/** */` + HTML.

`Novidades23.java`

````java
/// # Java 23 - Javadoc em Markdown (JEP 467)
///
/// O `///` (tres barras) introduz **comentarios de documentacao** escritos em
/// Markdown, e nao em HTML. O `javadoc` gera o mesmo HTML de antes, mas o texto
/// que voce escreve e legivel no editor.
///
/// ## O que da para escrever aqui
///
/// - **negrito**, *italico*, `codigo`
/// - listas, tabelas e citacoes (como este bloco)
/// - blocos de codigo com tres crases
///
/// ```java
/// var exemplo = "bloco de codigo dentro do Javadoc";
/// ```
///
/// | Comando            | Efeito                          |
/// |--------------------|---------------------------------|
/// | `javadoc Arquivo`  | gera o HTML com o Markdown      |
/// | `javac`            | ignora o conteudo dos `///`     |
///
/// @see <a href="https://openjdk.org/jeps/467">JEP 467</a>
public class Novidades23 {

    /// Soma dois inteiros.
    ///
    /// O corpo em Markdown permite explicar a *intencao* e nao o obvio:
    ///
    /// 1. nao ha surpresa com overflow de `int`;
    /// 2. o retorno e o valor matematico da soma.
    ///
    /// @param a parcela esquerda
    /// @param b parcela direita
    /// @return a soma de `a` com `b`
    public static int somar(int a, int b) {
        return a + b;
    }

    public static void main(String[] args) {
        System.out.println("Java 23 (2024) - Javadoc em Markdown (JEP 467, definitivo)");
        System.out.println("  somar(20, 3) = " + somar(20, 3));
        System.out.println("  o doc acima usa /// e Markdown; veja:");
        System.out.println("    javadoc -d /tmp/doc -sourcepath src br.com.Doc");
        System.out.println();
        System.out.println("  Outras novidades da 23 sao preview ou de runtime:");
        System.out.println("   * ZGC generacional por padrao (JEP 474)");
        System.out.println("   * import module java.base;   (JEP 476, preview)");
        System.out.println("   * case int i ->               (JEP 455, preview)");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 23.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/24-java-23
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=23
make build V=23
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- Os comentarios `///` **substituem** `/** */` neste arquivo; misturar os dois no mesmo elemento e erro.
- A 23 nao tem outro recurso definitivo de linguagem: quase tudo o que interessa aqui esta em preview - veja o LTS 25 para o desfecho.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../25-java-24)
