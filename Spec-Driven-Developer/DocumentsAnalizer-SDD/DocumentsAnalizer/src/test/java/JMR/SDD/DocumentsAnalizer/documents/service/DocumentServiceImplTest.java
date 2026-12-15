package JMR.SDD.DocumentsAnalizer.documents.service;

import JMR.SDD.DocumentsAnalizer.documents.controller.DocumentResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.DocumentSummaryResponse;
import JMR.SDD.DocumentsAnalizer.documents.controller.PageResponse;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentEntity;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentFormat;
import JMR.SDD.DocumentsAnalizer.documents.entity.DocumentStatus;
import JMR.SDD.DocumentsAnalizer.documents.repository.DocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentServiceImplTest {

    @Mock
    private DocumentRepository repository;

    @Mock
    private TextExtractor textExtractor;

    private TextHashGenerator hashGenerator;
    private DocumentServiceImpl service;

    @BeforeEach
    void setUp() {
        hashGenerator = new TextHashGenerator();
        service = new DocumentServiceImpl(repository, textExtractor, hashGenerator);
    }

    private DocumentEntity entity(long id, DocumentStatus status) {
        DocumentEntity entity = new DocumentEntity();
        entity.setId(id);
        entity.setHash("a".repeat(64));
        entity.setFormato(DocumentFormat.TXT);
        entity.setTextoTranscripto("contenido sensible");
        entity.setTopico("");
        entity.setEstado(status);
        entity.setFechaAlta(OffsetDateTime.parse("2026-12-12T10:00:00Z"));
        return entity;
    }

    @Test
    void registraDocumentoValidoEnEstadoPendiente() {
        MockMultipartFile file = new MockMultipartFile("file", "prueba.txt", "text/plain", "Hola".getBytes(StandardCharsets.UTF_8));
        when(textExtractor.extract(any(), eq("prueba.txt"), eq(DocumentFormat.TXT)))
                .thenReturn(new ExtractedText("Hola"));
        when(repository.save(any(DocumentEntity.class))).thenAnswer(invocation -> {
            DocumentEntity e = invocation.getArgument(0);
            e.setId(1L);
            return e;
        });

        DocumentResponse response = service.register(file);

        assertEquals(1L, response.id());
        assertEquals(hashGenerator.sha256Hex("Hola"), response.hash());
        assertEquals("TXT", response.formato());
        assertEquals("Hola", response.textoTranscripto());
        assertEquals("", response.topico());
        assertEquals("Pendiente", response.estado());
        assertNotNull(response.fechaAlta());

        ArgumentCaptor<DocumentEntity> captor = ArgumentCaptor.forClass(DocumentEntity.class);
        verify(repository).save(captor.capture());
        assertEquals(DocumentStatus.PENDING, captor.getValue().getEstado());
    }

    @Test
    void registrarDosVecesArchivoIgualCreaDosIndependientes() {
        MockMultipartFile file = new MockMultipartFile("file", "prueba.txt", "text/plain", "Hola".getBytes(StandardCharsets.UTF_8));
        when(textExtractor.extract(any(), eq("prueba.txt"), eq(DocumentFormat.TXT)))
                .thenReturn(new ExtractedText("Hola"));
        when(repository.save(any(DocumentEntity.class))).thenAnswer(invocation -> {
            DocumentEntity e = invocation.getArgument(0);
            e.setId(10L + System.nanoTime() % 1000);
            return e;
        });

        DocumentResponse first = service.register(file);
        DocumentResponse second = service.register(file);

        assertNotNull(first.id());
        assertNotNull(second.id());
        verify(repository, org.mockito.Mockito.times(2)).save(any(DocumentEntity.class));
    }

    @Test
    void rechazaArchivoAusente() {
        InvalidDocumentException ex = assertThrows(InvalidDocumentException.class, () -> service.register(null));
        assertEquals("Falta el archivo", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaArchivoVacio() {
        MockMultipartFile file = new MockMultipartFile("file", "vacio.txt", "text/plain", new byte[0]);
        InvalidDocumentException ex = assertThrows(InvalidDocumentException.class, () -> service.register(file));
        assertTrue(ex.getMessage().toLowerCase().contains("vacío"));
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaFormatoNoAdmitido() {
        MockMultipartFile file = new MockMultipartFile("file", "ejecutable.exe", "application/octet-stream", "abc".getBytes(StandardCharsets.UTF_8));
        InvalidDocumentException ex = assertThrows(InvalidDocumentException.class, () -> service.register(file));
        assertTrue(ex.getMessage().contains("Formato no admitido"));
        verify(textExtractor, never()).extract(any(), any(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaArchivoSinTextoExtraible() {
        MockMultipartFile file = new MockMultipartFile("file", "escaneado.pdf", "application/pdf", "%PDF".getBytes(StandardCharsets.UTF_8));
        when(textExtractor.extract(any(), eq("escaneado.pdf"), eq(DocumentFormat.PDF)))
                .thenThrow(new InvalidDocumentException("El archivo no contiene texto extraíble"));

        InvalidDocumentException ex = assertThrows(InvalidDocumentException.class, () -> service.register(file));
        assertTrue(ex.getMessage().contains("no contiene texto extraíble"));
        verify(repository, never()).save(any());
    }

    @Test
    void errorExtraccionNoExponeContenido() {
        MockMultipartFile file = new MockMultipartFile("file", "prueba.txt", "text/plain", "SECRETO".getBytes(StandardCharsets.UTF_8));
        when(textExtractor.extract(any(), eq("prueba.txt"), eq(DocumentFormat.TXT)))
                .thenThrow(new RuntimeException("fallo con SECRETO"));

        InvalidDocumentException ex = assertThrows(InvalidDocumentException.class, () -> service.register(file));
        assertFalse(ex.getMessage().contains("SECRETO"));
        verify(repository, never()).save(any());
    }

    @Test
    void listaSinFiltrosExcluyeEliminados() {
        PageImpl<DocumentEntity> page = new PageImpl<>(List.of(entity(1L, DocumentStatus.PENDING)), PageRequest.of(0, 20), 1);
        when(repository.findByEstadoNot(eq(DocumentStatus.DELETED), any(Pageable.class))).thenReturn(page);

        PageResponse<DocumentSummaryResponse> result = service.list(null, null, 0, 20);

        assertEquals(1, result.contenido().size());
        assertEquals("Pendiente", result.contenido().get(0).estado());
        assertEquals(0, result.pagina());
        assertEquals(20, result.tamano());
        verify(repository).findByEstadoNot(eq(DocumentStatus.DELETED), eq(PageRequest.of(0, 20)));
    }

    @Test
    void listaConAmbosFiltros() {
        PageImpl<DocumentEntity> page = new PageImpl<>(List.of(entity(2L, DocumentStatus.ERROR)), PageRequest.of(0, 10), 1);
        when(repository.findByEstadoAndFormatoAndEstadoNot(
                eq(DocumentStatus.ERROR), eq(DocumentFormat.TXT), eq(DocumentStatus.DELETED), any(Pageable.class)))
                .thenReturn(page);

        PageResponse<DocumentSummaryResponse> result = service.list(DocumentStatus.ERROR, DocumentFormat.TXT, 0, 10);

        assertEquals(1, result.contenido().size());
        assertEquals("Error", result.contenido().get(0).estado());
        assertEquals("TXT", result.contenido().get(0).formato());
    }

    @Test
    void listaRechazaFiltroEliminadoYPaginacionInvalida() {
        assertThrows(InvalidDocumentException.class,
                () -> service.list(DocumentStatus.DELETED, null, 0, 20));
        assertThrows(InvalidDocumentException.class,
                () -> service.list(null, null, -1, 20));
        assertThrows(InvalidDocumentException.class,
                () -> service.list(null, null, 0, 0));
    }

    @Test
    void obtienePorIdNoEliminado() {
        when(repository.findByIdAndEstadoNot(5L, DocumentStatus.DELETED))
                .thenReturn(Optional.of(entity(5L, DocumentStatus.PROCESSED)));
        DocumentResponse response = service.getById(5L);
        assertEquals(5L, response.id());
        assertEquals("Procesado", response.estado());
    }

    @Test
    void obtienePorIdNoEncontradoSiNoExisteOEliminado() {
        when(repository.findByIdAndEstadoNot(99L, DocumentStatus.DELETED)).thenReturn(Optional.empty());
        assertThrows(DocumentNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    void listaEliminados() {
        PageImpl<DocumentEntity> page = new PageImpl<>(List.of(entity(3L, DocumentStatus.DELETED)), PageRequest.of(0, 20), 1);
        when(repository.findByEstado(eq(DocumentStatus.DELETED), any(Pageable.class))).thenReturn(page);
        PageResponse<DocumentSummaryResponse> result = service.listDeleted(0, 20);
        assertEquals(1, result.contenido().size());
        assertEquals("Eliminado", result.contenido().get(0).estado());
    }

    @Test
    void bajaLogicaConservaRegistroYCambiaEstado() {
        DocumentEntity existing = entity(7L, DocumentStatus.PENDING);
        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.save(any(DocumentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DocumentResponse response = service.softDelete(7L);

        assertEquals("Eliminado", response.estado());
        assertEquals(existing.getTextoTranscripto(), response.textoTranscripto());
        assertEquals(existing.getHash(), response.hash());
        verify(repository).save(existing);
    }

    @Test
    void bajaLogicaRepetidaNoCambiaNada() {
        DocumentEntity deleted = entity(8L, DocumentStatus.DELETED);
        when(repository.findById(8L)).thenReturn(Optional.of(deleted));

        DocumentResponse response = service.softDelete(8L);

        assertEquals("Eliminado", response.estado());
        assertNotEquals(DocumentStatus.PENDING, deleted.getEstado());
        verify(repository, never()).save(any());
    }

    @Test
    void bajaLogicaInexistenteLanzaNoEncontrado() {
        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(DocumentNotFoundException.class, () -> service.softDelete(404L));
    }
}
