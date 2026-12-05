# Java 6 - 11/12/2006

> **Diretorio:** `versions/07-java-6`  
> **Status:** Historica (EOL)  
> **JDK do container:** JDK 6  
> **Imagem base:** `azul/zulu-openjdk:6`  
> **SDKMAN (`.sdkmanrc`):** `java=6.0.119.0-zulu`

Release "de manutencao" na linguagem e grande na plataforma: **scripting JSR 223, JDBC 4, JAX-WS/JAXB, `Compiler API`, anotacoes em `@Override` de interface** e melhorias de desempenho na JVM. Foi a versao que consolidou o Java no servidor - e a ultima com o nome `Java 6` (nao `1.6`).

## O que entrou nesta versao

- **Scripting para a JVM (JSR 223)** - `javax.script` roda JavaScript, Ruby e outras linguagens dentro da JVM (Rhino vinha em separado, nao no JDK).
- **JDBC 4.0** - Carregamento automatico de drivers (`META-INF/services`), `SQLXML`, `RowId`, excecoes mais especificas e `ResultSet` com acesso a tipos novos.
- **`@Override` em implementacao de interface** - A anotacao passa a valer tambem quando o metodo vem de interface: pega erro de assinatura no lugar certo.
- **Compilador na biblioteca** - `javax.tools.JavaCompiler` (JSR 199): compile codigo Java de dentro do proprio programa, em memoria.
- **JAX-WS, JAXB 2 e Web Services** - SOAP/WSDL e *data binding* XML<>Java integrados ao JDK (removidos no Java 11).
- **`java.io.Console` e `String.isEmpty()`** - Pequenas adicoes do dia a dia que todo mundo usou.
- **Swing X / Nimbus e melhorias graficas** - Look-and-feel moderno, `SwingWorker` aprimorado, fim do *gray rect* no AWT.
- **Desempenho e diagnostico** - Escape analysis, `-XX:+UseCompressedOops`, JIT com *lock elision*, `jhat`, `jmap`, `jconsole` no proprio JDK.

## O exemplo

O exemplo mostra as duas coisas mais usadas dessa versao no codigo de todo dia: **`String.isEmpty()`** e **`@Override` em interface** (que agora o compilador valida), mais `java.io.Console`.

`Novidades6.java`

````java
import java.io.BufferedReader;
import java.io.Console;
import java.io.StringReader;
import java.util.Arrays;

public class Novidades6 {

    /** Nova em Java 6: implementar interface E deixar o @Override valer. */
    interface Saudacao {
        String ola();
    }

    static class Impl implements Saudacao {
        @Override                      // <- aceito para interfaces so a partir do 6
        public String ola() {
            return "Java 6 (2006)";
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(new Impl().ola());

        // String.isEmpty(): cansa de escrever length() == 0.
        String vazio = "";
        System.out.println("  isEmpty()  : " + vazio.isEmpty());
        System.out.println("  valueOf    : " + String.valueOf(3.14));
        System.out.println("  copyOf     : " + Arrays.toString(Arrays.copyOf(new int[] {1, 2}, 4)));

        // Console (java.io.Console): leitura sem Scanner, so a partir do 6.
        Console console = System.console();
        System.out.println("  Console    : " + (console == null ? "sem TTY (esperado no container)"
                                                               : "conectado a um terminal"));

        // Leitura de buffer: padrao da epoca, antes do try-with-resources.
        BufferedReader in = new BufferedReader(new StringReader("linha um\nlinha dois"));
        try {
            String linha;
            while ((linha = in.readLine()) != null) {
                System.out.println("  leu: " + linha);
            }
        } finally {
            in.close();
        }

        // javax.script existe a partir do 6 (uma engine e opcional).
        System.out.println("  javax.script disponivel: " + ScriptingExiste());
    }

    static boolean ScriptingExiste() {
        try {
            Class.forName("javax.script.ScriptEngineManager");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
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
cd versions/07-java-6
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=6
make build V=6
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- O JAXB, o JAX-WS e o CORBA entraram no JDK aqui - e **saem no Java 11** (JEP 320). Sao o exemplo classico de API que era padrao e virou dependencia.
- O Java 6 e o alvo do famoso sufixo `1.6.0_45` que dominou ambientes corporativos por quase uma decada.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../08-java-7)
