# Java 25 (LTS) - 16/09/2025

> **Diretorio:** `versions/26-java-25`  
> **Status:** LTS (atual)  
> **JDK do container:** JDK 25  
> **Imagem base:** `eclipse-temurin:25-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=25.0.5.1+2-tem`

O LTS atual: **arquivos compactos e `main` de instancia** (JEP 512), **declaracoes de import de modulo** (JEP 511), **corpos de construtor flexiveis** (JEP 513) e **scoped values** (JEP 506) ficam definitivos. No runtime: **AOT em qualquer GC**, **compact object headers** e **Shenandoah geracional**.

## O que entrou nesta versao

- **Arquivos-fonte compactos e `main` de instancia (JEP 512)** - **Definitivo**: um `.java` sem `class`, sem `public static void main(String[])` - so `void main()` e `IO.println`. Executavel com `java Arquivo.java`.
- **Declaracoes de import de modulo (JEP 511)** - `import module java.base;` importa todo o modulo de uma vez: menos 20 imports no topo do arquivo.
- **Corpos de construtor flexiveis (JEP 513)** - Statements **antes** de `super(...)`/`this(...)`: validar e preparar argumentos antes da chamada.
- **Scoped values definitivos (JEP 506)** - `ScopedValue.where(...).run(...)`: dados imutaveis compartilhados com a chamada, por um preco muito menor que `ThreadLocal`.
- **Structured concurrency (5a preview, JEP 505) - final no 28** - `StructuredTaskScope` quase pronto; vira definitivo no Java 28.
- **Key Derivation Function API (JEP 510) e PEM (preview, JEP 470)** - Derivacao de chave (HKDF, Argon2 pelo provedor) na API padrao; e leitura/escrita de chaves e certificados em PEM.
- **Compact object headers (JEP 519), AOT (JEP 514/515) e Shenandoah geracional (JEP 521)** - Cabecalho de 64 bits por objeto, cache AOT com flags ergonomicas e profiling de metodos, e Shenandoah com geracoes.
- **Primitive types in patterns (3a preview, JEP 507), stable values (JEP 502), Vector API (10a incubadora, JEP 508)** - O que ainda nao fechou.
- **Fim do port 32 bits x86 (JEP 503)** - O `x86` de 32 bits e removido de vez do OpenJDK.

## O exemplo

O exemplo e o **arquivo compacto**: `src/Compacto.java` nao tem `class`, nao tem `public static` e nao tem `String[] args`. E o formato que o JEP 512 tornou definitivo - o `run.sh` compila e executa igual.

`Compacto.java`

````java
// Java 25 (JEP 512, DEFINITIVO) - compact source file.
//
// Sem 'public class X', sem 'public static void main(String[] args)',
// sem import de java.lang. O compilador cria a classe implicita e a
// classe e executavel com: java src/Compacto.java
//
// (aqui ela e compilada para ./out e executada pelo scripts/run.sh)

void main() {
    System.out.println("Java 25 (2025) - LTS: arquivo compacto, sem 'class' nem 'static'");

    var versao = new Versao(25, "LTS");
    System.out.println("  " + versao);

    // Sem 'import java.util.*': declaracoes de import de modulo (JEP 511)
    // permitem importar o modulo inteiro de uma vez:
    //     import module java.base;
    var frutas = java.util.List.of("banana", "maca", "uva");
    frutas.stream().sorted().forEach(f -> System.out.println("  fruta: " + f));

    // Em arquivo compacto, 'IO.println("...")' e o atalho de System.out.println
    // (a classe java.lang.IO e importada automaticamente do java.base).
    System.out.println("  instance main method: nao ha mais o ritual do String[] args");
}

/// Record de apoio: no arquivo compacto ele e membro da classe implicita.
record Versao(int numero, String tipo) {
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 25.0.5.1+2-tem, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/26-java-25
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=25
make build V=25
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- Em arquivo compacto, o `main` pode ser `void main()`, `void main(String[] args)`, com ou sem `static`: o compilador aceita a forma mais simples.
- `IO.println` (classe `java.lang.IO`) so existe quando ha um arquivo compacto/implicitamente declarado - em classe nomeada, continue usando `System.out`.
- O 25 e o LTS **atual** (set/2025); o proximo LTS e o 29, em setembro de 2027.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../27-java-26)
