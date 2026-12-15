package JMR.SDD.DocumentsAnalizer.documents.service;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpringAiTextExtractorTest {

    private final SpringAiTextExtractor extractor = new SpringAiTextExtractor();

    @Test
    void extraeTextoDeTxt() {
        ExtractedText result = extractor.extract("Hola mundo".getBytes(StandardCharsets.UTF_8), "prueba.txt", DocumentFormat.TXT);
        assertTrue(result.texto().contains("Hola mundo"));
    }

    @Test
    void extraeTextoDeMarkdown() {
        ExtractedText result = extractor.extract("# Titulo\n\nContenido".getBytes(StandardCharsets.UTF_8), "prueba.md", DocumentFormat.MD);
        assertTrue(result.texto().contains("Titulo"));
        assertTrue(result.texto().contains("Contenido"));
    }

    @Test
    void extraeTextoDeHtml() {
        ExtractedText result = extractor.extract("<html><body><p>Hola HTML</p></body></html>".getBytes(StandardCharsets.UTF_8), "prueba.html", DocumentFormat.HTML);
        assertTrue(result.texto().contains("Hola HTML"));
    }

    @Test
    void extraeTextoDePdf() throws Exception {
        byte[] pdf;
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                stream.newLineAtOffset(50, 700);
                stream.showText("Hola PDF");
                stream.endText();
            }
            document.save(out);
            pdf = out.toByteArray();
        }

        ExtractedText result = extractor.extract(pdf, "prueba.pdf", DocumentFormat.PDF);
        assertTrue(result.texto().replaceAll("\\s+", "").contains("HolaPDF"),
                "texto extraído: [" + result.texto() + "]");
    }

    @Test
    void rechazaContenidoVacio() {
        assertThrows(InvalidDocumentException.class, () -> extractor.extract(new byte[0], "vacio.txt", DocumentFormat.TXT));
    }

    @Test
    void rechazaArchivoSinTextoExtraible() {
        assertThrows(InvalidDocumentException.class,
                () -> extractor.extract("   \n\t  ".getBytes(StandardCharsets.UTF_8), "blanco.txt", DocumentFormat.TXT));
    }

    @Test
    void rechazaPdfInvalidoConErrorGenerico() {
        InvalidDocumentException ex = assertThrows(InvalidDocumentException.class,
                () -> extractor.extract("no es un pdf".getBytes(StandardCharsets.UTF_8), "roto.pdf", DocumentFormat.PDF));
        assertTrue(ex.getMessage() != null && !ex.getMessage().contains("no es un pdf"));
    }
}
