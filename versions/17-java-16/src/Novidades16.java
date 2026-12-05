import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Novidades16 {

    /** Record (JEP 395): classe de dados imutavel, final e com tudo gerado. */
    record Ponto(int x, int y) implements Comparable<Ponto> {

        /** Construtor compacto: validacao sem repetir a atribuicao dos campos. */
        Ponto {
            if (x < 0 || y < 0) {
                throw new IllegalArgumentException("coordenada negativa: " + x + "," + y);
            }
        }

        int soma() {
            return x + y;
        }

        public int compareTo(Ponto outro) {
            return Integer.compare(soma(), outro.soma());
        }
    }

    static String descrever(Object obj) {
        // Pattern matching em instanceof (JEP 394) - sem cast, sem variavel extra.
        if (obj instanceof Ponto p) {
            return "Ponto(" + p.x() + "," + p.y() + ") soma=" + p.soma();
        } else if (obj instanceof String s && !s.isBlank()) {
            return "String com " + s.length() + " caracteres";
        }
        return "desconhecido";
    }

    public static void main(String[] args) {
        System.out.println("Java 16 (2021) - records e pattern matching em instanceof");

        System.out.println("  " + descrever(new Ponto(3, 4)));
        System.out.println("  " + descrever("  java 16  "));
        System.out.println("  " + descrever(42));

        // Record da acesso por metodo de acesso: x() e y(), nao getX().
        Ponto p = new Ponto(1, 2);
        System.out.println("  toString gerado : " + p);
        System.out.println("  equals gerado   : " + p.equals(new Ponto(1, 2)));
        System.out.println("  hashCode gerado : " + (p.hashCode() == new Ponto(1, 2).hashCode()));

        // Stream.toList() (JEP 396 do 16): o fim do collect(Collectors.toList()).
        List<Ponto> pontos = List.of(new Ponto(5, 1), new Ponto(1, 1), new Ponto(2, 2));
        System.out.println("  toList()        : " + pontos.stream().sorted().toList());
        System.out.println("  collect antigo  : " + Stream.of(1, 2, 3)
                .map(n -> n * 2).collect(Collectors.toList()));

        try {
            new Ponto(-1, 0);
        } catch (IllegalArgumentException e) {
            System.out.println("  construtor compacto barrou: " + e.getMessage());
        }
    }
}
