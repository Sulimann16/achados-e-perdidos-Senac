package br.com.senac.achadosperdidos.service;

import br.com.senac.achadosperdidos.dto.ReturnRequestInput;
import br.com.senac.achadosperdidos.dto.ReturnRequestResponse;
import br.com.senac.achadosperdidos.model.Item;
import br.com.senac.achadosperdidos.model.ItemStatus;
import br.com.senac.achadosperdidos.repository.ReturnRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReturnRequestService {

    private final ReturnRequestRepository repository;
    private final ItemService itemService;

    public ReturnRequestService(
            ReturnRequestRepository repository, ItemService itemService) {
        this.repository = repository;
        this.itemService = itemService;
    }

    public ReturnRequestResponse register(Long itemId, ReturnRequestInput input) {
        String name = requireText(input.requesterName(), "O nome é obrigatório.", 100);
        String contact = requireText(input.requesterContact(), "O contato é obrigatório.", 100);

        String message = null;
        if (input.message() != null && !input.message().isBlank()) {
            message = input.message().trim();
            if (message.length() > 500) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A mensagem deve ter no máximo 500 caracteres."
                );
            }
        }

        Item item = itemService.findById(itemId); // 404 se não existir

        if (ItemStatus.RETURNED.name().equals(item.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este item já foi devolvido."
            );
        }

        return repository.save(itemId, name, contact, message);
    }

    public long count(Long itemId) {
        itemService.findById(itemId); // 404 se não existir
        return repository.countByItemId(itemId);
    }

    private static String requireText(String value, String message, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Máximo de " + maxLength + " caracteres."
            );
        }
        return trimmed;
    }
}