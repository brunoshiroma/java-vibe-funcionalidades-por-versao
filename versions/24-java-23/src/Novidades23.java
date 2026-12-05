/// # Java 23 - Javadoc em Markdown (JEP 467)
///
/// O `///` (tres barras) introduz **comentarios de documentacao** escritos em
/// Markdown, e nao em HTML. O `javadoc` gera o mesmo HTML de antes, mas o texto
/// que voce escreve e legivel no editor.
///
/// ## O que da para escrever aqui
///
/// - **negrito**, *italico*, `codigo`
/// - listas, tabelas e citacoes (como este bloco)
/// - blocos de codigo com tres crases
///
/// ```java
/// var exemplo = "bloco de codigo dentro do Javadoc";
/// ```
///
/// | Comando            | Efeito                          |
/// |--------------------|---------------------------------|
/// | `javadoc Arquivo`  | gera o HTML com o Markdown      |
/// | `javac`            | ignora o conteudo dos `///`     |
///
/// @see <a href="https://openjdk.org/jeps/467">JEP 467</a>
public class Novidades23 {

    /// Soma dois inteiros.
    ///
    /// O corpo em Markdown permite explicar a *intencao* e nao o obvio:
    ///
    /// 1. nao ha surpresa com overflow de `int`;
    /// 2. o retorno e o valor matematico da soma.
    ///
    /// @param a parcela esquerda
    /// @param b parcela direita
    /// @return a soma de `a` com `b`
    public static int somar(int a, int b) {
        return a + b;
    }

    public static void main(String[] args) {
        System.out.println("Java 23 (2024) - Javadoc em Markdown (JEP 467, definitivo)");
        System.out.println("  somar(20, 3) = " + somar(20, 3));
        System.out.println("  o doc acima usa /// e Markdown; veja:");
        System.out.println("    javadoc -d /tmp/doc -sourcepath src br.com.Doc");
        System.out.println();
        System.out.println("  Outras novidades da 23 sao preview ou de runtime:");
        System.out.println("   * ZGC generacional por padrao (JEP 474)");
        System.out.println("   * import module java.base;   (JEP 476, preview)");
        System.out.println("   * case int i ->               (JEP 455, preview)");
    }
}
