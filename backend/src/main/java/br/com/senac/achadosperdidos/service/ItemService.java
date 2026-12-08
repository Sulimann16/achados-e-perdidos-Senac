package br.com.senac.achadosperdidos.service;

import br.com.senac.achadosperdidos.model.Item;
import br.com.senac.achadosperdidos.model.ItemStatus;
import br.com.senac.achadosperdidos.repository.ItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public Item create(Item item) {
        requireText(item.getName(), "O nome do objeto é obrigatório.");
        requireText(item.getLocation(), "O local onde o objeto foi encontrado é obrigatório.");
        requireText(item.getFoundDate(), "A data em que o objeto foi encontrado é obrigatória.");

        try {
            LocalDate.parse(item.getFoundDate());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A data deve estar no formato AAAA-MM-DD."
            );
        }

        // Todo item novo começa como encontrado, independentemente do que o cliente enviar.
        item.setStatus(ItemStatus.FOUND.name());
        return itemRepository.save(item);
    }

    public Item findById(Long id) {
        return itemRepository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Item não encontrado.")
        );
    }

    public List<Item> findAll(
            String search, String location, String status,
            String type, String color) {

        return itemRepository.findAll(
            blankToNull(search),
            blankToNull(location),
            blankToNull(status),
            blankToNull(type),
            blankToNull(color)
        );
    }

        public Item updateStatus(Long id, String newStatus) {
        if (newStatus == null || newStatus.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "O status é obrigatório.");
        }

        ItemStatus next;
        try {
            next = ItemStatus.valueOf(newStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Status inválido. Use FOUND, AWAITING_PICKUP ou RETURNED."
            );
        }

        Item item = findById(id);

        ItemStatus current;
        try {
            current = ItemStatus.valueOf(item.getStatus());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "O item tem um status inválido salvo no banco."
            );
        }

        if (!current.canTransitionTo(next)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Não é possível mudar de " + current + " para " + next + "."
            );
        }

        itemRepository.updateStatus(id, next.name());
        item.setStatus(next.name());
        return item;
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
