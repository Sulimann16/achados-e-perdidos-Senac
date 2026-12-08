package br.com.senac.achadosperdidos.service;

import br.com.senac.achadosperdidos.model.LostItem;
import br.com.senac.achadosperdidos.repository.LostItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class LostItemService {

    private final LostItemRepository lostItemRepository;

    public LostItemService(LostItemRepository lostItemRepository) {
        this.lostItemRepository = lostItemRepository;
    }

    public LostItem create(LostItem item) {
        requireText(item.getName(), "O nome do objeto é obrigatório.");
        requireText(item.getLocation(), "O local da perda é obrigatório.");
        requireText(item.getLostDate(), "A data da perda é obrigatória.");

        try {
            LocalDate.parse(item.getLostDate().trim());
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A data deve estar no formato AAAA-MM-DD."
            );
        }

        item.setName(item.getName().trim());
        item.setLocation(item.getLocation().trim());
        item.setLostDate(item.getLostDate().trim());

        // Todo relato novo começa como perdido, independentemente do que o cliente enviar.
        item.setStatus("LOST");
        return lostItemRepository.save(item);
    }

    public LostItem findById(Long id) {
        return lostItemRepository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Relato não encontrado.")
        );
    }

    public List<LostItem> findAll(
            String search, String location, String status,
            String type, String color) {

        return lostItemRepository.findAll(
            blankToNull(search),
            blankToNull(location),
            blankToNull(status),
            blankToNull(type),
            blankToNull(color)
        );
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