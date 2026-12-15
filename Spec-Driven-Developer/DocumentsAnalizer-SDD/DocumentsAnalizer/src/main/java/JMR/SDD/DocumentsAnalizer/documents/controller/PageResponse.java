package JMR.SDD.DocumentsAnalizer.documents.controller;

import java.util.List;

public record PageResponse<T>(
        List<T> contenido,
        long totalElementos,
        int totalPaginas,
        int pagina,
        int tamano) {
}
