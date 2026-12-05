# java-versoes - o Java de 1.0 a 28, uma versao por diretorio

**29 diretorios. 29 JDKs. Zero Maven, zero Gradle.**

Cada versao do Java tem o seu proprio diretorio com:

- `README.md` - o que entrou naquela versao, em portugues, com as armadilhas;
- `src/` - um exemplo executavel que usa os recursos **daquela** versao;
- `Makefile` - `make run`, `make build`, `make docker-run`, `make devcontainer`;
- `Dockerfile` - a imagem base com **o JDK exato da versao** (nada mais);
- `.devcontainer/devcontainer.json` - abrir no VS Code e sair codando;
- `.sdkmanrc` - o identificador do JDK no **SDKMAN!**, para `sdk env`;
- `version.mk` - metadados para o `make list` da raiz.

O objetivo e poder **comparar lado a lado**: abra `versions/09-java-8/src/Novidades8.java`
e `versions/22-java-21/src/Novidades21.java` e veja a distancia que o Java percorreu.

---

## Comecando

Pre-requisitos: `make` e **uma** das tres formas de conseguir o JDK da versao -
Docker, devcontainer ou SDKMAN!.

```bash
git clone <este-repo> java-versoes
cd java-versoes

make list              # as 29 versoes, com a imagem base de cada uma
make run    V=21       # compila e executa o exemplo do Java 21
make run    V=1.0      # ... e o do Java 1.0
make build  V=25
make clean  V=25

make docker V=17       # docker build da imagem do Java 17
make shell  V=17       # shell dentro do container (Dockerfile + make + JDK 17)
make devcontainer V=17 # abre o devcontainer no VS Code / devcontainer CLI

make build-all         # constroi a imagem de TODAS as 29 versoes (recomendado)
sh scripts/run-all.sh  # executa todas e grava run-all.txt
```

### Os tres jeitos de ter o JDK certo

Cada diretorio tem um `.sdkmanrc`, um `Dockerfile` **e** um `devcontainer.json`.
Escolha o que combina com voce - o `make run` e o mesmo nos tres:

```bash
# 1) SDKMAN! - o .sdkmanrc fixa a versao por diretorio
cd versions/22-java-21
sdk env install        # baixa o JDK 21 (Temurin) e instala
sdk env                # aplica nesta sessao
make run

# 2) Docker - nao instala nada no host
make docker-run

# 3) Devcontainer - VS Code > Dev Containers: Reopen in Container
make devcontainer
```

Com o **SDKMAN**, uma vantagem: `sdk config sdkman_auto_env true` faz o JDK trocar
sozinho quando voce entra em cada diretorio - o que torna a comparacao entre as
versoes literalmente um `cd`. Os identificadores usados foram todos verificados no
broker do SDKMAN (veja `docs/verificacao.md`).

Se voce ja tem o JDK no `PATH`, `make run` roda direto no host, sem container.

## A matriz de versoes

