package JMR.SDD.TicketMaster.ticket.entity;

import java.util.List;
import java.util.Optional;

import JMR.SDD.TicketMaster.evento.entity.EventoEstado;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.id = :id")
    Optional<Ticket> findByIdForUpdate(@Param("id") Long id);

    long countByEventId(Long eventId);

    @Query("""
            SELECT t FROM Ticket t, Evento e
            WHERE t.eventId = e.id
              AND t.eventId = :eventoId
              AND t.status = :disponible
              AND e.estado = :publicado
            ORDER BY t.id ASC
            """)
    List<Ticket> listarComprablesPorEvento(@Param("eventoId") Long eventoId,
                                           @Param("disponible") TicketStatus disponible,
                                           @Param("publicado") EventoEstado publicado);

    @Query("""
            SELECT t FROM Ticket t
            WHERE t.status <> :eliminado
            ORDER BY t.id ASC
            """)
    List<Ticket> listarNoEliminados(@Param("eliminado") TicketStatus eliminado);

    @Query("""
            SELECT t FROM Ticket t
            WHERE t.status <> :eliminado
              AND LOWER(t.holder) LIKE LOWER(CONCAT('%', :holder, '%'))
            ORDER BY t.id ASC
            """)
    List<Ticket> buscarPorPoseedor(@Param("holder") String holder,
                                   @Param("eliminado") TicketStatus eliminado);

    @Query("""
            SELECT t FROM Ticket t
            WHERE t.status <> :eliminado
              AND t.type = :type
            ORDER BY t.id ASC
            """)
    List<Ticket> listarPorClase(@Param("type") TicketType type,
                                @Param("eliminado") TicketStatus eliminado);

    List<Ticket> findByStatusOrderByIdAsc(TicketStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Ticket t
            SET t.status = :nuevo
            WHERE t.eventId = :eventoId
              AND t.status = :anterior
            """)
    int actualizarEstadoDeTickets(@Param("eventoId") Long eventoId,
                                  @Param("anterior") TicketStatus anterior,
                                  @Param("nuevo") TicketStatus nuevo);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Ticket t
            SET t.status = :nuevo
            WHERE t.eventId = :eventoId
              AND t.status <> :excluido
            """)
    int finalizarTicketsDeEvento(@Param("eventoId") Long eventoId,
                                 @Param("nuevo") TicketStatus nuevo,
                                 @Param("excluido") TicketStatus excluido);
}
