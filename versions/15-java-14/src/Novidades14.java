public class Novidades14 {

    enum Estacao { VERAO, OUTONO, INVERNO, PRIMAVERA }

    /** Agora definitivo: nao precisa de --enable-preview (JEP 361). */
    static String roupa(Estacao e) {
        return switch (e) {
            case VERAO -> "camiseta";
            case OUTONO, PRIMAVERA -> "jaqueta leve";
            case INVERNO -> "casaco";
        };
    }

    static int diasUteis(Estacao e) {
        // Formas antigas e novas convivem; o compilador checa exaustividade.
        return switch (e) {
            case VERAO -> 5;
            case OUTONO, PRIMAVERA -> {
                int dias = 5;
                yield dias;                 // yield tambem e definitivo aqui
            }
            case INVERNO -> 0;
        };
    }

    public static void main(String[] args) {
        System.out.println("Java 14 (2020) - switch expression definitivo + NPE explicativa");

        for (Estacao e : Estacao.values()) {
            System.out.println("  " + e + " -> " + roupa(e) + " (" + diasUteis(e) + " dias uteis)");
        }

        // JEP 358: a mensagem da NPE diz o que era nulo (ligada por padrao no 14).
        try {
            String nomeCompleto = null;
            nomeCompleto.trim();
        } catch (NullPointerException e) {
            System.out.println("  NPE explicativa: " + e.getMessage());
        }

        // JEP 359 (preview, com --enable-preview):
        //   record Ponto(int x, int y) {}
        // O Java 16 torna isso definitivo - veja o diretorio 17-java-16.
        System.out.println("  CMS e Pack200 foram removidos no 14 (JEP 363/367)");
    }
}