| Diretorio | Versao | Imagem base | Destaques |
|---|---|---|---|
| [`01-java-1.0`](versions/01-java-1.0/) | Java 1.0 | `azul/zulu-openjdk:6` | Maquina virtual + bytecode; Coleta de lixo automatica; Compilador JIT (visao de mundo) |
| [`02-java-1.1`](versions/02-java-1.1/) | Java 1.1 | `azul/zulu-openjdk:6` | Classes internas e anonimas; Reflexao (`java.lang.reflect`); JDBC (Java Database Connectivity) |
| [`03-java-1.2`](versions/03-java-1.2/) | Java 1.2 | `azul/zulu-openjdk:6` | Collections Framework; Swing (`javax.swing`); `strictfp` (ja em 1.2) e Java 2D |
| [`04-java-1.3`](versions/04-java-1.3/) | Java 1.3 | `azul/zulu-openjdk:6` | HotSpot como JVM padrao; JNDI; JPDA / `-Xdebug` |
| [`05-java-1.4`](versions/05-java-1.4/) | Java 1.4 | `azul/zulu-openjdk:6` | `assert` (JSR 41); Expressoes regulares; NIO (`java.nio`) |
| [`06-java-5`](versions/06-java-5/) | Java 5 | `azul/zulu-openjdk:6` | Generics (JSR 14); Enums (JSR 201); Anotacoes (JSR 175) |
| [`07-java-6`](versions/07-java-6/) | Java 6 | `azul/zulu-openjdk:6` | Scripting para a JVM (JSR 223); JDBC 4.0; `@Override` em implementacao de interface |
| [`08-java-7`](versions/08-java-7/) | Java 7 | `azul/zulu-openjdk:7` | `invokedynamic` (JSR 292); Operador diamond `<>`; `try`-with-resources (ARM) |
| [`09-java-8`](versions/09-java-8/) | Java 8 (LTS) | `eclipse-temurin:8-jdk` | Expressoes lambda (JSR 335); Streams API; `Optional<T>` |
| [`10-java-9`](versions/10-java-9/) | Java 9 | `azul/zulu-openjdk:9` | Sistema de modulos (JPMS, JSR 376); JDK modular e `jlink`; JShell (JEP 222) |
| [`11-java-10`](versions/11-java-10/) | Java 10 | `azul/zulu-openjdk:10` | Inferencia de tipo local: `var` (JEP 286); Versionamento baseado em tempo (JEP 322); Consciencia de container |
| [`12-java-11`](versions/12-java-11/) | Java 11 (LTS) | `eclipse-temurin:11-jdk` | HTTP Client (JEP 321); Novos metodos em `String`; `var` em parametro de lambda (JEP 323) |
| [`13-java-12`](versions/13-java-12/) | Java 12 | `azul/zulu-openjdk:12` | `switch` expression (preview, JEP 325); Shenandoah GC (JEP 189, experimental); CDS por padrao (JEP 341) |
| [`14-java-13`](versions/14-java-13/) | Java 13 | `azul/zulu-openjdk:13` | Text blocks (preview, JEP 355); `yield` (preview, JEP 354); ZGC: devolve memoria nao usada (JEP 351) |
| [`15-java-14`](versions/15-java-14/) | Java 14 | `azul/zulu-openjdk:14` | `switch` expression definitivo (JEP 361); NPE util (JEP 358); Records (preview, JEP 359) |
| [`16-java-15`](versions/16-java-15/) | Java 15 | `azul/zulu-openjdk:15` | Text blocks definitivos (JEP 378); Sealed classes (preview, JEP 360); Hidden classes (JEP 371) |
| [`17-java-16`](versions/17-java-16/) | Java 16 | `eclipse-temurin:16-jdk` | Records definitivos (JEP 395); Pattern matching para `instanceof` definitivo (JEP 394); Sealed classes (2a preview, JEP 397) |
| [`18-java-17`](versions/18-java-17/) | Java 17 (LTS) | `eclipse-temurin:17-jdk` | Sealed classes definitivas (JEP 409); Pattern matching para `switch` (preview, JEP 406); Genericos: `sealed` + `record` + pattern = exaustividade |
| [`19-java-18`](versions/19-java-18/) | Java 18 | `eclipse-temurin:18-jdk` | UTF-8 por padrao (JEP 400); Servidor web simples (JEP 408); `@snippet` em Javadoc (JEP 413) |
| [`20-java-19`](versions/20-java-19/) | Java 19 | `eclipse-temurin:19-jdk` | Virtual threads (preview, JEP 425); Record patterns (preview, JEP 405); Pattern matching no `switch` (3a preview, JEP 427) |
| [`21-java-20`](versions/21-java-20/) | Java 20 | `eclipse-temurin:20-jdk` | Record patterns (2a preview, JEP 432); Pattern matching no `switch` (4a preview, JEP 433); Scoped values (incubadora, JEP 429) |
| [`22-java-21`](versions/22-java-21/) | Java 21 (LTS) | `eclipse-temurin:21-jdk` | Virtual threads definitivas (JEP 444); Record patterns definitivos (JEP 440); Pattern matching no `switch` definitivo (JEP 441) |
| [`23-java-22`](versions/23-java-22/) | Java 22 | `eclipse-temurin:22-jdk` | Variaveis e patterns sem nome (JEP 456); Foreign Function & Memory API (JEP 454); Region pinning for G1 (JEP 423) |
| [`24-java-23`](versions/24-java-23/) | Java 23 | `eclipse-temurin:23-jdk` | Comentarios Javadoc em Markdown (JEP 467); ZGC generacional por padrao (JEP 474); Module import declarations (preview, JEP 476) |
| [`25-java-24`](versions/25-java-24/) | Java 24 | `eclipse-temurin:24-jdk` | Stream Gatherers definitivos (JEP 485); Class-File API definitiva (JEP 484); AOT Class Loading & Linking (JEP 483) |
| [`26-java-25`](versions/26-java-25/) | Java 25 (LTS) | `eclipse-temurin:25-jdk` | Arquivos-fonte compactos e `main` de instancia (JEP 512); Declaracoes de import de modulo (JEP 511); Corpos de construtor flexiveis (JEP 513) |
| [`27-java-26`](versions/27-java-26/) | Java 26 | `eclipse-temurin:26-jdk` | HTTP/3 no HTTP Client (JEP 517); Preparo para `final` ser `final` (JEP 500); Cache AOT com qualquer GC (JEP 516) |
| [`28-java-27`](versions/28-java-27/) | Java 27 | `eclipse-temurin:27-jdk` | G1 e o coletor padrao em TODAS as maquinas (JEP 523); Cabecalho de objeto compacto por padrao (JEP 534); Troca de chaves hibrida pos-quantica no TLS 1.3 (JEP 527) |
| [`29-java-28`](versions/29-java-28/) | Java 28 (EA) | `openjdk:28-ea` | Value objects (preview, JEP 401) - Project Valhalla; Strict field initialization no JVM (preview, JEP 539); Structured concurrency DEFINITIVA (JEP 543) |

