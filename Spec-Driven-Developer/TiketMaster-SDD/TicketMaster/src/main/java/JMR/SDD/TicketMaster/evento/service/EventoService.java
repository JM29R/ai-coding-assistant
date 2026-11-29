package JMR.SDD.TicketMaster.evento.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import JMR.SDD.TicketMaster.evento.controller.DTOs.EventoDTORequest;
import JMR.SDD.TicketMaster.evento.controller.DTOs.EventoDTOResponse;
import JMR.SDD.TicketMaster.evento.controller.DTOs.MensajeEventoResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import JMR.SDD.TicketMaster.evento.entity.Evento;
import JMR.SDD.TicketMaster.evento.entity.EventoEstado;
import JMR.SDD.TicketMaster.evento.entity.EventoRepository;
import JMR.SDD.TicketMaster.evento.exception.EventoBusinessException;
import JMR.SDD.TicketMaster.evento.exception.EventoNotFoundException;
import JMR.SDD.TicketMaster.ticket.entity.TicketRepository;
import JMR.SDD.TicketMaster.ticket.entity.TicketStatus;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventoService {

    private static final String MENSAJE_FINALIZADO = "Evento finalizado";
    private static final String MENSAJE_YA_FINALIZADO = "El evento ya estaba finalizado";
    private static final String MENSAJE_CANCELADO = "Evento cancelado";
    private static final String MENSAJE_YA_CANCELADO = "El evento ya estaba cancelado";

    private final EventoRepository eventoRepository;
    private final EventoDTOMapper eventoDTOMapper;
    private final TicketRepository ticketRepository;

    public EventoService(EventoRepository eventoRepository, EventoDTOMapper eventoDTOMapper,
                         TicketRepository ticketRepository) {
        this.eventoRepository = eventoRepository;
        this.eventoDTOMapper = eventoDTOMapper;
        this.ticketRepository = ticketRepository;
    }

    public EventoDTOResponse crear(EventoDTORequest request) {
        LocalDateTime ahora = LocalDateTime.now();
        if (!request.fin().isAfter(request.inicio())) {
            throw new EventoBusinessException("La fecha de fin debe ser posterior a la fecha de inicio");
        }
        if (request.inicio().isBefore(ahora)) {
            throw new EventoBusinessException("La fecha de inicio no puede estar en el pasado");
        }
        Evento guardado = eventoRepository.save(eventoDTOMapper.toDomain(request));
        return eventoDTOMapper.toResponse(guardado);
    }

    @Transactional
    public EventoDTOResponse publicar(Long id) {
        LocalDateTime ahora = LocalDateTime.now();
        Evento evento = buscarEntidadParaActualizacion(id);
        if (evento.getEstado() != EventoEstado.BORRADOR) {
            throw new EventoBusinessException("Solo se puede publicar un evento en estado Borrador");
        }
        if (evento.getInicio().isBefore(ahora)) {
            throw new EventoBusinessException("No se puede publicar un evento cuyo inicio ya pasó");
        }
        evento.setEstado(EventoEstado.PUBLICADO);
        Evento guardado = eventoRepository.save(evento);
        ticketRepository.actualizarEstadoDeTickets(id, TicketStatus.BORRADOR, TicketStatus.DISPONIBLE);
        return eventoDTOMapper.toResponse(guardado);
    }

    @Transactional
    public MensajeEventoResponse finalizar(Long id) {
        Evento evento = buscarEntidadParaActualizacion(id);
        if (evento.getEstado() == EventoEstado.FINALIZADO) {
            return new MensajeEventoResponse(MENSAJE_YA_FINALIZADO, eventoDTOMapper.toResponse(evento));
        }
        if (evento.getEstado() == EventoEstado.CANCELADO) {
            throw new EventoBusinessException("No se puede finalizar un evento cancelado");
        }
        evento.setEstado(EventoEstado.FINALIZADO);
        Evento guardado = eventoRepository.save(evento);
        ticketRepository.finalizarTicketsDeEvento(id, TicketStatus.FINALIZADO, TicketStatus.ELIMINADO);
        return new MensajeEventoResponse(MENSAJE_FINALIZADO, eventoDTOMapper.toResponse(guardado));
    }

    @Transactional
    public MensajeEventoResponse cancelar(Long id) {
        Evento evento = buscarEntidadParaActualizacion(id);
        if (evento.getEstado() == EventoEstado.CANCELADO) {
            return new MensajeEventoResponse(MENSAJE_YA_CANCELADO, eventoDTOMapper.toResponse(evento));
        }
        if (evento.getEstado() == EventoEstado.FINALIZADO) {
            throw new EventoBusinessException("No se puede cancelar un evento finalizado");
        }
        evento.setEstado(EventoEstado.CANCELADO);
        Evento guardado = eventoRepository.save(evento);
        return new MensajeEventoResponse(MENSAJE_CANCELADO, eventoDTOMapper.toResponse(guardado));
    }

    public List<EventoDTOResponse> listar(String estado, LocalDateTime desde, LocalDateTime hasta, String titulo) {
        EventoEstado estadoDeclarado = normalizarEstado(estado);
        String tituloNormalizado = normalizarTitulo(titulo);
        return eventoRepository
                .listarConFiltros(estadoDeclarado, desde, hasta, tituloNormalizado)
                .stream()
                .map(eventoDTOMapper::toResponse)
                .toList();
    }

    public EventoDTOResponse buscarPorId(Long id) {
        return eventoDTOMapper.toResponse(buscarEntidad(id));
    }

    private Evento buscarEntidad(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new EventoNotFoundException("Evento no encontrado con id " + id));
    }

    private Evento buscarEntidadParaActualizacion(Long id) {
        return eventoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new EventoNotFoundException("Evento no encontrado con id " + id));
    }

    private String normalizarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return null;
        }
        return titulo.trim();
    }

    private EventoEstado normalizarEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return null;
        }
        String clave = estado.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s_-]+", "");
        return switch (clave) {
            case "BORRADOR" -> EventoEstado.BORRADOR;
            case "PUBLICADO" -> EventoEstado.PUBLICADO;
            case "FINALIZADO" -> EventoEstado.FINALIZADO;
            case "CANCELADO" -> EventoEstado.CANCELADO;
            default -> throw new EventoBusinessException(
                    "Estado inválido: '" + estado
                            + "'. Valores permitidos: Borrador, Publicado, Finalizado, Cancelado");
        };
    }

    public @Nullable List<EventoDTOResponse> listAll() {
        return eventoRepository.findAll()
                .stream()
                .map(eventoDTOMapper::toResponse)
                .toList();
    }
}
