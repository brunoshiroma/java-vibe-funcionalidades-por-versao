public class OlaMundo {

    public static void main(String[] args) {
        // Java 1.0: sem varargs (args e String[] mesmo), sem generics,
        // sem for-each, sem autoboxing. Isso era tudo.
        System.out.println("Java 1.0 (1996) - Ola, Mundo!");

        // Vector e Hashtable: as colecoes originais, sincronizadas por padrao.
        java.util.Vector vetor = new java.util.Vector();
        vetor.addElement("bytecode");
        vetor.addElement("JVM");
        vetor.addElement("garbage collector");

        System.out.println("A promessa original: " + vetor.size() + " ideias.");
        for (int i = 0; i < vetor.size(); i++) {
            System.out.println("  - " + vetor.elementAt(i));
        }
    }
}
