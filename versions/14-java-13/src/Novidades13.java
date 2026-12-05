public class Novidades13 {

    public static void main(String[] args) {
        System.out.println("Java 13 (2019) - text blocks e yield (preview)");

        // 1) Text block (JEP 355): a string termina na coluna do fechamento.
        String sql = """
                SELECT id, nome, preco
                FROM produtos
                WHERE preco > 10
                ORDER BY nome
                """;
        System.out.println("  SQL sem '\\n' nem concatenacao:");
        System.out.print(sql);

        // 2) Text block escapando aspas e mantendo a indentacao.
        String json = """
                {
                  "versao": 13,
                  "recurso": "text blocks",
                  "aspas": "diretas, sem escape"
                }""";
        System.out.println("  JSON: " + json.replace("\n", " "));

        // 3) yield: o 'break valor' do Java 12 foi renomeado (JEP 354).
        int mes = 2;
        int dias = switch (mes) {
            case 4, 6, 9, 11 -> 30;
            case 2 -> 28;
            default -> {
                int trintaEUm = 31;
                yield trintaEUm;          // <-- antes era 'break trintaEUm'
            }
        };
        System.out.println("  yield no switch (novo no 13): " + dias + " dias em " + mes + "/2024");
        System.out.println("  compare com 13-java-12: a unica diferenca e 'break' -> 'yield'");
    }
}
