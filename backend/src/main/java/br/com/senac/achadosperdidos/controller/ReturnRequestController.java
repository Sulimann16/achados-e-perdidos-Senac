package br.com.senac.achadosperdidos.controller;

import br.com.senac.achadosperdidos.dto.ReturnRequestInput;
import br.com.senac.achadosperdidos.dto.ReturnRequestResponse;
import br.com.senac.achadosperdidos.service.ReturnRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/items/{itemId}/requests")
public class ReturnRequestController {

    private final ReturnRequestService service;

    public ReturnRequestController(ReturnRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReturnRequestResponse create(
            @PathVariable Long itemId,
            @RequestBody ReturnRequestInput input) {
        return service.register(itemId, input);
    }

    @GetMapping("/count")
    public Map<String, Long> count(@PathVariable Long itemId) {
        return Map.of("count", service.count(itemId));
    }
}