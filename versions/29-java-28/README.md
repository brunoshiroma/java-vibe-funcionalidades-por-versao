# Java 28 (EA) - 09/03/2027 (previsto)

> **Diretorio:** `versions/29-java-28`  
> **Status:** Early Access (em desenvolvimento)  
> **JDK do container:** JDK 28 (EA)  
> **Imagem base:** `openjdk:28-ea`  
> **SDKMAN (`.sdkmanrc`):** `java=28.0.0.0+ea.26-open`

O Java 28 (GA previsto para **09/03/2027**) e o mais ambicioso em anos: **Value Objects na primeira preview** - o resultado de 14 anos de Project Valhalla (JEP 401) -, **Structured Concurrency definitiva** (JEP 543), **PEM definitivo** (JEP 542) e **compilacao AOT de codigo nativo** (JEP 544). A feature set congela em dezembro/2026 (Rampdown 1).

## O que entrou nesta versao

- **Value objects (preview, JEP 401) - Project Valhalla** - `value record Ponto(int x, int y)`: um objeto **sem identidade**. O JVM pode achata-lo (sem ponteiro, sem alocacao) e o `==` deixa de significar algo util - so os valores importam.
- **Strict field initialization no JVM (preview, JEP 539)** - Campo marcado nao tem valor default: o JVM garante que ele e escrito antes de ser lido. Para campos estaticos, violacao lanca excecao; para instancia, a verificacao de bytecode falha.
- **Structured concurrency DEFINITIVA (JEP 543)** - Depois de 2 incubacoes e 7 previews (19 -> 27), `StructuredTaskScope` vira definitivo, sem mudanca: tarefas relacionadas como uma unica unidade de trabalho.
- **PEM DEFINITIVO (JEP 542)** - Codificar e decodificar chaves, certificados e CRLs em PEM vira API permanente do JDK.
- **Compilacao AOT de codigo nativo (JEP 544)** - O cache AOT (Project Leyden) passa a guardar **codigo nativo compilado** alem de classes: o *warmup* comeca quase no pico, com fallback automatico para JIT quando a carga muda.
- **ZGC mais rapido para subir e ajustavel (JEP 545/546)** - Aquisição de memoria fisica mais rapida no inicio e **heap que se adapta** ao que a aplicacao e aos vizinhos precisam.
- **Simple JSON API (incubadora, JEP 540)** - API de JSON no proprio JDK (`java.util.json`?): ler e escrever JSON sem Jackson/Gson - so a primeira incubacao.
- **Shenandoah geracional por padrao (JEP 535) e macOS/x64 depreciado (JEP 541)** - O modo geracional do Shenandoah vira padrao; o port Apple Intel entra em depreciacao para remocao.
- **Lazy constants (4a preview, JEP 547) e Vector API (13a incubadora)** - Agora que Valhalla chegou em preview, a Vector API pode finalmente sair de incubacao na proxima rodada.

## O exemplo

O exemplo usa a estrela da release: um **value record** (JEP 401). Como e um recurso **preview** e o container aponta para uma tag EA movel, este e o unico diretorio em que o build da imagem nao quebra de proposito caso a sintaxe mude entre builds.

`Valores.java`

````java
/**
 * Java 28 (Early Access) - Value Objects na primeira preview (JEP 401, Project Valhalla).
 *
 * Um 'value class' nao tem identidade: dois objetos com os mesmos valores sao
 * indistinguiveis e o JVM pode (e deve) deixa-los "planos" na memoria, sem
 * ponteiro e sem alocacao no heap.
 *
 * Preview: precisa de --enable-preview no javac E no java, com --release 28.
 */
public class Valores {

    /** A palavra 'value' antes de 'record' e a novidade do Java 28. */
    value record Ponto(int x, int y) {
        Ponto somar(Ponto outro) {
            return new Ponto(x + outro.x, y + outro.y);
        }
    }

    public static void main(String[] args) {
        System.out.println("Java 28 (EA) - Value Objects, a primeira preview do Valhalla");

        Ponto a = new Ponto(3, 4);
        Ponto b = new Ponto(3, 4);

        System.out.println("  value record     : " + a);
        System.out.println("  a.equals(b)      : " + a.equals(b));
        System.out.println("  a.x() = " + a.x() + ", a.y() = " + a.y());
        System.out.println("  a.somar(b)       : " + a.somar(b));

        // Em value objects, '==' NAO e uma pergunta adequada: nao ha identidade
        // para comparar. O que vale e o conteudo - e o JVM fica livre para
        // representar os dois como o MESMO pedaco de memoria (ou nao).
        System.out.println("  comparacao por identidade nao se aplica (use equals)");

        // O ganho pratico: arrays de value objects podem ser achatados.
        Ponto[] grade = new Ponto[1_000_000];
        for (int i = 0; i < grade.length; i++) {
            grade[i] = new Ponto(i % 100, i / 100);
        }
        System.out.println("  " + grade.length + " pontos: com achamento, sem 1M de ponteiros");

        System.out.println();
        System.out.println("  Outros destaques do 28 (nao-preview):");
        System.out.println("   * Structured concurrency DEFINITIVA (JEP 543)");
        System.out.println("   * PEM DEFINITIVO (JEP 542) e compilacao AOT (JEP 544)");
        System.out.println("   * ZGC que dimensiona o heap sozinho (JEP 545/546)");
        System.out.println("   * API de JSON incubando no proprio JDK (JEP 540)");
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 28.0.0.0+ea.26-open, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/29-java-28
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=28
make build V=28
```

Detalhe da compilacao deste exemplo: `javac --enable-preview --release 28 + java --enable-preview`.

## Notas e armadilhas

- A tag `openjdk:28-ea` **se move**: cada build EA pode trazer mudancas. O `RUN` do Dockerfile avisa (em vez de falhar) se a sintaxe ainda nao estiver disponivel no build baixado.
- **Nao use preview em producao.** Preview existe para receber feedback: o JEP 401 pode mudar de forma, de nome (`value` -> outro modificador) ou de semantica antes do Java 29.
- A data de GA prevista e 09/03/2027, apos o Rampdown 1 de 03/12/2026.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../../)
