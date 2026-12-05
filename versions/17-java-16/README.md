# Java 16 - 16/03/2021

> **Diretorio:** `versions/17-java-16`  
> **Status:** EOL  
> **JDK do container:** JDK 16  
> **Imagem base:** `eclipse-temurin:16-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=16.0.2-zulu`

**Records definitivos** e **pattern matching em `instanceof` definitivo** - os dois recursos que mais reduziram codigo Java em decada. Alem disso, **sealed** em preview, `Stream.toList()`, sockets de dominio Unix e o **encapsulamento forte do JDK** por padrao.

## O que entrou nesta versao

- **Records definitivos (JEP 395)** - Classes de dados imutaveis com construtor canonico, `equals`/`hashCode`/`toString` e acesso `p.x()` - `record` e, por padrao, classe final.
- **Pattern matching para `instanceof` definitivo (JEP 394)** - `if (o instanceof Ponto p)` e o escopo de `p` e verificado pelo compilador (fluxo).
- **Sealed classes (2a preview, JEP 397)** - Ajustes na combinacao de `sealed` + `record` + exaustividade.
- **`Stream.toList()` (JEP 396-ish)** - `.stream().toList()` conciso e imutavel, sem `collect(Collectors.toList())`.
- **Encapsulamento forte do JDK (JEP 396)** - `--illegal-access=deny` vira padrao: refleccao em `sun.*` e `java.*` internos passa a avisar/errar.
- **Sockets de dominio Unix (JEP 380)** - `UnixDomainSocketAddress` com `SocketChannel`/`ServerSocketChannel` - comunicacao local sem TCP.
- **`jpackage` (JEP 392) e Elastic Metaspace (JEP 387)** - Gerar instaladores `.msi`/`.dmg`/`.deb`/`.rpm` do proprio JDK; e devolver memoria do Metaspace ao SO.
- **Portes: Alpine (JEP 386), Windows/AArch64 (JEP 388)** - Containers Alpine `musl` e Windows em ARM entram na linha.
- **Vector API (incubadora, JEP 338)** - Primeira incubacao da API vetorial (`jdk.incubator.vector`), que so sai de incubacao no 28.

## O exemplo

O exemplo e o par que mudou tudo: **record** com construtor compacto, e **`instanceof` com pattern** - mais `Stream.toList()`, que evitou milhoes de `collect(Collectors.toList())`.

`Novidades16.java`

````java
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Novidades16 {

    /** Record (JEP 395): classe de dados imutavel, final e com tudo gerado. */
    record Ponto(int x, int y) implements Comparable<Ponto> {

        /** Construtor compacto: validacao sem repetir a atribuicao dos campos. */
        Ponto {
            if (x < 0 || y < 0) {
                throw new IllegalArgumentException("coordenada negativa: " + x + "," + y);
            }
        }

        int soma() {
            return x + y;
        }

        public int compareTo(Ponto outro) {
            return Integer.compare(soma(), outro.soma());
        }
    }

    static String descrever(Object obj) {
        // Pattern matching em instanceof (JEP 394) - sem cast, sem variavel extra.
        if (obj instanceof Ponto p) {
            return "Ponto(" + p.x() + "," + p.y() + ") soma=" + p.soma();
        } else if (obj instanceof String s && !s.isBlank()) {
            return "String com " + s.length() + " caracteres";
        }
        return "desconhecido";
    }

    public static void main(String[] args) {
        System.out.println("Java 16 (2021) - records e pattern matching em instanceof");

        System.out.println("  " + descrever(new Ponto(3, 4)));
        System.out.println("  " + descrever("  java 16  "));
        System.out.println("  " + descrever(42));

        // Record da acesso por metodo de acesso: x() e y(), nao getX().
        Ponto p = new Ponto(1, 2);
        System.out.println("  toString gerado : " + p);
        System.out.println("  equals gerado   : " + p.equals(new Ponto(1, 2)));
        System.out.println("  hashCode gerado : " + (p.hashCode() == new Ponto(1, 2).hashCode()));

        // Stream.toList() (JEP 396 do 16): o fim do collect(Collectors.toList()).
        List<Ponto> pontos = List.of(new Ponto(5, 1), new Ponto(1, 1), new Ponto(2, 2));
        System.out.println("  toList()        : " + pontos.stream().sorted().toList());
        System.out.println("  collect antigo  : " + Stream.of(1, 2, 3)
                .map(n -> n * 2).collect(Collectors.toList()));

        try {
            new Ponto(-1, 0);
        } catch (IllegalArgumentException e) {
            System.out.println("  construtor compacto barrou: " + e.getMessage());
        }
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 16.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/17-java-16
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=16
make build V=16
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- Records sao **rasos**: `equals` compara campo a campo por `==` nos primitivos e `equals` nos objetos - arrays nao recebem comparacao por conteudo.
- O encapsulamento forte do JDK (JEP 396) foi a causa numero um de bibliotecas quebrarem no upgrade para o 16.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../18-java-17)
