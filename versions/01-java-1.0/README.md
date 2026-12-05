# Java 1.0 - 23/01/1996

> **Diretorio:** `versions/01-java-1.0`  
> **Status:** Historica (EOL)  
> **JDK do container:** JDK 6 (compat. -source 1.4)  
> **Imagem base:** `azul/zulu-openjdk:6`  
> **SDKMAN (`.sdkmanrc`):** `java=6.0.119.0-zulu`

A primeira versao publica do Java: **o "Java 1.0" que a Sun soltou em janeiro de 1996** trazia 212 classes em 8 pacotes (`java.lang`, `java.io`, `java.util`, `java.net`, `java.awt`, `java.applet`, ...). Toda a promessa ja estava ali: *write once, run anywhere*, uma maquina virtual com coletor de lixo geracional e classes bytecode portaveis.

## O que entrou nesta versao

- **Maquina virtual + bytecode** - O `.class` compilado roda em qualquer JVM. O mesmo binario servia para Windows, Solaris e Mac.
- **Coleta de lixo automatica** - `new` sem `delete`/`free`: o GC de copia geracional da Sun liberava o programador da gestao manual de memoria.
- **Compilador JIT (visao de mundo)** - A JVM interpretava e compilava trechos quentes para codigo nativo em tempo de execucao - a ideia de *hot spot* ainda viria em 1.3.
- **`java.applet.Applet`** - Applets rodando no navegador (HotJava, depois Netscape): esse era o argumento comercial da epoca. Removidos de vez no Java 26.
- **Seguranca no `ClassLoader`** - `SecurityManager` + `ClassLoader` delegando hierarquicamente: a base do modelo de areia de applets.
- **`Vector`, `Hashtable`, `Stack`, `String`** - As colecoes originais e imutaveis por convencao. Nao havia `List`/`Map` (so `Vector`/`Hashtable`) - e nada de `HashSet` ou `TreeMap`.
- **Threads na linguagem** - `synchronized`, `wait()`, `notify()`, `Thread` foram embutidos desde o primeiro dia - incomum para a epoca.

## O exemplo

Nada de `System.out` com `printf`, nada de for-each, nada de generics: o `OlaMundo` do Java 1.0 e literalmente este.

`OlaMundo.java`

````java
public class OlaMundo {

    public static void main(String[] args) {
        // Java 1.0: sem varargs (args e String[] mesmo), sem generics,
        // sem for-each, sem autoboxing. Isso era tudo.
        System.out.println("Java 1.0 (1996) - Ola, Mundo!");

        // Vector e Hashtable: as colecoes originais, sincronizadas por padrao.
        java.util.Vector vetor = new java.util.Vector();
        vetor.addElement("bytecode");
        vetor.addElement("JVM");
        vetor.addElement("garbage collector");

        System.out.println("A promessa original: " + vetor.size() + " ideias.");
        for (int i = 0; i < vetor.size(); i++) {
            System.out.println("  - " + vetor.elementAt(i));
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
cd versions/01-java-1.0
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=1.0
make build V=1.0
```

Detalhe da compilacao deste exemplo: `javac -source 1.4 -target 1.4 + java `.

## Notas e armadilhas

- O que **nao** existia em 1.0: classes internas, `java.util.Collections`, `Reader/Writer`, JDBC, RMI, reflexao. Tudo isso e Java 1.1.
- `System.out` existia, mas `System.err`/`System.in` tambem; `System.getProperty` veio em 1.0 mas a lista de propriedades padrao so foi especificada em 1.1.
- **Limitacao de container:** o JDK 1.0-1.4 nao existe em nenhum registry. O container usa o JDK 6 e compila com `-source 1.4 -target 1.4`; a sintaxe da epoca e aceita, a biblioteca padrao em tempo de execucao e a do JDK 6.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../02-java-1.1)
