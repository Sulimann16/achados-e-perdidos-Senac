
package br.com.senac.achadosperdidos.controller;

import br.com.senac.achadosperdidos.service.OllamaService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final OllamaService ollamaService;

    public AiController(OllamaService ollamaService) {
        this.ollamaService = ollamaService;
    }

    @PostMapping(
    value = "/description",
    produces = MediaType.APPLICATION_JSON_VALUE
)
public ResponseEntity<Map<String, String>> generateDescription(
        @RequestBody Map<String, String> request) {

    String prompt = request.get("prompt");

    String description =
            ollamaService.generateDescription(prompt);

    return ResponseEntity.ok()
        .contentType(
            new MediaType("application", "json",
                java.nio.charset.StandardCharsets.UTF_8)
        )
        .body(Map.of("description", description));
}
}
