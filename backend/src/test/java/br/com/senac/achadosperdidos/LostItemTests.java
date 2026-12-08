package br.com.senac.achadosperdidos;

import br.com.senac.achadosperdidos.model.LostItem;
import br.com.senac.achadosperdidos.service.LostItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties =
    "spring.datasource.url=jdbc:sqlite:target/test-achados.db?foreign_keys=on")
class LostItemTests {

    @Autowired
    LostItemService lostItemService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetDatabase() {
        jdbcTemplate.update("DELETE FROM lost_items");
    }

    private LostItem lost(String name, String description, String type,
                          String color, String location, String date) {
        LostItem item = new LostItem();
        item.setName(name);
        item.setDescription(description);
        item.setType(type);
        item.setColor(color);
        item.setLocation(location);
        item.setLostDate(date);
        return item;
    }

    private LostItem validItem() {
        return lost("Garrafa", "Garrafa azul de metal", "garrafa",
            "azul", "Bloco A", "2026-12-08");
    }

    private static List<String> names(List<LostItem> items) {
        return items.stream().map(LostItem::getName).toList();
    }

    private static int statusOf(ResponseStatusException e) {
        return e.getStatusCode().value();
    }

    @Test
    void registersLostItemAndPersistsIt() {
        LostItem saved = lostItemService.create(validItem());

        assertNotNull(saved.getId());
        assertEquals("LOST", saved.getStatus());

        LostItem fromDatabase = lostItemService.findById(saved.getId());
        assertEquals("Garrafa", fromDatabase.getName());
        assertEquals("Bloco A", fromDatabase.getLocation());
        assertEquals("2026-12-08", fromDatabase.getLostDate());
        assertEquals("azul", fromDatabase.getColor());
    }

    @Test
    void ignoresStatusSentByTheClient() {
        LostItem item = validItem();
        item.setStatus("RETURNED");

        assertEquals("LOST", lostItemService.create(item).getStatus());
    }

    @Test
    void trimsNameAndLocation() {
        LostItem item = validItem();
        item.setName("  Garrafa  ");
        item.setLocation(" Bloco A ");

        LostItem saved = lostItemService.create(item);

        assertEquals("Garrafa", saved.getName());
        assertEquals("Bloco A", saved.getLocation());
    }

    @Test
    void rejectsMissingName() {
        LostItem item = validItem();
        item.setName(" ");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> lostItemService.create(item));

        assertEquals(400, statusOf(e));
    }

    @Test
    void rejectsMissingLocation() {
        LostItem item = validItem();
        item.setLocation(null);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> lostItemService.create(item));

        assertEquals(400, statusOf(e));
    }

    @Test
    void rejectsMissingDate() {
        LostItem item = validItem();
        item.setLostDate("");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> lostItemService.create(item));

        assertEquals(400, statusOf(e));
    }

    @Test
    void rejectsInvalidDateFormat() {
        LostItem item = validItem();
        item.setLostDate("08/12/2026");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> lostItemService.create(item));

        assertEquals(400, statusOf(e));
    }

    @Test
    void rejectsImpossibleDate() {
        LostItem item = validItem();
        item.setLostDate("2026-02-30");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> lostItemService.create(item));

        assertEquals(400, statusOf(e));
    }

    @Test
    void listsNewestFirstAndFilters() {
        lostItemService.create(lost("Garrafa", "Garrafa azul", "garrafa",
            "azul", "Bloco A - Cantina", "2026-12-01"));
        lostItemService.create(lost("Mochila", "Mochila preta com chaveiro", "mochila",
            "preta", "Biblioteca", "2026-12-02"));
        lostItemService.create(lost("Casaco", "Casaco azul", "roupa",
            "azul", "Bloco A - Corredor", "2026-12-03"));

        assertEquals(List.of("Casaco", "Mochila", "Garrafa"),
            names(lostItemService.findAll(null, null, null, null, null)));
        assertEquals(List.of("Mochila"),
            names(lostItemService.findAll("CHAVEIRO", null, null, null, null)));
        assertEquals(List.of("Casaco", "Garrafa"),
            names(lostItemService.findAll(null, null, null, null, "azul")));
        assertEquals(List.of("Casaco"),
            names(lostItemService.findAll(null, null, null, "roupa", null)));
        assertEquals(List.of("Casaco", "Garrafa"),
            names(lostItemService.findAll(null, "bloco a", null, null, null)));
        assertEquals(3,
            lostItemService.findAll("", "  ", "", "", "").size());
        assertTrue(lostItemService.findAll("bicicleta", null, null, null, null).isEmpty());
    }

    @Test
    void findByIdOfUnknownItemReturns404() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> lostItemService.findById(999999L));

        assertEquals(404, statusOf(e));
    }
}