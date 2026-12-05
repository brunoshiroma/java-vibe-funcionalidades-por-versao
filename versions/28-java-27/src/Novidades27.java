import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.List;
import java.util.Set;

/**
 * Java 27 (2026) - release de runtime: G1 padrao em qualquer ambiente (JEP 523),
 * cabecalho de objeto compacto por padrao (JEP 534) e TLS 1.3 pos-quantico (JEP 527).
 * Nenhum deles muda uma linha do seu codigo - todos mudam o que a JVM faz.
 */
public class Novidades27 {

    /** Classe pequena de proposito: o ganho do cabecalho compacto e por objeto. */
    static final class Item {
        final int id;
        final String nome;

        Item(int id, String nome) {
            this.id = id;
            this.nome = nome;
        }
    }

    public static void main(String[] args) {
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        System.out.println("Java 27 (2026) - runtime por padrao");
        System.out.println("  VM           : " + runtime.getVmName() + " " + runtime.getVmVersion());
        System.out.println("  argumentos   : " + runtime.getInputArguments());

        // 1) JEP 523: qual coletor foi escolhido automaticamente?
        var coletores = ManagementFactory.getGarbageCollectorMXBeans();
        coletores.forEach(gc -> System.out.println("  GC           : " + gc.getName()
                + " (coletas=" + gc.getCollectionCount() + ")"));
        System.out.println("  Esperado: G1, mesmo com 1 CPU ou menos de 1792 MB de RAM");

        // 2) JEP 534: cabecalho de 64 bits - o ganho aparece no volume de objetos.
        System.out.println();
        System.out.println("  JEP 534 - compact object headers (Ligado por padrao):");
        Runtime rt = Runtime.getRuntime();
        for (int volta = 0; volta < 2; volta++) {
            rt.gc();
        }
        long antes = rt.totalMemory() - rt.freeMemory();
        Item[] itens = new Item[200_000];
        for (int i = 0; i < itens.length; i++) {
            itens[i] = new Item(i, "item-" + i);
        }
        long depois = rt.totalMemory() - rt.freeMemory();
        System.out.printf("    %,d objetos ~ %,d bytes de heap (%.1f bytes/objeto)%n",
                itens.length, depois - antes, (double) (depois - antes) / itens.length);
        System.out.println("    o cabecalho caiu de 12/16 bytes para 8 bytes por objeto");
        System.out.println("    (comparar: -XX:-UseCompactObjectHeaders volta ao formato antigo)");

        // 3) JEP 527: a troca de chaves do TLS 1.3 e pos-quantica por padrao.
        System.out.println();
        System.out.println("  JEP 527 - TLS 1.3 hibrido pos-quantico:");
        System.out.println("    suite preferida: X25519MLKEM768 (ML-KEM 768 + X25519)");
        System.out.println("    provedores de KEM disponiveis: " + kemsDisponiveis());
        System.out.println("    para auditar: -Djavax.net.debug=ssl:handshake");

        // 4) JEP 536: o JFR passa a redigir dados sensiveis antes de gravar.
        System.out.println();
        System.out.println("  JEP 536 - JFR redige -D, env e system properties por padrao");
    }

    /** Um candidato a KEM esta disponivel se o provedor o resolve. */
    static List<String> kemsDisponiveis() {
        return Set.of("ML-KEM", "ML-DSA").stream()
                .filter(Novidades27::resolvivel)
                .sorted()
                .toList();
    }

    static boolean resolvivel(String nome) {
        try {
            // KeyAgreement e javax.crypto (nao java.security), desde o JDK 1.4.
            javax.crypto.KeyAgreement.getInstance(nome);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
