package JMR.SDD.TicketMaster.ticket.controller;

import java.util.List;

import JMR.SDD.TicketMaster.ticket.controller.DTOs.CompraTicketDTORequest;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.MensajeTicketResponse;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.TicketDTORequest;
import JMR.SDD.TicketMaster.ticket.controller.DTOs.TicketDTOResponse;
import JMR.SDD.TicketMaster.ticket.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets")
@Validated
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketDTOResponse> crear(@Valid @RequestBody TicketDTORequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.crear(request));
    }

    @PostMapping("/lote/{cantidad}")
    public ResponseEntity<List<TicketDTOResponse>> crearLote(
            @PathVariable @Positive int cantidad,
            @Valid @RequestBody TicketDTORequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.crearLote(cantidad, request));
    }

    @GetMapping
    public ResponseEntity<List<TicketDTOResponse>> listar() {
        return ResponseEntity.ok(ticketService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDTOResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.buscarPorId(id));
    }

    @GetMapping("/poseedor")
    public ResponseEntity<List<TicketDTOResponse>> buscarPorPoseedor(
            @RequestParam String nombre) {
        return ResponseEntity.ok(ticketService.buscarPorPoseedor(nombre));
    }

    @GetMapping("/evento/{eventoId}")
    public ResponseEntity<List<TicketDTOResponse>> listarComprablesPorEvento(
            @PathVariable Long eventoId) {
        return ResponseEntity.ok(ticketService.listarComprablesPorEvento(eventoId));
    }

    @GetMapping("/eliminados")
    public ResponseEntity<List<TicketDTOResponse>> listarEliminados() {
        return ResponseEntity.ok(ticketService.listarEliminados());
    }

    @GetMapping("/clase/{clase}")
    public ResponseEntity<List<TicketDTOResponse>> listarPorClase(@PathVariable String clase) {
        return ResponseEntity.ok(ticketService.listarPorClase(clase));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MensajeTicketResponse> darDeBaja(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.darDeBaja(id));
    }

    @PostMapping("/usar/{id}")
    public ResponseEntity<MensajeTicketResponse> usar(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.usar(id));
    }

    @PostMapping("/comprar/{id}")
    public ResponseEntity<MensajeTicketResponse> comprar(
            @PathVariable Long id,
            @Valid @RequestBody CompraTicketDTORequest request) {
        return ResponseEntity.ok(ticketService.comprar(id, request));
    }
}
