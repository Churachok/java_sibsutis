package ru.sibsutis.repair.infrastructure.web;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.sibsutis.repair.application.InvalidRequestException;
import ru.sibsutis.repair.application.TicketService;
import ru.sibsutis.repair.domain.Priority;
import ru.sibsutis.repair.domain.Ticket;
import ru.sibsutis.repair.domain.TicketStatus;

@RestController
@RequestMapping("/tickets")
public class TicketController {
    private final TicketService service;
    private final TicketDtoMapper mapper;

    public TicketController(TicketService service, TicketDtoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<TicketDto> create(@Valid @RequestBody CreateTicketRequest request) {
        Ticket ticket = service.create(request.deviceName(), request.issueDescription(), request.priority());
        return ResponseEntity.created(URI.create("/tickets/" + ticket.id())).body(mapper.toDto(ticket));
    }

    @GetMapping("/{id}")
    public TicketDto findById(@PathVariable long id) {
        return mapper.toDto(service.findById(id));
    }

    @GetMapping
    public List<TicketDto> findAll(@RequestParam(required = false) String status,
                                   @RequestParam(required = false) String priority,
                                   @RequestParam(defaultValue = "false") boolean overdue) {
        TicketStatus statusFilter = parseFilter(status, TicketStatus.class, "status");
        Priority priorityFilter = parseFilter(priority, Priority.class, "priority");
        return service.findAll(statusFilter, priorityFilter, overdue).stream().map(mapper::toDto).toList();
    }

    @PatchMapping("/{id}/status")
    public TicketDto changeStatus(@PathVariable long id, @Valid @RequestBody ChangeStatusRequest request) {
        return mapper.toDto(service.changeStatus(id, request.status(), request.technicianId(), request.resolution()));
    }

    private <T extends Enum<T>> T parseFilter(String value, Class<T> type, String field) {
        if (value == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Unknown " + field + ": " + value);
        }
    }
}
