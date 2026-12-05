/**
 * Java 28 (Early Access) - Value Objects na primeira preview (JEP 401, Project Valhalla).
 *
 * Um 'value class' nao tem identidade: dois objetos com os mesmos valores sao
 * indistinguiveis e o JVM pode (e deve) deixa-los "planos" na memoria, sem
 * ponteiro e sem alocacao no heap.
 *
 * Preview: precisa de --enable-preview no javac E no java, com --release 28.
 */
public class Valores {

    /** A palavra 'value' antes de 'record' e a novidade do Java 28. */
    value record Ponto(int x, int y) {
        Ponto somar(Ponto outro) {
            return new Ponto(x + outro.x, y + outro.y);
        }
    }

    public static void main(String[] args) {
        System.out.println("Java 28 (EA) - Value Objects, a primeira preview do Valhalla");

        Ponto a = new Ponto(3, 4);
        Ponto b = new Ponto(3, 4);

        System.out.println("  value record     : " + a);
        System.out.println("  a.equals(b)      : " + a.equals(b));
        System.out.println("  a.x() = " + a.x() + ", a.y() = " + a.y());
        System.out.println("  a.somar(b)       : " + a.somar(b));

        // Em value objects, '==' NAO e uma pergunta adequada: nao ha identidade
        // para comparar. O que vale e o conteudo - e o JVM fica livre para
        // representar os dois como o MESMO pedaco de memoria (ou nao).
        System.out.println("  comparacao por identidade nao se aplica (use equals)");

        // O ganho pratico: arrays de value objects podem ser achatados.
        Ponto[] grade = new Ponto[1_000_000];
        for (int i = 0; i < grade.length; i++) {
            grade[i] = new Ponto(i % 100, i / 100);
        }
        System.out.println("  " + grade.length + " pontos: com achamento, sem 1M de ponteiros");

        System.out.println();
        System.out.println("  Outros destaques do 28 (nao-preview):");
        System.out.println("   * Structured concurrency DEFINITIVA (JEP 543)");
        System.out.println("   * PEM DEFINITIVO (JEP 542) e compilacao AOT (JEP 544)");
        System.out.println("   * ZGC que dimensiona o heap sozinho (JEP 545/546)");
        System.out.println("   * API de JSON incubando no proprio JDK (JEP 540)");
    }
}
