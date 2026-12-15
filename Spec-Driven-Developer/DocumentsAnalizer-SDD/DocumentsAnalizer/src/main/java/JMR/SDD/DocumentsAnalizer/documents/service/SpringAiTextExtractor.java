package JMR.SDD.DocumentsAnalizer.documents.service;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Slf4j
public class SpringAiTextExtractor implements TextExtractor {

    @Override
    public ExtractedText extract(byte[] content, String filename, DocumentFormat format) {
        if (content == null || content.length == 0) {
            throw new InvalidDocumentException("El archivo está vacío");
        }
        try {
            NamedByteArrayResource resource = new NamedByteArrayResource(content, filename);
            List<Document> documents = format == DocumentFormat.PDF
                    ? new PagePdfDocumentReader(resource, PdfDocumentReaderConfig.defaultConfig()).get()
                    : new TikaDocumentReader(resource).get();

            String texto = documents.stream()
                    .map(Document::getText)
                    .filter(Objects::nonNull)
                    .map(String::strip)
                    .filter(fragment -> !fragment.isEmpty())
                    .collect(Collectors.joining("\n"));

            if (texto.isBlank()) {
                throw new InvalidDocumentException("El archivo no contiene texto extraíble");
            }
            return new ExtractedText(texto);
        } catch (InvalidDocumentException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("Fallo al extraer texto: formato={}, tipoError={}", format, ex.getClass().getSimpleName());
            throw new InvalidDocumentException("No se pudo extraer texto del archivo");
        }
    }

    private static final class NamedByteArrayResource extends ByteArrayResource {

        private final String filename;

        private NamedByteArrayResource(byte[] byteArray, String filename) {
            super(byteArray);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
