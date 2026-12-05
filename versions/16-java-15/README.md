# Java 15 - 15/09/2020

> **Diretorio:** `versions/16-java-15`  
> **Status:** EOL  
> **JDK do container:** JDK 15  
> **Imagem base:** `azul/zulu-openjdk:15`  
> **SDKMAN (`.sdkmanrc`):** `java=15.0.2-zulu`

Os **text blocks ficam definitivos** e o **Nashorn e removido**. Entram **sealed classes** (preview), **hidden classes**, **EdDSA** e o **ZGC/Shenandoah** prontos para producao.

## O que entrou nesta versao

- **Text blocks definitivos (JEP 378)** - Adeus `\n` concatenado: `"""` com multilinha, `\s` para espaco significativo e `\` para nao iniciar quebra de linha.
- **Sealed classes (preview, JEP 360)** - `sealed ... permits` limita quem pode estender a hierarquia - a peca que faltava para o pattern matching exaustivo.
- **Hidden classes (JEP 371)** - Classes que nao podem ser descobertas por `Class.forName`: o mecanismo certo para frameworks que geram bytecode.
- **EdDSA e assinaturas modernas (JEP 339)** - `Ed25519`/`Ed448` no `SunEC`, mais rapido e mais seguro que ECDSA.
- **ZGC e Shenandoah em producao (JEP 377/379)** - Saem de experimental: as flags `-XX:+UseZGC` e `-XX:+UseShenandoahGC` passam a ser estaveis.
- **Nashorn removido (JEP 372)** - A engine JavaScript do JDK acaba. `jjs` deixa de existir - o 15 e a ultima linha com script engine embutida.
- **Nova API de datagrama (JEP 373)** - `DatagramSocket` reimplementado, com suporte a multicast e a `NioDatagramChannel`.
- **Biased locking desativado e depreciado (JEP 374) + Foreign-Memory (JEP 383)** - Otimizacao de lock que nao compensava mais; e a primeira incubacao da API de memoria estrangeira (Panama).

## O exemplo

O exemplo usa os **text blocks definitivos** (com o detalhe do `\` de continuacao e do `.formatted()`) e confere o que saiu/entrou nesta versao.

`Novidades15.java`

````java
import java.security.Security;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Novidades15 {

    public static void main(String[] args) {
        System.out.println("Java 15 (2020) - text blocks definitivos");

        // 1) Text block definitivo (JEP 378) - sem mais --enable-preview.
        String consulta = """
                SELECT *
                  FROM pedidos
                 WHERE status = 'ABERTO'
                """;
        System.out.print("  " + consulta.replace("\n", "\n  ").trim() + "\n");

        // 2) O escape '\' no fim da linha suprime a quebra (novidade do 15).
        String paragrafo = """
                Este texto continua \
                na mesma linha e realmente \
                e um unico paragrafo.
                """;
        System.out.println("  linha unica: " + paragrafo.replace("\n", ""));

        // 3) formatted() tambem e do 15: nenhum %s perdido no caminho.
        String template = """
                %-10s | %6s | %s""".formatted("NOME", "QTD", "OK");
        System.out.println(template);

        // 4) Unicode e escape \s (espaco significativo que sobrevive ao trim).
        System.out.println("  escape \\s: [" + """
                fim   \s""".strip() + "]");

        // 5) EdDSA entrou no 15 (JEP 339) e o Nashorn saiu (JEP 372).
        boolean temEdDSA;
        try {
            temEdDSA = java.security.Signature.getInstance("Ed25519") != null;
        } catch (Exception e) {
            temEdDSA = false;
        }
        System.out.println("  EdDSA no provedor : " + temEdDSA);
        System.out.println("  Nashorn (jjs)     : removido no 15 (JEP 372)");
        System.out.println("  ZGC/Shenandoah    : de experimental para producao (JEP 377/379)");
        System.out.println("  provedores        : " + java.util.Arrays.stream(
                new String[] { "SunEC", "SunJCE" })
                .filter(p -> Security.getProvider(p) != null)
                .collect(Collectors.toList()));

        // 6) Sem Nashorn, sobrou o Stream API para "processar texto".
        System.out.println("  Stream ainda aqui : " + Stream.of(15, 14, 13).collect(Collectors.toList()));
    }
}
````

## Como rodar

Quatro caminhos, do mais simples ao mais reproduzivel (todos **sem Maven e sem Gradle**):

```bash
# 1) com o SDKMAN! - o .sdkmanrc deste diretorio fixa o JDK da versao
sdk env install     # instala 15.0.2-zulu, se ainda nao tiver
sdk env             # aplica na sessao atual
make run            # (opcional: sdk config sdkman_auto_env true troca sozinho ao entrar)

# 2) direto, se voce ja tem o JDK desta versao no PATH
cd versions/16-java-15
make run

# 3) no container (so precisa de Docker) - o mais garantido
make docker-build
make docker-run      # ou: make docker-shell

# 4) dentro do VS Code: Command Palette > Dev Containers: Reopen in Container
make devcontainer
```

Do diretorio raiz do monorepo:

```bash
make run V=15
make build V=15
```

Detalhe da compilacao deste exemplo: `javac padrao da versao, sem flags especiais`.

## Notas e armadilhas

- O escape `\s` (espaco que resiste ao `strip()`) e `\` no fim da linha sao exclusivos dos text blocks - nao existem em `String` normal.
- Sealed classes e hidden classes ainda sao preview aqui; veja `17-java-17` para o definitivo.

---

[<- indice do monorepo](../../README.md) | [proxima versao](../17-java-16)
