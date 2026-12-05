/**
 * Java 17 (2021) - LTS: sealed classes definitivas (JEP 409) e
 * pattern matching no switch em preview (JEP 406).
 * Compile: javac --enable-preview --release 17
 */
public class Novidades17 {

    /** Hierarquia FECHADA: so estes tres podem implementar Forma (JEP 409). */
    sealed interface Forma permits Circulo, Quadrado, Retangulo {}

    record Circulo(double raio) implements Forma {}
    record Quadrado(double lado) implements Forma {}
    record Retangulo(double base, double altura) implements Forma {}

    /** Sem 'default': o compilador sabe que os 3 casos cobrem tudo. */
    static double area(Forma f) {
        return switch (f) {
            case Circulo c -> Math.PI * c.raio() * c.raio();
            case Quadrado q -> q.lado() * q.lado();
            case Retangulo r -> r.base() * r.altura();
        };
    }

    static String descricao(Forma f) {
        return switch (f) {
            case Circulo c -> "circulo de raio " + c.raio();
            case Quadrado q -> "quadrado de lado " + q.lado();
            case Retangulo r -> "retangulo " + r.base() + "x" + r.altura();
        };
    }

    public static void main(String[] args) {
        System.out.println("Java 17 (2021) - LTS: sealed + pattern matching (preview)");

        Forma[] formas = { new Circulo(2), new Quadrado(3), new Retangulo(2, 5) };
        for (Forma f : formas) {
            System.out.printf("  %-28s area = %.2f%n", descricao(f), area(f));
        }

        System.out.println("  a hierarquia selada deixa o switch exaustivo SEM 'default'");
        System.out.println("  (se alguem criar uma subclasse nova, o codigo para de compilar)");

        // JEP 356: a API de geradores aleatorios agora e uma fabrica por algoritmo.
        // Cuidado: nomes como "Xoroshiro128Plus" nao estao em all() - use os LXM.
        System.out.println("  geradores disponiveis: "
                + java.util.random.RandomGeneratorFactory.all()
                        .map(f -> f.name())
                        .filter(n -> n.startsWith("L"))
                        .sorted()
                        .limit(3)
                        .collect(java.util.stream.Collectors.joining(", ")));
    }
}
