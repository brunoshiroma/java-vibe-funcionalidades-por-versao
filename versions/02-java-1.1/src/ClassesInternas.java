public class ClassesInternas {

    private String linguagem = "Java 1.1";
    private int ano = 1997;

    /** Classe interna "nao estatica": enxerga os campos do objeto externo. */
    class Detalhe {
        void imprime() {
            // Sem 'ClassesInternas.this.linguagem' nao funcionaria em Java 1.0.
            System.out.println("  " + linguagem + " (" + ano + ") - classe interna");
        }
    }

    public static void main(String[] args) throws Exception {
        // 1) Classe interna + classe anonima (o "closure" da epoca).
        ClassesInternas externo = new ClassesInternas();
        Detalhe d = externo.new Detalhe();
        d.imprime();

        Runnable r = new Runnable() {
            public void run() {
                System.out.println("  classe anonima implementando Runnable");
            }
        };
        r.run();

        // 2) Reflexao: descobrir e invocar em tempo de execucao (novidade de 1.1).
        Class c = Class.forName("javax.swing.JFrame");
        System.out.println("  reflexao achou: " + c.getName());
        System.out.println("  metodos publicos de Object visiveis pela API de 1.1");

        // 3) Serializable + i18n em Reader/Writer.
        java.text.DateFormat f = java.text.DateFormat.getDateInstance();
        System.out.println("  i18n/DateFormat: " + f.format(new java.util.Date(0L)));
    }
}
