import java.io.File;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

public class Novidades24 {

    public static void main(String[] args) throws Exception {
        System.out.println("Java 24 (2025) - Stream Gatherers e Class-File API definitivos");

        // 1) Gatherers (JEP 485): operacoes intermediarias que o Stream nao tinha.
        var janelas = Stream.of(1, 2, 3, 4, 5)
                .gather(Gatherers.windowFixed(2))       // agrupa de 2 em 2
                .toList();
        System.out.println("  windowFixed(2)  : " + janelas);

        var deslizante = Stream.of(1, 2, 3, 4, 5)
                .gather(Gatherers.windowSliding(3))     // janela que anda 1
                .toList();
        System.out.println("  windowSliding(3): " + deslizante);

        var acumulado = Stream.of(1, 2, 3, 4)
                .gather(Gatherers.scan(() -> 0, Integer::sum))   // soma corrente
                .toList();
        System.out.println("  scan(soma)      : " + acumulado);

        var dobra = Stream.of(2, 3, 4)
                .gather(Gatherers.fold(() -> 1, (a, b) -> a * b))
                .toList();
        System.out.println("  fold(produto)   : " + dobra);

        // 2) Class-File API (JEP 484): ler o proprio bytecode - padrao, sem ASM.
        String classpath = System.getProperty("java.class.path");
        Path raiz = Path.of(classpath.split(File.pathSeparator)[0]);
        Path meuClass = raiz.resolve("Novidades24.class");
        if (Files.exists(meuClass)) {
            ClassFile cf = ClassFile.of();
            ClassModel modelo = cf.parse(Files.readAllBytes(meuClass));
            System.out.println("  Class-File API : " + modelo.thisClass().asInternalName()
                    + " | " + modelo.methods().size() + " metodos"
                    + " | versao " + modelo.majorVersion() + "."
                    + modelo.minorVersion());
            modelo.methods().stream()
                    .limit(3)
                    .forEach(m -> System.out.println("     - " + m.methodName().stringValue()
                            + m.methodType().stringValue()));
        }

        // 3) Security Manager: desativado definitivamente (JEP 486).
        System.out.println("  SecurityManager: " + System.getSecurityManager()
                + " (-Djava.security.manager nao funciona mais)");

        // 4) Virtual threads sem pinning no synchronized (JEP 491).
        Object trava = new Object();
        Thread vt = Thread.ofVirtual().start(() -> {
            synchronized (trava) {
                System.out.println("  synchronized em virtual thread: nao fixa mais a carrier");
            }
        });
        vt.join();

        System.out.println("  Optional/Stream ainda os mesmos: " + Optional.of(24).orElseThrow());
    }
}
