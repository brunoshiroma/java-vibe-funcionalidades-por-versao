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
