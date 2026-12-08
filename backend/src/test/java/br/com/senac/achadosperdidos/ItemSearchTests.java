package br.com.senac.achadosperdidos;

import br.com.senac.achadosperdidos.model.Item;
import br.com.senac.achadosperdidos.service.ItemService;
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
class ItemSearchTests {

    @Autowired
    ItemService itemService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetDatabase() {
        jdbcTemplate.update("DELETE FROM return_requests");
        jdbcTemplate.update("DELETE FROM items");

        create("Garrafa", "Garrafa azul de metal", "garrafa", "azul", "Bloco A - Cantina");
        create("Mochila", "Mochila preta com chaveiro", "mochila", "preta", "Biblioteca");
        create("Casaco", "Casaco azul com capuz", "roupa", "azul", "Bloco A - Corredor");
    }

    private Item create(String name, String description, String type,
                        String color, String location) {
        Item item = new Item();
        item.setName(name);
        item.setDescription(description);
        item.setType(type);
        item.setColor(color);
        item.setLocation(location);
        item.setFoundDate("2026-12-08");
        return itemService.create(item);
    }

    private static List<String> names(List<Item> items) {
        return items.stream().map(Item::getName).toList();
    }

    @Test
    void listsAllItemsNewestFirst() {
        List<Item> all = itemService.findAll(null, null, null, null, null);

        assertEquals(List.of("Casaco", "Mochila", "Garrafa"), names(all));
    }

    @Test
    void searchMatchesNameOrDescriptionIgnoringCase() {
        assertEquals(List.of("Garrafa"),
            names(itemService.findAll("METAL", null, null, null, null)));
        assertEquals(List.of("Mochila"),
            names(itemService.findAll("chaveiro", null, null, null, null)));
        assertEquals(List.of("Mochila"),
            names(itemService.findAll("mochila", null, null, null, null)));
    }

    @Test
    void filtersByType() {
        assertEquals(List.of("Casaco"),
            names(itemService.findAll(null, null, null, "ROUPA", null)));
    }

    @Test
    void filtersByColor() {
        assertEquals(List.of("Casaco", "Garrafa"),
            names(itemService.findAll(null, null, null, null, "azul")));
    }

    @Test
    void filtersByLocationPartially() {
        assertEquals(List.of("Casaco", "Garrafa"),
            names(itemService.findAll(null, "bloco a", null, null, null)));
        assertEquals(List.of("Mochila"),
            names(itemService.findAll(null, "biblioteca", null, null, null)));
    }

    @Test
    void combinesFilters() {
        assertEquals(List.of("Garrafa"),
            names(itemService.findAll(null, "cantina", null, null, "azul")));
        assertEquals(List.of("Casaco"),
            names(itemService.findAll("azul", null, null, "roupa", null)));
    }

    @Test
    void blankFiltersAreIgnored() {
        List<Item> all = itemService.findAll("", "  ", "", "", "");

        assertEquals(3, all.size());
    }

    @Test
    void noMatchReturnsEmptyList() {
        assertTrue(itemService.findAll("bicicleta", null, null, null, null).isEmpty());
    }

    @Test
    void filtersByStatus() {
        Long mochilaId = itemService.findAll("Mochila", null, null, null, null)
            .get(0).getId();
        itemService.updateStatus(mochilaId, "AWAITING_PICKUP");

        assertEquals(List.of("Mochila"),
            names(itemService.findAll(null, null, "awaiting_pickup", null, null)));
        assertEquals(2,
            itemService.findAll(null, null, "FOUND", null, null).size());
    }

    @Test
    void findByIdReturnsTheItemDetails() {
        Long id = itemService.findAll("Garrafa", null, null, null, null)
            .get(0).getId();

        Item item = itemService.findById(id);

        assertEquals("Garrafa", item.getName());
        assertEquals("Garrafa azul de metal", item.getDescription());
        assertEquals("Bloco A - Cantina", item.getLocation());
        assertEquals("FOUND", item.getStatus());
    }

    @Test
    void findByIdOfUnknownItemReturns404() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> itemService.findById(999999L));

        assertEquals(404, e.getStatusCode().value());
    }
}