package JMR.SDD.DocumentsAnalizer.documents.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "documents")
@Getter
@Setter
@NoArgsConstructor
public class DocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64, updatable = false)
    private String hash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DocumentFormat formato;

    @Column(name = "texto_transcripto", nullable = false, columnDefinition = "TEXT")
    private String textoTranscripto;

    @Column(length = 255)
    private String topico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DocumentDifficulty dificultad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DocumentStatus estado;

    @Column(name = "fecha_alta", nullable = false)
    private OffsetDateTime fechaAlta;
}
