# Java 1.4 - 13/02/2002

> **Diretorio:** `versions/05-java-1.4`  
> **Status:** Historica (EOL)  
> **JDK do container:** JDK 6 (compat. -source 1.4)  
> **Imagem base:** `azul/zulu-openjdk:6`  
> **SDKMAN (`.sdkmanrc`):** `java=6.0.119.0-zulu`

Considerada a primeira versao "de verdade" da era 1.x: **`assert`, regex, NIO, logging, JAXP (XML), ImageIO, crypto JCE** e excecoes encadeadas. Foi tambem a ultima versao **sem** o sufixo `.x` - e a primeira a exigir tempo de transicao de codigo (por causa do `assert`).

## O que entrou nesta versao

- **`assert` (JSR 41)** - Verificacao de invariantes na linguagem, habilitada so com `-ea` em tempo de execucao. Como virou palavra reservada, exigiu recompilacao.
- **Expressoes regulares** - `java.util.regex` com `Pattern`/`Matcher` - muito melhor que o `StringTokenizer` de 1.0.
- **NIO (`java.nio`)** - Canais, `ByteBuffer`, *memory-mapped files*, buffers diretos e seletores para I/O escalavel (a base do Netty).
- **Excecoes encadeadas** - `Throwable.getCause()` e os construtores `(String, Throwable)`: fim do `printStackTrace()` como tecnica de depuracao.
- **`java.util.logging` (JSR 47)** - Logging na propria plataforma - e nao mais `System.out.println`.
- **JAXP / XML** - SAX e DOM padronizados no JDK, com `javax.xml.parsers`.
- **ImageIO + Java Web Start** - Leitura/escrita de imagens em mais formatos e deploy de aplicacoes por HTTP (a morte dos applets).
- **JCE e seguranca** - Java Cryptography Extension integrada, `SSL/TLS` (`jsse`), cache de autenticacao Kerberos e chaves de 128 bits por padrao.
- **Preferencias e `java.net`** - `Preferences API`, `URI`, IPv6 e *socket* com timeouts.

## O exemplo

O exemplo concentra os dois recursos mais usados no dia a dia de quem migrou para 1.4: **regex** e **`assert`** - alem de uma excecao encadeada, para nao perder a causa raiz.

`Novidades14.java`

````java
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Novidades14 {

    public static void main(String[] args) {
        System.out.println("Java 1.4 (2002) - regex, assert e causa raiz");

        // --- Expressoes regulares: java.util.regex -------------------------
        Pattern p = Pattern.compile("(\\w+)@(\\w+)\\.(com|org|net)");
        Matcher m = p.matcher("contato: bruno@exemplo.com e ana@teste.org");

        while (m.find()) {
            System.out.println("  usuario=" + m.group(1)
                    + " dominio=" + m.group(2)
                    + " tld=" + m.group(3));
        }
        System.out.println("  replaceAll: " + m.replaceAll("<email>"));

        // --- assert: ligado apenas com 'java -ea' --------------------------
        int total = 42;
        assert total > 0 : "total deveria ser positivo";
        System.out.println("  assert passou (rode com -ea para ve-lo agir)");

        // --- Excecoes encadeadas: a causa nao se perde mais ----------------
        try {
            registrar(null);
        } catch (IllegalArgumentException e) {
            System.out.println("  causa raiz: " + e.getCause().getMessage());
            System.out.println("  mensagem  : " + e.getMessage());
        }
    }

    static void registrar(String nome) {
        try {
            nome.length();
        } catch (NullPointerException causa) {
            // Construtor (String, Throwable) e getCause(): novidade do 1.4.
            throw new IllegalArgumentException("nome invalido", causa);
        }
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 6.0.119.0-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/05-java-1.4
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=1.4
make build V=1.4
```

Detalhe da compilacao deste exemplo: `javac -source 1.4 -target 1.4 + java `.

## Notas e armadilhas

- `assert` virou palavra-chave: codigo antigo que usava `assert` como identificador quebrou. Foi o maior problema de migracao da epoca.
- O `-source 1.4` usado aqui e aceito pelo compilador do JDK 6 (o parametro foi removido no JDK 8).
- **Limitacao de container:** o JDK 1.0-1.4 nao existe em nenhum registry. O container usa o JDK 6 e compila com `-source 1.4 -target 1.4`; a sintaxe da epoca e aceita, a biblioteca padrao em tempo de execucao e a do JDK 6.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../06-java-5)
