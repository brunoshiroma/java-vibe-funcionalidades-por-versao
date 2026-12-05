public class Novidades12 {

    public static void main(String[] args) {
        System.out.println("Java 12 (2019) - switch expressions (preview)");

        int mes = 3;

        // JEP 325: o switch agora DEVOLVE valor. Observe o '->' e a ausencia de break.
        String estacao = switch (mes) {
            case 12, 1, 2 -> "verao";
            case 3, 4, 5 -> "outono";
            case 6, 7, 8 -> "inverno";
            case 9, 10, 11 -> "primavera";
            default -> throw new IllegalArgumentException("mes invalido: " + mes);
        };
        System.out.println("  mes " + mes + " -> " + estacao);

        // Bloco com varios statements: no Java 12 o valor sai com 'break valor'.
        // (o 'yield' so aparece no Java 13 - JEP 354)
        int dias = switch (mes) {
            case 4, 6, 9, 11 -> 30;
            case 2 -> 28;
            default -> {
                int trintaEUm = 31;
                break trintaEUm;
            }
        };
        System.out.println("  dias do mes       : " + dias);

        // Uso como statement tambem funciona (nao precisa de 'break' no '->').
        switch (estacao) {
            case "verao" -> System.out.println("  dica: protetor solar");
            case "inverno" -> System.out.println("  dica: casaco");
            default -> System.out.println("  dica: guarda-chuva");
        }

        System.out.println("  Shenandoah (experimental): -XX:+UseShenandoahGC");
        System.out.println("  compile com --enable-preview --release 12");
    }
}
