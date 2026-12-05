package br.com.exemplo;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        System.out.println("Java 9 (2017) - o fim do classpath como unica opcao");

        // 1) A propria classe sabe em que modulo ela vive.
        Module meuModulo = Main.class.getModule();
        System.out.println("  modulo atual        : " + meuModulo.getName());
        System.out.println("  nomeado (nao anonimo): " + meuModulo.isNamed());
        System.out.println("  requires java.logging: " + meuModulo.getDescriptor()
                .requires().stream().anyMatch(r -> r.name().equals("java.logging")));

        // 2) Fabricas de colecao imutaveis (JEP 269).
        List<String> recursos = List.of("modulos", "JShell", "G1 padrao", "List.of");
        Map<String, Integer> versao = Map.of("Java 8", 2014, "Java 9", 2017);
        System.out.println("  List.of             : " + recursos);
        System.out.println("  Map.of              : " + versao);

        // 3) log via modulo do JDK (requires java.logging).
        LOG.info("java.util.logging e um modulo: java.base nao o contem");

        // 4) Stream.ofNullable (JEP 269 tambem na Stream API).
        System.out.println("  Stream.ofNullable   : "
                + java.util.stream.Stream.ofNullable(null).count() + " elemento(s)");

        System.out.println("  Comando equivalente : java --module-path out -m saudacao/br.com.exemplo.Main");
    }
}
