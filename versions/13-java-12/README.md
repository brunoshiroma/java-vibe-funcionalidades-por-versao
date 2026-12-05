# Java 12 - 19/03/2019

> **Diretorio:** `versions/13-java-12`  
> **Status:** EOL  
> **JDK do container:** JDK 12  
> **Imagem base:** `azul/zulu-openjdk:12`  
> **SDKMAN (`.sdkmanrc`):** `java=12.0.2-zulu`

Release curta e de transicao: **`switch` expression (preview)**, **Shenandoah GC**, CDS padrao e a API de constantes do `class` file. Foi o primeiro vislumbre do *pattern matching*.

## O que entrou nesta versao

- **`switch` expression (preview, JEP 325)** - O `switch` passa a **produzir valor** com `case X -> valor`, sem `break`. Em bloco, o valor sai com `break <valor>` (o `yield` so chega no 13).
- **Shenandoah GC (JEP 189, experimental)** - Coletor de baixissima pausa (Red Hat) focado em latencia, com `-XX:+UnlockExperimentalVMOptions -XX:+UseShenandoahGC`.
- **CDS por padrao (JEP 341)** - O arquivo de classes compartilhado passa a ser gerado no build do JDK e ligado por padrao: startup menor sem configuracao.
- **API de constantes do `class` file (JEP 334)** - `java.lang.constant`: descritores e constantes do formato `.class` para geradores de bytecode.
- **`String.indent()` e `String.transform()`** - Dois utilitarios que estreiam no 12: indentar texto multilinha e aplicar uma funcao a string sem quebrar o encadeamento.
- **G1: devolucao de memoria e abortive mixed GC** - `-XX:+G1PeriodicGCInterval` e coleta mista abortavel (JEP 344/346) reduzem pausas e RSS em ambientes conteinerizados.
- **Suite de microbenchmark (JEP 230) e `One AArch64 Port` (JEP 340)** - JMH embutido no JDK para medir de verdade; port unico aarch64 (o `arm64` do Mac/ARM).

## O exemplo

O exemplo demonstra a **`switch` expression** com a sintaxe original de 2019 (com `break valor`) - a API mudou no Java 13/14, e e isso que torna esta versao interessante de ter no repositorio.

`Novidades12.java`

````java
public class Novidades12 {

    public static void main(String[] args) {
        System.out.println("Java 12 (2019) - switch expressions (preview)");

        int mes = 3;

        // JEP 325: o switch agora DEVOLVE valor. Observe o '->' e a ausencia de break.
        String estacao = switch (mes) {
            case 12, 1, 2 -> "verao";
            case 3, 4, 5 -> "outono";
            case 6, 7, 8 -> "inverno";
            case 9, 10, 11 -> "primavera";
            default -> throw new IllegalArgumentException("mes invalido: " + mes);
        };
        System.out.println("  mes " + mes + " -> " + estacao);

        // Bloco com varios statements: no Java 12 o valor sai com 'break valor'.
        // (o 'yield' so aparece no Java 13 - JEP 354)
        int dias = switch (mes) {
            case 4, 6, 9, 11 -> 30;
            case 2 -> 28;
            default -> {
                int trintaEUm = 31;
                break trintaEUm;
            }
        };
        System.out.println("  dias do mes       : " + dias);

        // Uso como statement tambem funciona (nao precisa de 'break' no '->').
        switch (estacao) {
            case "verao" -> System.out.println("  dica: protetor solar");
            case "inverno" -> System.out.println("  dica: casaco");
            default -> System.out.println("  dica: guarda-chuva");
        }

        System.out.println("  Shenandoah (experimental): -XX:+UseShenandoahGC");
        System.out.println("  compile com --enable-preview --release 12");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 12.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/13-java-12
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=12
make build V=12
```

Detalhe da compilacao deste exemplo: `javac --enable-preview --release 12 + java --enable-preview`.

## Notas e armadilhas

- `--enable-preview` no 12 **exige** `--release 12` no `javac` e o mesmo `--enable-preview` no `java`. Preview e amarrado a versao exata.
- Nunca use preview em producao: o codigo pode parar de compilar no release seguinte - foi o caso do `break valor` -> `yield`.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../14-java-13)
