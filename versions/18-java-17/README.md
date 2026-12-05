# Java 17 (LTS) - 14/09/2021

> **Diretorio:** `versions/18-java-17`  
> **Status:** LTS  
> **JDK do container:** JDK 17  
> **Imagem base:** `eclipse-temurin:17-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=17.0.21.1+2-tem`

**Sealed classes definitivas** e o primeiro LTS a fechar o tripé `record` + `sealed` + pattern matching. Traz tambem **geradores de numeros aleatorios**, o **port macOS/AArch64**, o **fim do salto `RMI Activation`** e o **encapsulamento forte total** dos internos do JDK.

## O que entrou nesta versao

- **Sealed classes definitivas (JEP 409)** - `sealed interface` + `permits` (ou classes no mesmo arquivo): hierarquia fechada, o que permite ao `switch` ser exaustivo.
- **Pattern matching para `switch` (preview, JEP 406)** - `case Circulo c ->` em um `switch`: o passo que faltava para dispensar o `if/else instanceof` em cascata.
- **Genericos: `sealed` + `record` + pattern = exaustividade** - O compilador passa a verificar `switch` sem `default` sobre hierarquia selada.
- **Geradores de numeros aleatorios (JEP 356)** - `RandomGenerator` com `RandomGeneratorFactory`, `SplittableRandom`, `Xoroshiro128Plus` e algoritmos com menos colisao.
- **Portes macOS/AArch64 e Metal** - JEP 391 (Apple Silicon) e pipeline de rendering `Metal` para Swing (JEP 382).
- **Depreciacao do `SecurityManager` (JEP 411)** - Marcado para remocao; vira excecao no 24.
- **Fim do AOT e JIT experimental (JEP 410)** - O `jaotc`/Graal como JIT experimental sai do JDK; `RMI Activation` tambem (JEP 407).
- **Encapsulamento forte dos internos (JEP 403)** - `sun.misc.Unsafe` e pacotes internos fechados por completo: `--add-opens` passa a ser obrigatorio.
- **Restaurar `strictfp` (JEP 306) e FFM (JEP 412)** - Ponto flutuante estrito por padrao (como era antes do 1.4) e incubacao da API de `Foreign Function & Memory`.

## O exemplo

Sealed + pattern matching no `switch` (preview no 17) + a **checagem de exaustividade** que dispensa `default`. A compilacao usa `--enable-preview --release 17`.

`Novidades17.java`

````java
/**
 * Java 17 (2021) - LTS: sealed classes definitivas (JEP 409) e
 * pattern matching no switch em preview (JEP 406).
 * Compile: javac --enable-preview --release 17
 */
public class Novidades17 {

    /** Hierarquia FECHADA: so estes tres podem implementar Forma (JEP 409). */
    sealed interface Forma permits Circulo, Quadrado, Retangulo {}

    record Circulo(double raio) implements Forma {}
    record Quadrado(double lado) implements Forma {}
    record Retangulo(double base, double altura) implements Forma {}

    /** Sem 'default': o compilador sabe que os 3 casos cobrem tudo. */
    static double area(Forma f) {
        return switch (f) {
            case Circulo c -> Math.PI * c.raio() * c.raio();
            case Quadrado q -> q.lado() * q.lado();
            case Retangulo r -> r.base() * r.altura();
        };
    }

    static String descricao(Forma f) {
        return switch (f) {
            case Circulo c -> "circulo de raio " + c.raio();
            case Quadrado q -> "quadrado de lado " + q.lado();
            case Retangulo r -> "retangulo " + r.base() + "x" + r.altura();
        };
    }

    public static void main(String[] args) {
        System.out.println("Java 17 (2021) - LTS: sealed + pattern matching (preview)");

        Forma[] formas = { new Circulo(2), new Quadrado(3), new Retangulo(2, 5) };
        for (Forma f : formas) {
            System.out.printf("  %-28s area = %.2f%n", descricao(f), area(f));
        }

        System.out.println("  a hierarquia selada deixa o switch exaustivo SEM 'default'");
        System.out.println("  (se alguem criar uma subclasse nova, o codigo para de compilar)");

        // JEP 356: a API de geradores aleatorios agora e uma fabrica por algoritmo.
        // Cuidado: nomes como "Xoroshiro128Plus" nao estao em all() - use os LXM.
        System.out.println("  geradores disponiveis: "
                + java.util.random.RandomGeneratorFactory.all()
                        .map(f -> f.name())
                        .filter(n -> n.startsWith("L"))
                        .sorted()
                        .limit(3)
                        .collect(java.util.stream.Collectors.joining(", ")));
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 17.0.21.1+2-tem, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/18-java-17
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=17
make build V=17
```

Detalhe da compilacao deste exemplo: `javac --enable-preview --release 17 + java --enable-preview`.

## Notas e armadilhas

- Pattern matching no `switch` e preview aqui; no Java 21 (JEP 441) fica definitivo - compare com `21-java-21`.
- `sealed` + `record` + `switch` exaustivo e o combo que virou idiomatico: os frameworks usam isso em vez de `instanceof` em cadeia.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../19-java-18)
