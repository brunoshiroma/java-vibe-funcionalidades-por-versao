import java.io.BufferedReader;
import java.io.Console;
import java.io.StringReader;
import java.util.Arrays;

public class Novidades6 {

    /** Nova em Java 6: implementar interface E deixar o @Override valer. */
    interface Saudacao {
        String ola();
    }

    static class Impl implements Saudacao {
        @Override                      // <- aceito para interfaces so a partir do 6
        public String ola() {
            return "Java 6 (2006)";
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(new Impl().ola());

        // String.isEmpty(): cansa de escrever length() == 0.
        String vazio = "";
        System.out.println("  isEmpty()  : " + vazio.isEmpty());
        System.out.println("  valueOf    : " + String.valueOf(3.14));
        System.out.println("  copyOf     : " + Arrays.toString(Arrays.copyOf(new int[] {1, 2}, 4)));

        // Console (java.io.Console): leitura sem Scanner, so a partir do 6.
        Console console = System.console();
        System.out.println("  Console    : " + (console == null ? "sem TTY (esperado no container)"
                                                               : "conectado a um terminal"));

        // Leitura de buffer: padrao da epoca, antes do try-with-resources.
        BufferedReader in = new BufferedReader(new StringReader("linha um\nlinha dois"));
        try {
            String linha;
            while ((linha = in.readLine()) != null) {
                System.out.println("  leu: " + linha);
            }
        } finally {
            in.close();
        }

        // javax.script existe a partir do 6 (uma engine e opcional).
        System.out.println("  javax.script disponivel: " + ScriptingExiste());
    }

    static boolean ScriptingExiste() {
        try {
            Class.forName("javax.script.ScriptEngineManager");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
