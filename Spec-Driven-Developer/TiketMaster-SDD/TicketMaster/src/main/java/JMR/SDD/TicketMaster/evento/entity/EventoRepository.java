package JMR.SDD.TicketMaster.evento.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Evento e WHERE e.id = :id")
    Optional<Evento> findByIdForUpdate(@Param("id") Long id);

    /**
     * Consulta única con todos los filtros opcionales. Un parámetro {@code null} se ignora.
     *
     * <ul>
     *   <li>Sin filtro de estado se devuelven todos los eventos.</li>
     *   <li>Con {@code estado} se devuelve solo ese estado.</li>
     *   <li>{@code desde}/{@code hasta} filtran por solapamiento del evento con el rango.</li>
     * </ul>
     */
    @Query("""
            SELECT e FROM Evento e
            WHERE (:estado IS NULL OR e.estado = :estado)
              AND (:desde IS NULL OR e.fin >= :desde)
              AND (:hasta IS NULL OR e.inicio <= :hasta)
              AND (:titulo IS NULL OR LOWER(e.titulo) LIKE CONCAT('%', LOWER(:titulo), '%'))
            ORDER BY e.inicio ASC
            """)
    List<Evento> listarConFiltros(@Param("estado") EventoEstado estado,
                                 @Param("desde") LocalDateTime desde,
                                 @Param("hasta") LocalDateTime hasta,
                                 @Param("titulo") String titulo);
}
