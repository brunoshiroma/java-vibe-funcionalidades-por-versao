import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.List;
import java.util.Map;

public class Novidades22 {

    public static void main(String[] args) {
        System.out.println("Java 22 (2024) - variaveis sem nome e FFM API definitivos");

        // 1) Variavel sem nome (JEP 456): o '_' documenta a intencao.
        try {
            Integer.parseInt("isto-nao-e-numero");
        } catch (NumberFormatException _) {          // nao precisamos da excecao
            System.out.println("  catch (_)  : a excecao foi tratada sem receber nome");
        }

        // Unnamed patterns em record/switch tambem valem, mas o caso classico e o for.
        for (String _ : List.of("a", "b", "c")) {
            System.out.println("  for (_)    : iterando sem se importar com o item");
        }

        Map<String, Integer> estoque = Map.of("teclado", 3, "mouse", 7);
        estoque.forEach((produto, quantidade) ->
                System.out.println("  lambda     : " + produto + " -> " + quantidade));

        // 2) Foreign Function & Memory API (JEP 454) - FINAL nesta versao.
        //    Memoria nativa gerenciada pelo try-with-resources, sem Unsafe.
        try (Arena arena = Arena.ofConfined()) {
            long tamanho = 3L * ValueLayout.JAVA_INT.byteSize();
            MemorySegment dados = arena.allocate(tamanho);
            for (int i = 0; i < 3; i++) {
                dados.set(ValueLayout.JAVA_INT, (long) i * 4, (i + 1) * 100);
            }
            long soma = 0;
            for (int i = 0; i < 3; i++) {
                soma += dados.get(ValueLayout.JAVA_INT, (long) i * 4);
            }
            System.out.println("  FFM API    : " + dados.byteSize()
                    + " bytes fora do heap, soma=" + soma);
            System.out.println("  endereco nativo: " + dados.address());
        }   // Arena fechada aqui: memoria devolvida ao SO, sem free() manual

        System.out.println("  FFM substitui o JNI: Linker + SymbolLookup + Arena");
    }
}
