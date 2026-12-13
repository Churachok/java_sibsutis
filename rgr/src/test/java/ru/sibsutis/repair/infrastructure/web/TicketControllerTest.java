package ru.sibsutis.repair.infrastructure.web;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.sibsutis.repair.application.TechnicianNotFoundException;
import ru.sibsutis.repair.application.TicketNotFoundException;
import ru.sibsutis.repair.application.TicketService;
import ru.sibsutis.repair.domain.InvalidTransitionException;
import ru.sibsutis.repair.domain.Priority;
import ru.sibsutis.repair.domain.Ticket;
import ru.sibsutis.repair.domain.TicketStatus;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TicketController.class)
@Import(TicketDtoMapper.class)
class TicketControllerTest {
    private static final Ticket TICKET = Ticket.receive(7L, "Phone", "Broken screen", Priority.NORMAL,
            Instant.parse("2026-01-01T10:00:00Z"), Duration.ofHours(48));

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TicketService service;

    @Test
    void createsTicketWithLocation() throws Exception {
        when(service.create("Phone", "Broken screen", null)).thenReturn(TICKET);

        mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deviceName":"Phone","issueDescription":"Broken screen"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/tickets/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.priority").value("NORMAL"))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.dueAt").value("2026-01-03T10:00:00Z"));
    }

    @Test
    void changesStatus() throws Exception {
        when(service.changeStatus(7L, TicketStatus.IN_PROGRESS, 1L, null))
                .thenReturn(TICKET.changeStatus(TicketStatus.IN_PROGRESS, 1L, null));

        mvc.perform(patch("/tickets/7/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS","technicianId":1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.technicianId").value(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "{}", "{\"deviceName\":\"  \",\"issueDescription\":\"Broken screen\"}",
            "{\"deviceName\":\"Phone\",\"issueDescription\":\"Broken screen\",\"priority\":\"HIGH\"}",
            "{\"deviceName\":\"Phone\",\"issueDescription\":\"Broken screen\",\"priority\":0}"})
    void rejectsInvalidRequestBodies(String body) throws Exception {
        mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void rejectsUnknownStatusFilter() throws Exception {
        mvc.perform(get("/tickets").param("status", "DONE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void returnsNotFoundForUnknownTicket() throws Exception {
        when(service.findById(99L)).thenThrow(new TicketNotFoundException(99L));

        mvc.perform(get("/tickets/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TICKET_NOT_FOUND"));
    }

    @Test
    void returnsNotFoundForUnknownTechnician() throws Exception {
        when(service.changeStatus(7L, TicketStatus.IN_PROGRESS, 99L, null))
                .thenThrow(new TechnicianNotFoundException(99L));

        mvc.perform(patch("/tickets/7/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS","technicianId":99}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TECHNICIAN_NOT_FOUND"));
    }

    @Test
    void returnsConflictForInvalidTransition() throws Exception {
        when(service.changeStatus(7L, TicketStatus.ISSUED, null, null))
                .thenThrow(new InvalidTransitionException(TicketStatus.RECEIVED, TicketStatus.ISSUED));

        mvc.perform(patch("/tickets/7/status").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"ISSUED"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_TRANSITION"));
    }
}
