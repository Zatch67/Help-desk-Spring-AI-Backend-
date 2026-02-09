package com.substring.helpdesk.help_desk_backend.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.substring.helpdesk.help_desk_backend.entity.Enums.Priority;
import com.substring.helpdesk.help_desk_backend.entity.Enums.Status;
import com.substring.helpdesk.help_desk_backend.entity.Ticket;
import com.substring.helpdesk.help_desk_backend.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketController.class)
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private TicketService ticketService;

    @Test
    void createTicket_returns201AndSavedTicket() throws Exception {
        Ticket input = Ticket.builder()
                .summary("Login issue")
                .priority(Priority.HIGH)
                .category("Auth")
                .description("Cannot login with new password")
                .email("user@example.com")
                .status(Status.OPEN)
                .build();
        Ticket saved = Ticket.builder()
                .id(1L)
                .summary(input.getSummary())
                .priority(input.getPriority())
                .category(input.getCategory())
                .description(input.getDescription())
                .email(input.getEmail())
                .status(input.getStatus())
                .createdOn(LocalDateTime.now())
                .updatedOn(LocalDateTime.now())
                .build();

        when(ticketService.createTicket(any(Ticket.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.summary").value("Login issue"))
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void getTicket_byId_returns200AndTicket() throws Exception {
        Ticket ticket = Ticket.builder()
                .id(1L)
                .summary("Bug")
                .email("a@b.com")
                .priority(Priority.MEDIUM)
                .status(Status.OPEN)
                .build();
        when(ticketService.getTicket(1L)).thenReturn(ticket);

        mockMvc.perform(get("/api/v1/tickets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("a@b.com"));
    }

    @Test
    void getTicket_byId_returns404WhenNotFound() throws Exception {
        when(ticketService.getTicket(999L)).thenReturn(null);

        mockMvc.perform(get("/api/v1/tickets/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTicketByEmail_returns200AndTicket() throws Exception {
        Ticket ticket = Ticket.builder()
                .id(2L)
                .email("support@test.com")
                .summary("Billing")
                .build();
        when(ticketService.getTicketByEmail("support@test.com")).thenReturn(ticket);

        mockMvc.perform(get("/api/v1/tickets/email/support@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.email").value("support@test.com"));
    }

    @Test
    void updateTicket_returns200AndUpdatedTicket() throws Exception {
        Ticket input = Ticket.builder()
                .id(1L)
                .summary("Updated summary")
                .priority(Priority.URGENT)
                .email("user@example.com")
                .status(Status.RESOLVED)
                .build();
        when(ticketService.updateTicket(any(Ticket.class))).thenReturn(input);

        mockMvc.perform(put("/api/v1/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    @Test
    void listAllTickets_returns200AndList() throws Exception {
        List<Ticket> tickets = List.of(
                Ticket.builder().id(1L).email("a@b.com").summary("One").build(),
                Ticket.builder().id(2L).email("b@c.com").summary("Two").build()
        );
        when(ticketService.listAllTickets()).thenReturn(tickets);

        mockMvc.perform(get("/api/v1/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].email").value("b@c.com"));
    }
}
