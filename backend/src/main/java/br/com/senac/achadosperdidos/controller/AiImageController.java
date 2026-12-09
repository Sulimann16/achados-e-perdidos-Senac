package br.com.senac.achadosperdidos.controller;

import br.com.senac.achadosperdidos.dto.ImageDescription;
import br.com.senac.achadosperdidos.service.OllamaService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/ai")
public class AiImageController {

    private final OllamaService ollamaService;

    public AiImageController(OllamaService ollamaService) {
        this.ollamaService = ollamaService;
    }

    @PostMapping(value = "/image-description",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageDescription describe(
            @RequestParam("image") MultipartFile image) throws IOException {
        return ollamaService.describeImage(image.getBytes());
    }
}