package com.substring.helpdesk.help_desk_backend.repositories;

import com.substring.helpdesk.help_desk_backend.entity.Enums.Priority;
import com.substring.helpdesk.help_desk_backend.entity.Enums.Status;
import com.substring.helpdesk.help_desk_backend.entity.Ticket;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TicketRepositoryTest {

    @Autowired
    private TicketRepository ticketRepository;

    @Test
    void saveTicket_persistsToDatabase() {
        Ticket ticket = Ticket.builder()
                .summary("Cannot reset password")
                .priority(Priority.HIGH)
                .category("Auth")
                .description("User cannot reset password via email link")
                .email("unique@example.com")
                .status(Status.OPEN)
                .build();

        Ticket saved = ticketRepository.save(ticket);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("unique@example.com");
        assertThat(saved.getCreatedOn()).isNotNull();
        assertThat(saved.getUpdatedOn()).isNotNull();
    }

    @Test
    void findById_returnsSavedTicket() {
        Ticket ticket = Ticket.builder()
                .summary("Bug report")
                .priority(Priority.MEDIUM)
                .email("findbyid@test.com")
                .status(Status.OPEN)
                .build();
        Ticket saved = ticketRepository.save(ticket);

        var found = ticketRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getSummary()).isEqualTo("Bug report");
        assertThat(found.get().getEmail()).isEqualTo("findbyid@test.com");
    }

    @Test
    void findByEmail_returnsSavedTicket() {
        Ticket ticket = Ticket.builder()
                .summary("Billing issue")
                .priority(Priority.LOW)
                .email("billing@customer.com")
                .status(Status.OPEN)
                .build();
        ticketRepository.save(ticket);

        var found = ticketRepository.findByEmail("billing@customer.com");

        assertThat(found).isPresent();
        assertThat(found.get().getSummary()).isEqualTo("Billing issue");
    }

    @Test
    void findAll_returnsAllSavedTickets() {
        ticketRepository.save(Ticket.builder().summary("A").email("a@a.com").priority(Priority.LOW).status(Status.OPEN).build());
        ticketRepository.save(Ticket.builder().summary("B").email("b@b.com").priority(Priority.MEDIUM).status(Status.OPEN).build());

        var all = ticketRepository.findAll();

        assertThat(all).hasSize(2);
    }
}
