package JMR.SDD.TicketMaster.evento.service;

import JMR.SDD.TicketMaster.evento.controller.DTOs.EventoDTORequest;
import JMR.SDD.TicketMaster.evento.controller.DTOs.EventoDTOResponse;
import org.springframework.stereotype.Component;

import JMR.SDD.TicketMaster.evento.entity.Evento;
import JMR.SDD.TicketMaster.evento.entity.EventoEstado;

@Component
public class EventoDTOMapper {

    public Evento toDomain(EventoDTORequest request) {
        Evento evento = new Evento();
        evento.setTitulo(request.titulo());
        evento.setDescripcion(request.descripcion());
        evento.setInicio(request.inicio());
        evento.setFin(request.fin());
        evento.setUbicacion(request.ubicacion());
        evento.setAforo(request.aforo());
        evento.setRegistrador(request.registrador());
        evento.setEstado(EventoEstado.BORRADOR);
        return evento;
    }

    public EventoDTOResponse toResponse(Evento evento) {
        return new EventoDTOResponse(
                evento.getId(),
                evento.getTitulo(),
                evento.getDescripcion(),
                evento.getInicio(),
                evento.getFin(),
                evento.getUbicacion(),
                evento.getAforo(),
                evento.getRegistrador(),
                estadoTexto(evento.getEstado()));
    }

    private String estadoTexto(EventoEstado estado) {
        return switch (estado) {
            case BORRADOR -> "Borrador";
            case PUBLICADO -> "Publicado";
            case FINALIZADO -> "Finalizado";
            case CANCELADO -> "Cancelado";
        };
    }
}
