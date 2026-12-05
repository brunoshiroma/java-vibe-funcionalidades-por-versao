# Java 24 - 18/03/2025

> **Diretorio:** `versions/25-java-24`  
> **Status:** EOL  
> **JDK do container:** JDK 24  
> **Imagem base:** `eclipse-temurin:24-jdk`  
> **SDKMAN (`.sdkmanrc`):** `java=24.0.2-zulu`

24 JEPs - a maior release em numero de mudancas desde o Java 8: **Stream Gatherers** e **Class-File API** definitivos, **AOT class loading**, **virtual threads sem pinning no `synchronized`**, **Security Manager desativado para sempre** e criptografia **pos-quantica** (ML-KEM/ML-DSA).

## O que entrou nesta versao

- **Stream Gatherers definitivos (JEP 485)** - `Stream.gather(Gatherers.windowFixed(3))`: operacoes intermediarias **customizadas** (janelas, scan, fold, mapConcurrent) - o que faltava desde o Java 8.
- **Class-File API definitiva (JEP 484)** - `java.lang.classfile`: ler, gerar e transformar `.class` sem ASM/BCEL. Substitui a dependencia externa em agentes e ferramentas.
- **AOT Class Loading & Linking (JEP 483)** - Gravar as classes carregadas/ligadas em um *archive* e reaproveitar no start: startup e warmup bem menores.
- **`synchronized` sem pinning (JEP 491)** - Virtual threads bloqueadas em `synchronized` **liberam a thread de plataforma**. Era o maior limitador de adocao das virtual threads em codigo real.
- **Security Manager desativado para sempre (JEP 486)** - `System.setSecurityManager` lanca excecao. 27 anos de `SecurityManager` chegando ao fim.
- **Criptografia pos-quantica (JEP 496/497)** - **ML-KEM** (FIPS 203) e **ML-DSA** (FIPS 204) embutidos no `SunJCE`/`SunEC`: resistencia a computacao quantica.
- **ZGC nao-generacional removido (JEP 490)** - `-XX:+UseZGC` e generacional, ponto. Modos antigos removidos.
- **Compact Object Headers (experimental, JEP 450) e Generational Shenandoah (JEP 404)** - Cabecalho de objeto de 96/128 bits para 64 bits e modo geracional do Shenandoah - ambos experimentais aqui, definitivos/ligados depois.
- **Avisos de integridade e 32 bits** - `-XX:+UnlockExperimentalVMOptions`... nao: JEP 472 (avisar sobre JNI), JEP 498 (avisar sobre `Unsafe`), JEP 479/501 (fim do Windows 32 bits e depreciacao do x86 32 bits).
- **Scoped values (JEP 487), flexible constructor bodies (JEP 492), module import (JEP 494), simple source files (JEP 495)** - Previews que ficam definitivos no 25.

## O exemplo

O exemplo usa os dois definitivos mais legais de rodar: **Stream Gatherers** (janela deslizante fixa e `scan`) e a **Class-File API** lendo o proprio `.class` compilado.

`Novidades24.java`

````java
import java.io.File;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

public class Novidades24 {

    public static void main(String[] args) throws Exception {
        System.out.println("Java 24 (2025) - Stream Gatherers e Class-File API definitivos");

        // 1) Gatherers (JEP 485): operacoes intermediarias que o Stream nao tinha.
        var janelas = Stream.of(1, 2, 3, 4, 5)
                .gather(Gatherers.windowFixed(2))       // agrupa de 2 em 2
                .toList();
        System.out.println("  windowFixed(2)  : " + janelas);

        var deslizante = Stream.of(1, 2, 3, 4, 5)
                .gather(Gatherers.windowSliding(3))     // janela que anda 1
                .toList();
        System.out.println("  windowSliding(3): " + deslizante);

        var acumulado = Stream.of(1, 2, 3, 4)
                .gather(Gatherers.scan(() -> 0, Integer::sum))   // soma corrente
                .toList();
        System.out.println("  scan(soma)      : " + acumulado);

        var dobra = Stream.of(2, 3, 4)
                .gather(Gatherers.fold(() -> 1, (a, b) -> a * b))
                .toList();
        System.out.println("  fold(produto)   : " + dobra);

        // 2) Class-File API (JEP 484): ler o proprio bytecode - padrao, sem ASM.
        String classpath = System.getProperty("java.class.path");
        Path raiz = Path.of(classpath.split(File.pathSeparator)[0]);
        Path meuClass = raiz.resolve("Novidades24.class");
        if (Files.exists(meuClass)) {
            ClassFile cf = ClassFile.of();
            ClassModel modelo = cf.parse(Files.readAllBytes(meuClass));
            System.out.println("  Class-File API : " + modelo.thisClass().asInternalName()
                    + " | " + modelo.methods().size() + " metodos"
                    + " | versao " + modelo.majorVersion() + "."
                    + modelo.minorVersion());
            modelo.methods().stream()
                    .limit(3)
                    .forEach(m -> System.out.println("     - " + m.methodName().stringValue()
                            + m.methodType().stringValue()));
        }

        // 3) Security Manager: desativado definitivamente (JEP 486).
        System.out.println("  SecurityManager: " + System.getSecurityManager()
                + " (-Djava.security.manager nao funciona mais)");

        // 4) Virtual threads sem pinning no synchronized (JEP 491).
        Object trava = new Object();
        Thread vt = Thread.ofVirtual().start(() -> {
            synchronized (trava) {
                System.out.println("  synchronized em virtual thread: nao fixa mais a carrier");
            }
        });
        vt.join();

        System.out.println("  Optional/Stream ainda os mesmos: " + Optional.of(24).orElseThrow());
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 24.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/25-java-24
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=24
make build V=24
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- `Gatherers.fold` e `Gatherers.scan` sao **sequenciais** - um gatherer customizado decide se aceita processamento paralelo.
- JEP 486 fecha a porta do Security Manager: quem dependia dele deve usar `SecurityManager` de container/processo (`--enable-preview`... nao: politicas de SO) ou bibliotecas de sandbox em processo separado.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../26-java-25)
