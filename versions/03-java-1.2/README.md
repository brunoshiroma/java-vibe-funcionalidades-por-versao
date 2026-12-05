# Java 1.2 - 08/12/1998

> **Diretorio:** `versions/03-java-1.2`  
> **Status:** Historica (EOL)  
> **JDK do container:** JDK 6 (compat. -source 1.4)  
> **Imagem base:** `azul/zulu-openjdk:6`  
> **SDKMAN (`.sdkmanrc`):** `java=6.0.119.0-zulu`

O **Java 2** (J2SE 1.2) reescreveu a plataforma: entra o **Collections Framework**, o **Swing**, o compilador JIT **HotSpot** (1.2.2/1.3) e o modulo de seguranca refinado. Foram de 2 mil para mais de 1.500 classes publicas.

## O que entrou nesta versao

- **Collections Framework** - `List`/`Set`/`Map` com `ArrayList`, `HashMap`, `HashSet`, `TreeMap` e os algoritmos em `Collections`/`Arrays`. Substitui `Vector`/`Hashtable`.
- **Swing (`javax.swing`)** - Componentes 100% Java, *pluggable look and feel*, `JTable`, `JTree`, `JScrollPane`. Substitui parcialmente o AWT nativo.
- **`strictfp` (ja em 1.2) e Java 2D** - Pipeline de desenho com antialiasing, `Graphics2D`, fontes e imagens - a base do Swing.
- **Referencias fracas/soft/phantom** - `java.lang.ref`: o programador negocia com o coletor de lixo (base do cache de `WeakHashMap`).
- **`SecurityManager` + politicas por dominio** - Fim do modelo tudo-ou-nada: `ProtectionDomain` e `Policy` definem permissoes por classe.
- **JIT HotSpot** - Compilacao adaptativa e *inlining*: em 1.2.2/1.3 o desempenho deixa de ser o ponto fraco do Java.
- **`java.sql` + tipos de dados** - `DriverManager`, metadados e tipos SQL mais completos para JDBC.
- **`javax.accessibility` e internacionalizacao** - Suporte a leitores de tela e a `ResourceBundle`/`Locale`.

## O exemplo

O exemplo e o Collections Framework em acao - classes genericas (`List`, `Map`) que **nao** usam generics: elas sao genericas por contrato, com `Object`, e o cast fica por sua conta. Era assim que se programava de 1998 a 2004.

`Colecoes.java`

````java
import java.util.*;

public class Colecoes {

    public static void main(String[] args) {
        // Java 1.2: tudo carrega Object. O cast para String e obrigatorio.
        List entradas = new ArrayList();
        entradas.add("Swing");
        entradas.add("Collections");
        entradas.add("HotSpot JIT");
        entradas.add("Java 1.2");

        Collections.sort(entradas);          // algoritmo novo do framework
        System.out.println("List " + entradas.size() + " itens, ordenada:");
        for (Iterator it = entradas.iterator(); it.hasNext(); ) {
            System.out.println("  - " + it.next());   // sem colchetes: objeto cru
        }

        // Map + HashMap: antes so existia Hashtable (sincronizado e lento).
        Map porAno = new HashMap();
        porAno.put("Java 1.0", new Integer(1996));
        porAno.put("Java 1.2", new Integer(1998));

        Iterator chaves = porAno.keySet().iterator();
        while (chaves.hasNext()) {
            Object k = chaves.next();
            System.out.println("  " + k + " -> " + porAno.get(k));
        }

        // Arrays.Comparator: ordenacao de linha unica, novidade de 1.2.
        List letras = Arrays.asList(new String[] { "c", "a", "b" });
        Collections.sort(letras, new MeuInvertido());
        System.out.println("invertido: " + letras);
    }

    /** Compara invertido: o unico jeito de dizer "como" ordenar em 1.2. */
    static class MeuInvertido implements Comparator {
        public int compare(Object a, Object b) {
            return ((String) b).compareTo((String) a);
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
cd versions/03-java-1.2
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=1.2
make build V=1.2
```

Detalhe da compilacao deste exemplo: `javac -source 1.4 -target 1.4 + java `.

## Notas e armadilhas

- Sem generics (Java 5) e sem autoboxing: `new Integer(1998)` e literal, nao estilo.
- `Arrays.asList` existe desde 1.2 e devolve tamanho fixo - a colecao *suportada* pelo array original.
- **Limitacao de container:** o JDK 1.0-1.4 nao existe em nenhum registry. O container usa o JDK 6 e compila com `-source 1.4 -target 1.4`; a sintaxe da epoca e aceita, a biblioteca padrao em tempo de execucao e a do JDK 6.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../04-java-1.3)
