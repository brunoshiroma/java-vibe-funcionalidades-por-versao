# Como este repositorio foi verificado

Nao basta o `Dockerfile` existir: o teste honesto e **compilar e executar** cada
exemplo no JDK certo. Foi isso que foi feito ao gerar este repositorio - as duas
verificacoes abaixo foram executadas, e **29 de 29 versoes passam**.

## Verificacao 1 - restricao de versao (`--release N`)

Com o `javac` do JDK 25, cada exemplo foi compilado com `--release N` (N = a
versao do diretorio). `--release` faz o compilador **recusar** qualquer sintaxe
ou API posterior aquela versao - e serve exatamente para isso.

```bash
javac --release 21 -d out src/*.java    # o exemplo do 22-java-21
java  -cp out Novidades21
```

Nao e possivel usar `--release` com `--enable-preview` de outra versao, nem com
release anterior ao 8 - por isso os casos de preview e os anteriores ao Java 8
entram na verificacao 2.

## Verificacao 2 - execucao do `scripts/run.sh` real, com o JDK da versao

O proprio `scripts/run.sh` de cada diretorio foi executado com o `PATH` apontando
para um JDK daquela versao. Isso testa, de uma vez: a descoberta de `JAVA_HOME`
do script, os flags da versao (`-source`/`-target`, `--enable-preview`,
`--module-source-path`) e a execucao de verdade (codigo de saida 0 + saida certa).

```bash
PATH=/caminho/do/jdk-da-versao/bin:$PATH sh versions/22-java-21/scripts/run.sh run
```

## O que foi usado em cada versao

| # | Diretorio | Verificacao 1 (`--release N`) | Verificacao 2 (JDK da versao) |
|---|-----------|-------------------------------|-------------------------------|
| 1 | `01-java-1.0` | - | Zulu 6.22 com `-source 1.4 -target 1.4` |
| 2 | `02-java-1.1` | - | Zulu 6.22 com `-source 1.4` |
| 3 | `03-java-1.2` | - | Zulu 6.22 com `-source 1.4` |
| 4 | `04-java-1.3` | - | Zulu 6.22 com `-source 1.4` |
| 5 | `05-java-1.4` | - | Zulu 6.22 com `-source 1.4` |
| 6 | `06-java-5` | - | Zulu 6.22 com `-source 1.5 -target 1.5` |
| 7 | `07-java-6` | - | Zulu 6.22 (JDK 6, sem flags) |
| 8 | `08-java-7` | `--release 8` | JDK 25 (sem flags, como o run.sh faz) |
| 9 | `09-java-8` | `--release 8` | JDK 25 |
| 10 | `10-java-9` | `--release 9` | JDK 25, modo `--module-source-path` |
| 11 | `11-java-10` | `--release 10` | JDK 25 |
| 12 | `12-java-11` | `--release 11` | JDK 25 |
| 13 | `13-java-12` | - (preview) | **Zulu 12.0.2** com `--enable-preview --release 12` |
| 14 | `14-java-13` | - (preview) | **Zulu 13.0.14** com `--enable-preview --release 13` |
| 15 | `15-java-14` | `--release 14` | JDK 25 |
| 16 | `16-java-15` | `--release 15` | JDK 25 |
| 17 | `17-java-16` | `--release 16` | JDK 25 |
| 18 | `18-java-17` | - (preview) | **Temurin 17.0.21** com `--enable-preview --release 17` |
| 19 | `19-java-18` | `--release 18` | JDK 25 |
| 20 | `20-java-19` | - (preview) | **Temurin 19.0.2** com `--enable-preview --release 19` |
| 21 | `21-java-20` | - (preview) | **Temurin 20.0.2** com `--enable-preview --release 20` |
| 22 | `22-java-21` | `--release 21` | JDK 25 |
| 23 | `23-java-22` | `--release 22` | JDK 25 |
| 24 | `24-java-23` | `--release 23` | JDK 25 |
| 25 | `25-java-24` | `--release 24` | JDK 25 |
| 26 | `26-java-25` | `--release 25` | **Temurin 25.0.5.1** (arquivo compacto) |
| 27 | `27-java-26` | - (JDK 26) | **Temurin 26.0.2.1** |
| 28 | `28-java-27` | - (JDK 27) | **Temurin 27.0.1.1** |
| 29 | `29-java-28` | - (JDK 28 EA) | **OpenJDK 28-ea+27** com `--enable-preview --release 28` |

Nas linhas com "JDK 25" o exemplo foi compilado e executado rodando o `run.sh`
real; a restricao de versao vem da verificacao 1 (`--release N`).

## Provas negativas (o que o compilador precisa RECUSAR)

Testar so o caminho feliz nao prova nada sobre separacao de versoes. Controles:

| Teste | Resultado esperado | Resultado |
|-------|--------------------|-----------|
| `08-java-7` compilado no JDK 6 | erro: diamond e try-with-resources sao do Java 7 | 18 erros, como esperado |
| `12-java-11` com `--release 11` | erro: `String.indent()` so existe a partir do 12 | **bug real, corrigido** |
| `23-java-22` com `--release 22` | erro: `3 * ValueLayout.JAVA_INT` (int x OfInt) | **bug real, corrigido** |
| `18-java-17` rodando no Temurin 17 | `RandomGenerator.of("Xoroshiro128Plus")` nao existe em `all()` | **bug real, corrigido** |
| `28-java-27` rodando no Temurin 27 | erro: `KeyAgreement` e `javax.crypto`, nao `java.security` | **bug real, corrigido** |

Os quatro `bug real, corrigido` foram encontrados por esta verificacao e estao
corrigidos no codigo que voce tem em maos.

## O que NAO foi verificado

