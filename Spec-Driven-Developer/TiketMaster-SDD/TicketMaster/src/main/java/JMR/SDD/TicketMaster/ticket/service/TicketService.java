package JMR.SDD.TicketMaster.ticket.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import JMR.SDD.TicketMaster.evento.entity.Evento;
import JMR.SDD.TicketMaster.evento.entity.EventoEstado;
import JMR.SDD.TicketMaster.evento.entity.EventoRepository;
import JMR.SDD.TicketMaster.evento.exception.EventoNotFoundException;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.CompraTicketDTORequest;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.MensajeTicketResponse;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.TicketDTORequest;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.TicketDTOResponse;
import JMR.SDD.TicketMaster.ticket.entity.Ticket;
import JMR.SDD.TicketMaster.ticket.entity.TicketRepository;
import JMR.SDD.TicketMaster.ticket.entity.TicketStatus;
import JMR.SDD.TicketMaster.ticket.entity.TicketType;
import JMR.SDD.TicketMaster.ticket.exception.TicketBusinessException;
import JMR.SDD.TicketMaster.ticket.exception.TicketNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private static final String MENSAJE_TICKET_COMPRADO = "Ticket comprado";
    private static final String MENSAJE_TICKET_USADO = "Ticket usado";
    private static final String MENSAJE_TICKET_YA_USADO = "El ticket ya estaba usado";
    private static final String MENSAJE_TICKET_ELIMINADO = "Ticket eliminado";
    private static final String MENSAJE_TICKET_YA_ELIMINADO = "El ticket ya estaba eliminado";

    private final TicketRepository ticketRepository;
    private final EventoRepository eventoRepository;
    private final TicketDTOMapper ticketDTOMapper;

    public TicketService(TicketRepository ticketRepository,
                         EventoRepository eventoRepository,
                         TicketDTOMapper ticketDTOMapper) {
        this.ticketRepository = ticketRepository;
        this.eventoRepository = eventoRepository;
        this.ticketDTOMapper = ticketDTOMapper;
    }

    @Transactional
    public TicketDTOResponse crear(TicketDTORequest request) {
        LocalDateTime ahora = LocalDateTime.now();
        TicketType type = TicketType.fromString(request.clase());
        Evento evento = buscarEventoParaAlta(request.eventoId());
        TicketStatus status = estadoInicial(evento);

        long ocupados = ticketRepository.countByEventId(evento.getId());
        if (ocupados >= evento.getAforo()) {
            throw new TicketBusinessException("No hay cupo disponible para el evento");
        }

        Ticket ticket = ticketDTOMapper.toDomain(request, evento, type, status, ahora);
        return ticketDTOMapper.toResponse(ticketRepository.save(ticket));
    }

    @Transactional
    public List<TicketDTOResponse> crearLote(int cantidad, TicketDTORequest request) {
        if (cantidad <= 0) {
            throw new TicketBusinessException("La cantidad debe ser mayor que 0");
        }

        LocalDateTime ahora = LocalDateTime.now();
        TicketType type = TicketType.fromString(request.clase());
        Evento evento = buscarEventoParaAlta(request.eventoId());
        TicketStatus status = estadoInicial(evento);

        long ocupados = ticketRepository.countByEventId(evento.getId());
        long cuposDisponibles = evento.getAforo() - ocupados;
        if (cantidad > cuposDisponibles) {
            throw new TicketBusinessException(
                    "Cupo insuficiente. Cupos disponibles: " + cuposDisponibles);
        }

        List<Ticket> tickets = new ArrayList<>(cantidad);
        for (int i = 0; i < cantidad; i++) {
            tickets.add(ticketDTOMapper.toDomain(request, evento, type, status, ahora));
        }
        return ticketRepository.saveAll(tickets).stream()
                .map(ticketDTOMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketDTOResponse> listarTodos() {
        return ticketRepository.listarNoEliminados(TicketStatus.ELIMINADO).stream()
                .map(ticketDTOMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketDTOResponse buscarPorId(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .filter(encontrado -> encontrado.getStatus() != TicketStatus.ELIMINADO)
                .orElseThrow(() -> new TicketNotFoundException("Ticket no encontrado con id " + id));
        return ticketDTOMapper.toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketDTOResponse> buscarPorPoseedor(String nombre) {
        String holder = nombre == null ? "" : nombre.trim();
        if (holder.isEmpty()) {
            throw new TicketBusinessException("El nombre del poseedor es obligatorio");
        }
        return ticketRepository.buscarPorPoseedor(holder, TicketStatus.ELIMINADO).stream()
                .map(ticketDTOMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketDTOResponse> listarComprablesPorEvento(Long eventoId) {
        if (!eventoRepository.existsById(eventoId)) {
            throw new EventoNotFoundException("Evento no encontrado con id " + eventoId);
        }
        return ticketRepository
                .listarComprablesPorEvento(eventoId, TicketStatus.DISPONIBLE, EventoEstado.PUBLICADO)
                .stream()
                .map(ticketDTOMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketDTOResponse> listarEliminados() {
        return ticketRepository.findByStatusOrderByIdAsc(TicketStatus.ELIMINADO).stream()
                .map(ticketDTOMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketDTOResponse> listarPorClase(String clase) {
        TicketType type = TicketType.fromString(clase);
        return ticketRepository.listarPorClase(type, TicketStatus.ELIMINADO).stream()
                .map(ticketDTOMapper::toResponse)
                .toList();
    }

    @Transactional
    public MensajeTicketResponse darDeBaja(Long id) {
        Ticket ticket = buscarTicketParaActualizacion(id);
        if (ticket.getStatus() == TicketStatus.ELIMINADO) {
            return new MensajeTicketResponse(MENSAJE_TICKET_YA_ELIMINADO,
                    ticketDTOMapper.toResponse(ticket));
        }
        ticket.setStatus(TicketStatus.ELIMINADO);
        Ticket guardado = ticketRepository.save(ticket);
        return new MensajeTicketResponse(MENSAJE_TICKET_ELIMINADO,
                ticketDTOMapper.toResponse(guardado));
    }

    @Transactional
    public MensajeTicketResponse usar(Long id) {
        Ticket ticket = buscarTicketParaActualizacion(id);
        if (ticket.getStatus() == TicketStatus.ELIMINADO) {
            throw new TicketBusinessException("No se puede usar un ticket eliminado");
        }
        if (ticket.isUsed()) {
            return new MensajeTicketResponse(MENSAJE_TICKET_YA_USADO,
                    ticketDTOMapper.toResponse(ticket));
        }
        if (ticket.getStatus() != TicketStatus.NO_DISPONIBLE || ticket.getHolder() == null) {
            throw new TicketBusinessException("Solo se puede usar un ticket comprado");
        }

        Evento evento = buscarEvento(ticket.getEventId());
        if (evento.getEstado() != EventoEstado.PUBLICADO) {
            throw new TicketBusinessException(
                    "No se puede usar un ticket de un evento que no está publicado");
        }

        ticket.setUsed(true);
        Ticket guardado = ticketRepository.save(ticket);
        return new MensajeTicketResponse(MENSAJE_TICKET_USADO,
                ticketDTOMapper.toResponse(guardado));
    }

    @Transactional
    public MensajeTicketResponse comprar(Long id, CompraTicketDTORequest request) {
        Ticket ticket = buscarTicketParaActualizacion(id);
        if (ticket.getStatus() == TicketStatus.ELIMINADO) {
            throw new TicketBusinessException("No se puede comprar un ticket eliminado");
        }
        if (ticket.getHolder() != null) {
            throw new TicketBusinessException("El ticket ya tiene poseedor");
        }
        if (ticket.getStatus() != TicketStatus.DISPONIBLE) {
            throw new TicketBusinessException("Solo se puede comprar un ticket disponible");
        }

        Evento evento = buscarEvento(ticket.getEventId());
        if (evento.getEstado() != EventoEstado.PUBLICADO) {
            throw new TicketBusinessException(
                    "No se puede comprar un ticket de un evento que no está publicado");
        }

        ticket.setHolder(request.poseedor().trim());
        ticket.setStatus(TicketStatus.NO_DISPONIBLE);
        Ticket guardado = ticketRepository.save(ticket);
        return new MensajeTicketResponse(MENSAJE_TICKET_COMPRADO,
                ticketDTOMapper.toResponse(guardado));
    }

    private Evento buscarEventoParaAlta(Long eventoId) {
        Evento evento = eventoRepository.findByIdForUpdate(eventoId)
                .orElseThrow(() -> new EventoNotFoundException(
                        "Evento no encontrado con id " + eventoId));
        if (evento.getEstado() == EventoEstado.FINALIZADO) {
            throw new TicketBusinessException(
                    "No se pueden crear tickets para un evento finalizado");
        }
        if (evento.getEstado() == EventoEstado.CANCELADO) {
            throw new TicketBusinessException(
                    "No se pueden crear tickets para un evento cancelado");
        }
        return evento;
    }

    private TicketStatus estadoInicial(Evento evento) {
        return evento.getEstado() == EventoEstado.BORRADOR
                ? TicketStatus.BORRADOR
                : TicketStatus.DISPONIBLE;
    }

    private Ticket buscarTicketParaActualizacion(Long id) {
        return ticketRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new TicketNotFoundException("Ticket no encontrado con id " + id));
    }

    private Evento buscarEvento(Long eventoId) {
        return eventoRepository.findById(eventoId)
                .orElseThrow(() -> new EventoNotFoundException(
                        "Evento no encontrado con id " + eventoId));
    }
}
