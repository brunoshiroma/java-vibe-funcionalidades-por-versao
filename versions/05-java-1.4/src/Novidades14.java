import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Novidades14 {

    public static void main(String[] args) {
        System.out.println("Java 1.4 (2002) - regex, assert e causa raiz");

        // --- Expressoes regulares: java.util.regex -------------------------
        Pattern p = Pattern.compile("(\\w+)@(\\w+)\\.(com|org|net)");
        Matcher m = p.matcher("contato: bruno@exemplo.com e ana@teste.org");

        while (m.find()) {
            System.out.println("  usuario=" + m.group(1)
                    + " dominio=" + m.group(2)
                    + " tld=" + m.group(3));
        }
        System.out.println("  replaceAll: " + m.replaceAll("<email>"));

        // --- assert: ligado apenas com 'java -ea' --------------------------
        int total = 42;
        assert total > 0 : "total deveria ser positivo";
        System.out.println("  assert passou (rode com -ea para ve-lo agir)");

        // --- Excecoes encadeadas: a causa nao se perde mais ----------------
        try {
            registrar(null);
        } catch (IllegalArgumentException e) {
            System.out.println("  causa raiz: " + e.getCause().getMessage());
            System.out.println("  mensagem  : " + e.getMessage());
        }
    }

    static void registrar(String nome) {
        try {
            nome.length();
        } catch (NullPointerException causa) {
            // Construtor (String, Throwable) e getCause(): novidade do 1.4.
            throw new IllegalArgumentException("nome invalido", causa);
        }
    }
}
