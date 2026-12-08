package br.com.senac.achadosperdidos.controller;

import br.com.senac.achadosperdidos.model.LostItem;
import br.com.senac.achadosperdidos.service.LostItemService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lost-items")
public class LostItemController {

    private final LostItemService lostItemService;

    public LostItemController(LostItemService lostItemService) {
        this.lostItemService = lostItemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LostItem create(@RequestBody LostItem item) {
        return lostItemService.create(item);
    }

    @GetMapping("/{id}")
    public LostItem findById(@PathVariable Long id) {
        return lostItemService.findById(id);
    }

    @GetMapping
    public List<LostItem> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String color) {

        return lostItemService.findAll(search, location, status, type, color);
    }
}