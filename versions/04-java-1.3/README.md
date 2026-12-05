# Java 1.3 - 08/05/2000

> **Diretorio:** `versions/04-java-1.3`  
> **Status:** Historica (EOL)  
> **JDK do container:** JDK 6 (compat. -source 1.4)  
> **Imagem base:** `azul/zulu-openjdk:6`  
> **SDKMAN (`.sdkmanrc`):** `java=6.0.119.0-zulu`

A versao do **HotSpot por padrao**, do **JNDI**, do **JPDA** (debug remoto padronizado) e do **RMI sobre IIOP**. Nao mudou a linguagem quase nada - mudou a plataforma: e o Java que apareceu no servidor.

## O que entrou nesta versao

- **HotSpot como JVM padrao** - Compilacao adaptativa (interpretador + JIT) e coletor geracional: o salto de desempenho que fez o Java ser levado a serio no backend.
- **JNDI** - `javax.naming`: uma API unica para LDAP, DNS, COS e diretorios corporativos.
- **JPDA / `-Xdebug`** - Java Platform Debugger Architecture: depuracao remota padronizada e portavel entre IDEs.
- **RMI sobre IIOP** - Interoperabilidade com CORBA - a ponte entre o mundo Java e o mundo dos objetos distribuidos nao-Java.
- **`java.util.Timer` / `TimerTask`** - Tarefas agendadas na biblioteca padrao, sem `Thread.sleep` na mao.
- **Java Sound API** - `javax.sound`: MIDI, captura e reproducao de audio.
- **`java.math.BigDecimal` revisado** - Aritmetica decimal com modos de arredondamento (`RoundingMode`), essencial para dinheiro.
- **Synchronization, JVM e Proxy** - `java.lang.reflect.Proxy` entra aqui: a base de proxies dinamicos usada por AOP/Spring.

## O exemplo

O exemplo usa **`java.util.Timer`/`TimerTask`** (novidade da 1.3) e uma classe anonima - o jeito canonico de agendar tarefas no Java 1.3, quase uma decada antes do `ScheduledExecutorService`.

`Tarefas.java`

````java
import java.util.Timer;
import java.util.TimerTask;

public class Tarefas {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Java 1.3 (2000) - Timer/TimerTask e classes anonimas");

        Timer timer = new Timer();

        // TimerTask e abstrata: a classe anonima e a unica forma de implementar
        // um callback antes dos lambdas (que so vem no Java 8).
        timer.schedule(new TimerTask() {
            public void run() {
                System.out.println("  tarefa executada em: "
                        + new java.util.Date(System.currentTimeMillis()));
            }
        }, 0L, 60L);

        // Mesma ideia, mas usando a sobrecarga que agenda em data fixa.
        timer.scheduleAtFixedRate(new Relogio(), 0L, 100L);

        Thread.sleep(250L);
        timer.cancel();
        System.out.println("  timer cancelado - RMI/IIOP, JNDI e JPDA vieram no 1.3");
    }

    static class Relogio extends TimerTask {
        public void run() {
            System.out.println("  [relogio] " + System.currentTimeMillis() % 100000L);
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
cd versions/04-java-1.3
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=1.3
make build V=1.3
```

Detalhe da compilacao deste exemplo: `javac -source 1.4 -target 1.4 + java `.

## Notas e armadilhas

- O 1.3 nao mudou a linguagem: nada de `assert` (1.4), generics (5) ou `enum`. O ganho foi de plataforma e de confiabilidade.
- Foi a ultima versao da era 1.x sem `assert` e sem NIO.
- **Limitacao de container:** o JDK 1.0-1.4 nao existe em nenhum registry. O container usa o JDK 6 e compila com `-source 1.4 -target 1.4`; a sintaxe da epoca e aceita, a biblioteca padrao em tempo de execucao e a do JDK 6.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../05-java-1.4)
