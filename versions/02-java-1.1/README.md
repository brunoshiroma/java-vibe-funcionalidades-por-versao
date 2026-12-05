# Java 1.1 - 19/02/1997

> **Diretorio:** `versions/02-java-1.1`  
> **Status:** Historica (EOL)  
> **JDK do container:** JDK 6 (compat. -source 1.4)  
> **Imagem base:** `azul/zulu-openjdk:6`  
> **SDKMAN (`.sdkmanrc`):** `java=6.0.119.0-zulu`

A versao que transformou o Java de linguagem de applet em plataforma de aplicacao: **classes internas, JDBC, RMI, reflexao, JavaBeans, serializacao e internacionalizacao**. O numero de classes saltou de 212 para mais de 2.100.

## O que entrou nesta versao

- **Classes internas e anonimas** - A maior mudanca da linguagem. Habilita *closures* na marra, usadas em toda a biblioteca de eventos AWT/Swing.
- **Reflexao (`java.lang.reflect`)** - `Class.forName`, `Method.invoke`: a base de frameworks, serializacao, servlets e, mais tarde, do Spring.
- **JDBC (Java Database Connectivity)** - Uma API unica para qualquer banco: `DriverManager`, `Connection`, `Statement`, `ResultSet`.
- **RMI (Java Remote Method Invocation)** - Chamar metodo em objeto de outro processo/JVM como se fosse local - a primeira interoperabilidade distribuida da plataforma.
- **Serializacao** - `ObjectOutputStream`/`Serializable`: gravar e recuperar grafos de objetos inteiros de uma vez.
- **JavaBeans** - Convencoes `getX`/`setX` + `Introspector`. As ferramentas visuais passam a montar componentes por reflexao.
- **`Reader`/`Writer` + codificacao** - Entrada/saida passa a ler *caracteres* e nao apenas bytes (`InputStreamReader`, `BufferedReader`), resolvendo i18n.
- **`jar` e assinatura de codigo** - Empacotamento, manifesto, e assinatura digital de applets - o embriao de `jarsigner`.
- **`strictfp` e JIT interno** - A Sun adiciona seus proprios compiladores JIT; `strictfp` garante resultados identicos de ponto flutuante em qualquer maquina.

## O exemplo

O exemplo usa o recurso mais transformador da versao - **classe interna com acesso ao estado do objeto externo** - mais reflexao, que so existe a partir daqui.

`ClassesInternas.java`

````java
public class ClassesInternas {

    private String linguagem = "Java 1.1";
    private int ano = 1997;

    /** Classe interna "nao estatica": enxerga os campos do objeto externo. */
    class Detalhe {
        void imprime() {
            // Sem 'ClassesInternas.this.linguagem' nao funcionaria em Java 1.0.
            System.out.println("  " + linguagem + " (" + ano + ") - classe interna");
        }
    }

    public static void main(String[] args) throws Exception {
        // 1) Classe interna + classe anonima (o "closure" da epoca).
        ClassesInternas externo = new ClassesInternas();
        Detalhe d = externo.new Detalhe();
        d.imprime();

        Runnable r = new Runnable() {
            public void run() {
                System.out.println("  classe anonima implementando Runnable");
            }
        };
        r.run();

        // 2) Reflexao: descobrir e invocar em tempo de execucao (novidade de 1.1).
        Class c = Class.forName("javax.swing.JFrame");
        System.out.println("  reflexao achou: " + c.getName());
        System.out.println("  metodos publicos de Object visiveis pela API de 1.1");

        // 3) Serializable + i18n em Reader/Writer.
        java.text.DateFormat f = java.text.DateFormat.getDateInstance();
        System.out.println("  i18n/DateFormat: " + f.format(new java.util.Date(0L)));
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
cd versions/02-java-1.1
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=1.1
make build V=1.1
```

Detalhe da compilacao deste exemplo: `javac -source 1.4 -target 1.4 + java `.

## Notas e armadilhas

- A reflexao tambem e o que permite `Class.forName("sun.jdbc.odbc.JdbcOdbcDriver")` - o famoso driver JDBC-ODBC em ponte, removido so no Java 8.
- `java.util.Date` ainda era a API de data (o `Calendar` novo so aparece em 1.1 tambem, corrigindo metade dos problemas).
- **Limitacao de container:** o JDK 1.0-1.4 nao existe em nenhum registry. O container usa o JDK 6 e compila com `-source 1.4 -target 1.4`; a sintaxe da epoca e aceita, a biblioteca padrao em tempo de execucao e a do JDK 6.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../03-java-1.2)