A matriz completa, com datas, status (LTS/EOL) e limitacoes, esta em
[`docs/matriz-de-versoes.md`](docs/matriz-de-versoes.md).

## Por que nao tem Maven nem Gradle

Porque eles **escondem** exatamente o que este repositorio quer mostrar. O que
importa aqui e a ferramenta da propria versao:

```bash
javac -d out $(find src -name '*.java')   # compila
java  -cp out Novidades21                 # executa
```

Os 29 exemplos usam apenas `javac` + `java` (mais `-source`/`--release` e
`--enable-preview` quando a versao exige). O `scripts/run.sh` de cada diretorio
descobre o `JAVA_HOME` sozinho, entao ele funciona identicamente no host, no
container e no devcontainer - inclusive nas imagens antigas, que nao expoem
`JAVA_HOME` nenhum.

## Como cada diretorio e organizado

```
versions/22-java-21/
├── .devcontainer/
│   └── devcontainer.json        # VS Code: Reopen in Container
├── src/
│   └── Novidades21.java         # o exemplo, nas sintaxes da versao
├── Dockerfile                   # FROM eclipse-temurin:21-jdk
├── Makefile                     # make run | build | clean | docker-* | devcontainer
├── scripts/
│   └── run.sh                   # javac + java, com a descoberta de JDK
├── .sdkmanrc                    # java=21.0.13.1+2-tem  (sdk env)
├── version.mk                   # metadados (lido pelo Makefile da raiz)
└── README.md                    # a explicacao em portugues
```

## Verificado (29 de 29)

Os 29 exemplos foram **compilados e executados** no JDK de cada versao - nao sao
trechos de documentacao copiados. A tabela completa, os comandos usados e os cinco
controles negativos (que provam que o compilador *recusa* o que e de outra versao)
estao em [`docs/verificacao.md`](docs/verificacao.md).

O que **nao** foi executado: `docker build` (o ambiente onde o repositorio foi
gerado nao tem Docker). As 29 imagens base foram confirmadas uma a uma no
registry, mas rode `sh scripts/build-all.sh` para validar o build na sua maquina.

## Limitacoes conhecidas (e honestas)

- **Java 1.0 a 1.4 nao tem container possivel.** A Oracle nunca redistribuiu esses
  JDKs depois do EOL e nenhum registry os tem. O container dessas versoes usa o
  **JDK 6** e compila o exemplo com `-source 1.4 -target 1.4`: a sintaxe da epoca e
  validada pelo compilador, mas a biblioteca padrao em tempo de execucao e a do
  JDK 6. Esta tudo documentado no `README.md` de cada diretorio.
- **Java 5 tambem nao existe em registry.** Idem: compila com `-source 1.5`.
- **Versoes nao-LTS antigas (9, 10, 12-16, 18-20, 22-24, 26, 27) sao EOL.**
  As imagens continuam publicadas (Temurin e Azul Zulu), mas nao recebem patch de
  seguranca. Para producao: **8, 11, 17, 21 ou 25**.
- **Java 28 e Early Access.** A tag `openjdk:28-ea` se move a cada build e a feature
  set so congela no Rampdown 1 (03/12/2026), com GA previsto para 09/03/2027. O
  exemplo usa o modificador `value` (JEP 401, preview) e o Dockerfile **avisa** em
  vez de falhar se aquele build EA ainda nao tiver a sintaxe disponivel.
- **Recursos em preview exigem a mesma versao no `javac` e no `java`** e nao devem
  ir para producao. Cada README diz explicitamente o que e definitivo e o que e preview.

## Adicionando uma versao nova (ex.: Java 29, setembro/2027)

```bash
cp -r versions/29-java-28 versions/30-java-29
# 1) troque a imagem base no Dockerfile (ex.: eclipse-temurin:29-jdk)
# 2) ajuste jopts/opts em scripts/run.sh, se houver preview
# 3) escreva src/ e README.md
# 4) `make run V=29` na raiz
```

A convencao e `versions/<NN>-java-<VERSAO>`, com `NN` de dois digitos para o
`make list` ficar em ordem cronologica.

## Licenca

GNU Affero General Public License v3.0 (AGPL-3.0) - veja [LICENSE](LICENSE). "Java" e uma marca da Oracle; este repositorio nao
tem vinculo com a Oracle, com a Azul ou com o projeto Adoptium.