- **`docker build` nao foi executado**: o ambiente de geracao nao tem Docker.
  As 29 imagens base foram confirmadas uma a uma na API do registry
  (`linux/amd64` em todas; as Temurin com suporte multi-arch), mas o build em si
  depende do seu Docker. Rode `sh scripts/build-all.sh` para validar de ponta a
  ponta na sua maquina.
- **O conteudo dos `README.md`** vem de pesquisa nas fontes oficiais (JEPs,
  release notes do OpenJDK/Oracle), nao de execucao.
- **Recursos de preview podem mudar entre builds.** O `29-java-28` foi verificado
  com o build `28-ea+27`; a tag `openjdk:28-ea` vai baixar o build mais recente no
  dia em que voce construir a imagem, que pode nao ser o mesmo. Por isso o
  `Dockerfile` dessa versao avisa em vez de falhar.
- **Rede**: os exemplos do Java 11 e do Java 26 fazem uma chamada HTTP que trata
  a ausencia de rede sem quebrar - a verificacao rodou exatamente nesse cenario.

## Os identificadores do `.sdkmanrc`

O SDKMAN nao tem um comando de "isto existe?" - entao cada identificador foi
testado contra o mesmo broker que o `sdk install` usa:

```
GET https://api.sdkman.io/2/broker/download/java/<identificador>/linuxx64
```

`302` (com redirect para o `.tar.gz` do fornecedor) = existe; `404` = nao existe.
Todos os usados responderam 302, e o destino do redirect confirmou o JDK certo:

| Versao | Identificador | Arquivo que o SDKMAN entrega |
|---|---|---|
| 6 (e 1.0-1.4, 5) | `6.0.119.0-zulu` | `zulu6.22.0.3-jdk6.0.119-linux_x64.tar.gz` |
| 7 | `7.0.352.0-zulu` | `zulu7.56.0.11-ca-jdk7.0.352-linux_x64.tar.gz` |
| 8 | `8.0.514.0+1-tem` | `OpenJDK8U-jdk_x64_linux_hotspot_8u514b01.tar.gz` |
| 9 | `9.0.7-zulu` | `zulu9.0.7.1-jdk9.0.7-linux_x64.tar.gz` |
| 10 | `10.0.2-zulu` | `zulu10.3+5-jdk10.0.2-linux_x64.tar.gz` |
| 11 | `11.0.33.1+1-tem` | `OpenJDK11U-jdk_x64_linux_hotspot_11.0.33.1_1.tar.gz` |
| 12 | `12.0.2-zulu` | `zulu12.3.11-ca-jdk12.0.2-linux_x64.tar.gz` |
| 13 | `13.0.5-zulu` | `zulu13.35.17-ca-jdk13.0.5-linux_x64.tar.gz` |
| 14 | `14.0.2-zulu` | `zulu14.29.23-ca-jdk14.0.2-linux_x64.tar.gz` |
| 15 | `15.0.2-zulu` | `zulu15.29.15-ca-jdk15.0.2-linux_x64.tar.gz` |
| 16 | `16.0.2-zulu` | `zulu16.32.15-ca-jdk16.0.2-linux_x64.tar.gz` |
| 17 | `17.0.21.1+2-tem` | `OpenJDK17U-jdk_x64_linux_hotspot_17.0.21.1_2.tar.gz` |
| 18 | `18.0.2-zulu` | `zulu18.32.11-ca-jdk18.0.2-linux_x64.tar.gz` |
| 19 | `19.0.2-zulu` | `zulu19.32.13-ca-jdk19.0.2-linux_x64.tar.gz` |
| 20 | `20.0.2-zulu` | `zulu20.32.11-ca-jdk20.0.2-linux_x64.tar.gz` |
| 21 | `21.0.13.1+2-tem` | `OpenJDK21U-jdk_x64_linux_hotspot_21.0.13.1_2.tar.gz` |
| 22 | `22.0.2-zulu` | `zulu22.32.15-ca-jdk22.0.2-linux_x64.tar.gz` |
| 23 | `23.0.2-zulu` | `zulu23.32.11-ca-jdk23.0.2-linux_x64.tar.gz` |
| 24 | `24.0.2-zulu` | `zulu24.32.13-ca-jdk24.0.2-linux_x64.tar.gz` |
| 25 | `25.0.5.1+2-tem` | `OpenJDK25U-jdk_x64_linux_hotspot_25.0.5.1_2.tar.gz` |
| 26 | `26.0.2.1+1-tem` | `OpenJDK26U-jdk_x64_linux_hotspot_26.0.2.1_1.tar.gz` |
| 27 | `27.0.1.1+4-tem` | `OpenJDK27U-jdk_x64_linux_hotspot_27.0.1.1_4.tar.gz` |
| 28 | `28.0.0.0+ea.26-open` | `openjdk-28-ea+26_linux-x64_bin.tar.gz` |

Dois desvios que vale saber:

- **O SDKMAN nao distribui o JDK 1.0-1.4 nem o 5.** O mais antigo que existe e o
  JDK 6 - que e exatamente o mesmo JDK que o container dessas versoes usa. Entao
  o `.sdkmanrc` aponta para ele, e o `scripts/run.sh` compila com
  `-source 1.4`/`-source 1.5`. Os dois caminhos ficam coerentes.
- **O SDKMAN nao mantem Temurin para releases nao-LTS** (9, 10, 12-16, 18-20,
  22-24): nessas os identificadores Temurin deram 404 e o `.sdkmanrc` usa
  **Zulu** - a **mesma versao** de JDK, so outro fornecedor. O JDK do container
  e o do `.sdkmanrc` apontam para a mesma versao (ex.: 21 = Temurin 21.0.13.1
  no Docker, e no SDKMAN tambem `-tem`).
