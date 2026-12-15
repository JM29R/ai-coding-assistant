package JMR.SDD.DocumentsAnalizer.documents.controller;

import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentStatus;
import JMR.SDD.DocumentsAnalizer.documents.service.DocumentNotFoundException;
import JMR.SDD.DocumentsAnalizer.documents.service.DocumentService;
import JMR.SDD.DocumentsAnalizer.documents.service.InvalidDocumentException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.OffsetDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DocumentControllerTest {

    @Mock
    private DocumentService documentService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DocumentController(documentService))
                .setControllerAdvice(new DocumentExceptionHandler())
                .build();
    }

    private DocumentResponse response(long id, String estado) {
        return new DocumentResponse(id, "a".repeat(64), "TXT", "texto", "", estado,
                OffsetDateTime.parse("2026-12-12T10:00:00Z"));
    }

    private PageResponse<DocumentSummaryResponse> summaryPage() {
        DocumentSummaryResponse summary = new DocumentSummaryResponse(1L, "a".repeat(64), "TXT", "", "Pendiente",
                OffsetDateTime.parse("2026-12-12T10:00:00Z"));
        return new PageResponse<>(List.of(summary), 1, 1, 0, 20);
    }

    @Test
    void registraDocumentoDevuelve201YLocation() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "prueba.txt", "text/plain", "Hola".getBytes());
        when(documentService.register(any())).thenReturn(response(1L, "Pendiente"));

        mockMvc.perform(multipart("/documents").file(file))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/documents/1"))
                .andExpect(jsonPath("$.estado").value("Pendiente"))
                .andExpect(jsonPath("$.formato").value("TXT"));
    }

    @Test
    void faltaArchivoDevuelve400() throws Exception {
        when(documentService.register(null)).thenThrow(new InvalidDocumentException("Falta el archivo"));

        mockMvc.perform(multipart("/documents"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Falta el archivo"));
    }

    @Test
    void listadoUsaPaginacionPorDefecto() throws Exception {
        when(documentService.list(null, null, 0, 20)).thenReturn(summaryPage());

        mockMvc.perform(get("/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[0].id").value(1))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamano").value(20));
        verify(documentService).list(null, null, 0, 20);
    }

    @Test
    void listadoAplicaFiltros() throws Exception {
        when(documentService.list(DocumentStatus.PENDING, DocumentFormat.PDF, 1, 5)).thenReturn(summaryPage());

        mockMvc.perform(get("/documents")
                        .param("estado", "Pendiente")
                        .param("formato", "PDF")
                        .param("pagina", "1")
                        .param("tamano", "5"))
                .andExpect(status().isOk());
        verify(documentService).list(DocumentStatus.PENDING, DocumentFormat.PDF, 1, 5);
    }

    @Test
    void filtrosInvalidosDevuelven400() throws Exception {
        mockMvc.perform(get("/documents").param("estado", "Eliminado"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/documents").param("estado", "Inexistente"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/documents").param("formato", "EXE"))
                .andExpect(status().isBadRequest());
        verify(documentService, never()).list(any(), any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt());
    }

    @Test
    void paginacionInvalidaDevuelven400() throws Exception {
        mockMvc.perform(get("/documents").param("pagina", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/documents").param("tamano", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/documents/deleted").param("pagina", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void consultaEliminados() throws Exception {
        when(documentService.listDeleted(0, 20)).thenReturn(summaryPage());

        mockMvc.perform(get("/documents/deleted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido").isArray());
        verify(documentService).listDeleted(0, 20);
    }

    @Test
    void obtienePorId() throws Exception {
        when(documentService.getById(7L)).thenReturn(response(7L, "Procesado"));

        mockMvc.perform(get("/documents/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.textoTranscripto").value("texto"));
    }

    @Test
    void noEncontradoDevuelve404SinContenidoSensible() throws Exception {
        when(documentService.getById(9L)).thenThrow(new DocumentNotFoundException("Documento no encontrado"));

        mockMvc.perform(get("/documents/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Documento no encontrado"))
                .andExpect(content().string(containsString("no encontrado")));
    }

    @Test
    void bajaLogicaDevuelve200() throws Exception {
        when(documentService.softDelete(3L)).thenReturn(response(3L, "Eliminado"));

        mockMvc.perform(delete("/documents/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Eliminado"));
    }
}
