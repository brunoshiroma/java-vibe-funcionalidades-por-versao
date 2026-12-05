// Java 25 (JEP 512, DEFINITIVO) - compact source file.
//
// Sem 'public class X', sem 'public static void main(String[] args)',
// sem import de java.lang. O compilador cria a classe implicita e a
// classe e executavel com: java src/Compacto.java
//
// (aqui ela e compilada para ./out e executada pelo scripts/run.sh)

void main() {
    System.out.println("Java 25 (2025) - LTS: arquivo compacto, sem 'class' nem 'static'");

    var versao = new Versao(25, "LTS");
    System.out.println("  " + versao);

    // Sem 'import java.util.*': declaracoes de import de modulo (JEP 511)
    // permitem importar o modulo inteiro de uma vez:
    //     import module java.base;
    var frutas = java.util.List.of("banana", "maca", "uva");
    frutas.stream().sorted().forEach(f -> System.out.println("  fruta: " + f));

    // Em arquivo compacto, 'IO.println("...")' e o atalho de System.out.println
    // (a classe java.lang.IO e importada automaticamente do java.base).
    System.out.println("  instance main method: nao ha mais o ritual do String[] args");
}

/// Record de apoio: no arquivo compacto ele e membro da classe implicita.
record Versao(int numero, String tipo) {
}
