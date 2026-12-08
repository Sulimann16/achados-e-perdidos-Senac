package br.com.senac.achadosperdidos.controller;

import br.com.senac.achadosperdidos.dto.StatusUpdateRequest;
import br.com.senac.achadosperdidos.model.Item;
import br.com.senac.achadosperdidos.service.ItemService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Item create(@RequestBody Item item) {
        return itemService.create(item);
    }

    @GetMapping("/{id}")
    public Item findById(@PathVariable Long id) {
        return itemService.findById(id);
    }

    @PatchMapping("/{id}/status")
    public Item updateStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request) {
        return itemService.updateStatus(id, request.status());
    }

    @GetMapping
    public List<Item> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String color) {

        return itemService.findAll(search, location, status, type, color);
    }
}