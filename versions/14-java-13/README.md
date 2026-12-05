# Java 13 - 17/09/2019

> **Diretorio:** `versions/14-java-13`  
> **Status:** EOL  
> **JDK do container:** JDK 13  
> **Imagem base:** `azul/zulu-openjdk:13`  
> **SDKMAN (`.sdkmanrc`):** `java=13.0.5-zulu`

A release dos **text blocks (preview)** e do **`yield`**, que corrige o `break valor` do Java 12. Tambem traz ZGC devolvendo memoria ao SO e a reescrita da API legada de `Socket`.

## O que entrou nesta versao

- **Text blocks (preview, JEP 355)** - Strings multilinha com `"""`: fim da concatenacao com `\n` e do escape de aspas. Vira definitivo no 15.
- **`yield` (preview, JEP 354)** - O `switch` expression passa a usar **`yield valor`** em vez de `break valor`. Renomeacao feita justamente por feedback da comunidade.
- **ZGC: devolve memoria nao usada (JEP 351)** - O ZGC passa a devolver heap ao SO (antes o RSS so crescia). Essencial em containers com limites.
- **CDS dinamico (JEP 350)** - Gera o *archive* de classes ao fim da execucao (`-XX:ArchiveClassesAtExit`), sem lista de classes na mao.
- **Nova API de `Socket` (JEP 353)** - `NioSocketImpl` reimplementa `java.net.Socket`/`ServerSocket` sobre NIO: mais leve e integrado com threads virtuais futuras.
- **`Socket` + Unicode 12.1** - Atualizacao de banco Unicode e melhorias no `javadoc`.

## O exemplo

O exemplo reune **text blocks** e **`yield`** - e mostra a diferenca exata de sintaxe em relacao ao Java 12, que esta no diretorio vizinho.

`Novidades13.java`

````java
public class Novidades13 {

    public static void main(String[] args) {
        System.out.println("Java 13 (2019) - text blocks e yield (preview)");

        // 1) Text block (JEP 355): a string termina na coluna do fechamento.
        String sql = """
                SELECT id, nome, preco
                FROM produtos
                WHERE preco > 10
                ORDER BY nome
                """;
        System.out.println("  SQL sem '\\n' nem concatenacao:");
        System.out.print(sql);

        // 2) Text block escapando aspas e mantendo a indentacao.
        String json = """
                {
                  "versao": 13,
                  "recurso": "text blocks",
                  "aspas": "diretas, sem escape"
                }""";
        System.out.println("  JSON: " + json.replace("\n", " "));

        // 3) yield: o 'break valor' do Java 12 foi renomeado (JEP 354).
        int mes = 2;
        int dias = switch (mes) {
            case 4, 6, 9, 11 -> 30;
            case 2 -> 28;
            default -> {
                int trintaEUm = 31;
                yield trintaEUm;          // <-- antes era 'break trintaEUm'
            }
        };
        System.out.println("  yield no switch (novo no 13): " + dias + " dias em " + mes + "/2024");
        System.out.println("  compare com 13-java-12: a unica diferenca e 'break' -> 'yield'");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 13.0.5-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/14-java-13
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=13
make build V=13
```

Detalhe da compilacao deste exemplo: `javac --enable-preview --release 13 + java --enable-preview`.

## Notas e armadilhas

- Text blocks e `yield` ainda sao **preview** no 13: o codigo so compila com `--enable-preview --release 13`.
- O texto do bloco perde a indentacao comum - o *incidental whitespace* e removido automaticamente, o que e diferente de qualquer template de string de outra linguagem.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../15-java-14)
