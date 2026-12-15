package JMR.SDD.DocumentsAnalizer.documents.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TextHashGeneratorTest {

    private final TextHashGenerator generator = new TextHashGenerator();

    @Test
    void generaSha256HexEnMinusculas() {
        assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                generator.sha256Hex("abc"));
    }

    @Test
    void mismoTextoMismoHash() {
        assertEquals(generator.sha256Hex("texto de prueba"), generator.sha256Hex("texto de prueba"));
    }

    @Test
    void rechazaTextoNulo() {
        assertThrows(NullPointerException.class, () -> generator.sha256Hex(null));
    }
}
