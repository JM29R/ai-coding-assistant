package JMR.SDD.DocumentsAnalizer.documents.service;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;

public interface TextExtractor {

    ExtractedText extract(byte[] content, String filename, DocumentFormat format);
}
