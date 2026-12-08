package br.com.senac.achadosperdidos.controller;

import br.com.senac.achadosperdidos.model.LostItem;
import br.com.senac.achadosperdidos.repository.LostItemRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lost-items")
public class LostItemController {

    private final LostItemRepository lostItemRepository;

    public LostItemController(LostItemRepository lostItemRepository) {
        this.lostItemRepository = lostItemRepository;
    }

    @PostMapping
public LostItem create(@RequestBody LostItem item) {

    if (item.getName() == null || item.getName().isBlank()) {
        throw new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.BAD_REQUEST,
            "O nome do objeto é obrigatório."
        );
    }

    if (item.getLocation() == null || item.getLocation().isBlank()) {
        throw new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.BAD_REQUEST,
            "O local da perda é obrigatório."
        );
    }

    if (item.getLostDate() == null || item.getLostDate().isBlank()) {
        throw new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.BAD_REQUEST,
            "A data da perda é obrigatória."
        );
    }

    if (item.getStatus() == null || item.getStatus().isBlank()) {
        item.setStatus("LOST");
    }

    return lostItemRepository.save(item);
}

    
@GetMapping
public List<LostItem> findAll(
    @RequestParam(required = false) String search,
    @RequestParam(required = false) String location,
    @RequestParam(required = false) String status,
    @RequestParam(required = false) String type,
    @RequestParam(required = false) String color) {

    return lostItemRepository.findAll(
        search, location, status, type, color
    );
}

}