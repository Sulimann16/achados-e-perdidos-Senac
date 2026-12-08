package br.com.senac.achadosperdidos;

import br.com.senac.achadosperdidos.dto.ReturnRequestInput;
import br.com.senac.achadosperdidos.dto.ReturnRequestResponse;
import br.com.senac.achadosperdidos.model.Item;
import br.com.senac.achadosperdidos.service.ItemService;
import br.com.senac.achadosperdidos.service.ReturnRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties =
    "spring.datasource.url=jdbc:sqlite:target/test-achados.db?foreign_keys=on")
class ReturnFlowTests {

    @Autowired
    ItemService itemService;

    @Autowired
    ReturnRequestService requestService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM return_requests");
        jdbcTemplate.update("DELETE FROM items");
    }

    private Item createItem() {
        Item item = new Item();
        item.setName("Garrafa");
        item.setLocation("Bloco A");
        item.setFoundDate("2026-12-08");
        return itemService.create(item);
    }

    private static ReturnRequestInput input(String name, String contact) {
        return new ReturnRequestInput(name, contact, null);
    }

    private static int statusOf(ResponseStatusException e) {
        return e.getStatusCode().value();
    }

    @Test
    void registersInterestAndCountsIt() {
        Item item = createItem();

        ReturnRequestResponse response =
            requestService.register(item.getId(), input("Maria", "maria@email.com"));

        assertNotNull(response.id());
        assertEquals(item.getId(), response.itemId());
        assertEquals("PENDING", response.status());
        assertEquals(1, requestService.count(item.getId()));
    }

    @Test
    void publicResponseDoesNotExposePersonalData() {
        String[] fields = Arrays.stream(ReturnRequestResponse.class.getRecordComponents())
            .map(RecordComponent::getName)
            .toArray(String[]::new);

        assertFalse(Arrays.asList(fields).contains("requesterName"));
        assertFalse(Arrays.asList(fields).contains("requesterContact"));
        assertFalse(Arrays.asList(fields).contains("message"));
    }

    @Test
    void rejectsRequestWithoutContact() {
        Item item = createItem();

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> requestService.register(item.getId(), input("Maria", " ")));

        assertEquals(400, statusOf(e));
    }

    @Test
    void rejectsRequestForUnknownItem() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> requestService.register(999L, input("Maria", "maria@email.com")));

        assertEquals(404, statusOf(e));
    }

    @Test
    void statusFollowsTheReturnFlow() {
        Item item = createItem();
        assertEquals("FOUND", item.getStatus());

        assertEquals("AWAITING_PICKUP",
            itemService.updateStatus(item.getId(), "AWAITING_PICKUP").getStatus());
        assertEquals("RETURNED",
            itemService.updateStatus(item.getId(), "RETURNED").getStatus());
        assertEquals("RETURNED", itemService.findById(item.getId()).getStatus());
    }

    @Test
    void rejectsInvalidTransition() {
        Item item = createItem();

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> itemService.updateStatus(item.getId(), "RETURNED"));

        assertEquals(409, statusOf(e));
    }

    @Test
    void rejectsUnknownStatusValue() {
        Item item = createItem();

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> itemService.updateStatus(item.getId(), "xyz"));

        assertEquals(400, statusOf(e));
    }

    @Test
    void rejectsInterestInAlreadyReturnedItem() {
        Item item = createItem();
        itemService.updateStatus(item.getId(), "AWAITING_PICKUP");
        itemService.updateStatus(item.getId(), "RETURNED");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> requestService.register(item.getId(), input("Maria", "maria@email.com")));

        assertEquals(409, statusOf(e));
    }
}