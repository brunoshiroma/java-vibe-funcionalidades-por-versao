# Java 22 - 19/03/2024

> **Diretorio:** `versions/23-java-22`  
> **Status:** EOL  
> **JDK do container:** JDK 22  
> **Imagem base:** `eclipse-temurin:22-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=22.0.2-zulu`

Release com **duas finalizacoes importantes**: **variaveis sem nome** (`_`, JEP 456) e a **Foreign Function & Memory API** (JEP 454), que aposenta o JNI na pratica. Quase tudo o mais esta em preview: templates de string, gatherers, classes implicitas, structured concurrency.

## O que entrou nesta versao

- **Variaveis e patterns sem nome (JEP 456)** - `_` para dizer "sei que existe, mas nao uso": em `catch`, `for`, try-with-resources, lambda e pattern de record.
- **Foreign Function & Memory API (JEP 454)** - **Final**: chamar bibliotecas nativas (`Linker`, `SymbolLookup`) e alocar memoria fora do heap (`Arena`, `MemorySegment`) sem JNI e sem `Unsafe`.
- **Region pinning for G1 (JEP 423)** - JNI nao desabilita mais o G1 por inteiro: reduz pausas em aplicacoes com criticais secoes nativas.
- **Stream Gatherers (preview, JEP 461)** - Operacao intermediaria **customizavel** (`Stream.gather`) - janelas, scan, fold - que vira definitiva no 24.
- **Implicitamente declaradas e `main` de instancia (preview, JEP 463)** - Arquivo `.java` sem `class`, sem `public static`: a porta de entrada para quem esta aprendendo. Vira definitivo no 25.
- **Templates de string (2a preview, JEP 459)** - `STR."Ola \{nome}"`. Recurso que **nao** avancou: foi retirado antes de virar definitivo.
- **Structured concurrency (JEP 462) e scoped values (JEP 464)** - Previews do Loom: `StructuredTaskScope` (final no 28) e `ScopedValue` (final no 25).
- **Class-File API (preview, JEP 457) e Vector API (7a incubadora, JEP 460)** - API padrao para ler/gerar `.class` (substitui ASM/BCEL) - definitiva no 24.
- **`super()` antes de `this()` (preview, JEP 447)** - Statements antes da chamada explicita de construtor.

## O exemplo

O exemplo usa as duas coisas **definitivas** da versao: `_` (a variavel sem nome) e o FFM (`Arena` + `MemorySegment`), que aloca memoria fora do heap **sem JNI**.

`Novidades22.java`

````java
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.List;
import java.util.Map;

public class Novidades22 {

    public static void main(String[] args) {
        System.out.println("Java 22 (2024) - variaveis sem nome e FFM API definitivos");

        // 1) Variavel sem nome (JEP 456): o '_' documenta a intencao.
        try {
            Integer.parseInt("isto-nao-e-numero");
        } catch (NumberFormatException _) {          // nao precisamos da excecao
            System.out.println("  catch (_)  : a excecao foi tratada sem receber nome");
        }

        // Unnamed patterns em record/switch tambem valem, mas o caso classico e o for.
        for (String _ : List.of("a", "b", "c")) {
            System.out.println("  for (_)    : iterando sem se importar com o item");
        }

        Map<String, Integer> estoque = Map.of("teclado", 3, "mouse", 7);
        estoque.forEach((produto, quantidade) ->
                System.out.println("  lambda     : " + produto + " -> " + quantidade));

        // 2) Foreign Function & Memory API (JEP 454) - FINAL nesta versao.
        //    Memoria nativa gerenciada pelo try-with-resources, sem Unsafe.
        try (Arena arena = Arena.ofConfined()) {
            long tamanho = 3L * ValueLayout.JAVA_INT.byteSize();
            MemorySegment dados = arena.allocate(tamanho);
            for (int i = 0; i < 3; i++) {
                dados.set(ValueLayout.JAVA_INT, (long) i * 4, (i + 1) * 100);
            }
            long soma = 0;
            for (int i = 0; i < 3; i++) {
                soma += dados.get(ValueLayout.JAVA_INT, (long) i * 4);
            }
            System.out.println("  FFM API    : " + dados.byteSize()
                    + " bytes fora do heap, soma=" + soma);
            System.out.println("  endereco nativo: " + dados.address());
        }   // Arena fechada aqui: memoria devolvida ao SO, sem free() manual

        System.out.println("  FFM substitui o JNI: Linker + SymbolLookup + Arena");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 22.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/23-java-22
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=22
make build V=22
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- `_` **e** uma palavra-chave a partir do 22: se o seu codigo usava `_` como nome de variavel ou de lambda, ele para de compilar (e o compilador diz exatamente onde).
- O FFM e uma API de **preview do JDK 21/22**: se voce marcar um metodo como `@PreviewFeature`... nada disso: a partir do 22 o pacote `java.lang.foreign` e definitivo.
- Templates de string (JEP 459) foram **retirados** depois desta preview - nao aposte neles.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../24-java-23)
