/**
 * Java 20 (2023) - record patterns aninhados (JEP 432, preview) e
 * pattern matching no switch (JEP 433, 4a preview).
 * Compile: javac --enable-preview --release 20
 */
public class Novidades20 {

    record Ponto(int x, int y) {}
    record Linha(Ponto inicio, Ponto fim) {}
    record Caixa(String nome, Linha contorno) {}

    // Um pattern para cada nivel da estrutura - sem um unico getX().
    static String descrever(Object o) {
        return switch (o) {
            case Caixa(String nome, Linha(Ponto(int x1, int y1), Ponto(int x2, int y2))) ->
                    "caixa '" + nome + "' de (" + x1 + "," + y1 + ") ate (" + x2 + "," + y2 + ")";
            case Linha(Ponto(int x1, int y1), Ponto(int x2, int y2)) ->
                    "linha de (" + x1 + "," + y1 + ") a (" + x2 + "," + y2 + ")";
            case Ponto(int x, int y) -> "ponto " + x + "," + y;
            default -> "desconhecido";
        };
    }

    public static void main(String[] args) {
        System.out.println("Java 20 (2023) - record patterns aninhados (preview)");

        System.out.println("  " + descrever(new Ponto(1, 2)));
        System.out.println("  " + descrever(new Linha(new Ponto(0, 0), new Ponto(10, 10))));
        System.out.println("  " + descrever(new Caixa("janela",
                new Linha(new Ponto(1, 1), new Ponto(2, 2)))));
        System.out.println("  " + descrever("nao e record nenhum"));

        // O que isso substitui (o "antes", ainda valido e mais verboso):
        Object obj = new Linha(new Ponto(3, 3), new Ponto(4, 4));
        if (obj instanceof Linha) {
            Linha l = (Linha) obj;
            System.out.println("  antes: cast explicito -> " + l.inicio().x() + "," + l.inicio().y());
        }
    }
}
