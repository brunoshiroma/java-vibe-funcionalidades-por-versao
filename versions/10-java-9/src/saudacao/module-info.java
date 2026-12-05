/**
 * A declaracao que define o Java 9: um modulo nomeado.
 * Compila junto com o codigo e vira 'module-info.class'.
 */
module saudacao {

    requires java.logging;   // dependencia explicita de um modulo do JDK

    exports br.com.exemplo;  // o que este modulo publica para os demais
}
