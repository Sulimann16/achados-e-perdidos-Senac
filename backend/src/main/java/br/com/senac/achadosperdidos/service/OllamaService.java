package br.com.senac.achadosperdidos.service;

import br.com.senac.achadosperdidos.dto.ImageDescription;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class OllamaService {

    private static final int MAX_PROMPT_LENGTH = 1000;
    private static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;

    private static final String TEXT_INSTRUCTIONS = """
        Você é um assistente de um sistema escolar de achados e perdidos.

        Crie uma descrição curta e clara do objeto usando somente
        as informações fornecidas pelo usuário.

        Regras obrigatórias:
        - Não invente características, materiais, marcas ou detalhes.
        - Não suponha informações que não foram fornecidas.
        - Escreva em português brasileiro.
        - Retorne somente a descrição, sem explicações adicionais.
        - Se houver poucas informações, descreva apenas o que foi informado.

        Informações do objeto:
        """;

    private static final String IMAGE_INSTRUCTIONS = """
        Você analisa a foto de um objeto encontrado em uma escola.

        Use somente o que é claramente visível na imagem.
        Não invente marcas, materiais ou detalhes.
        Se algo não estiver visível, escreva "nao identificado".

        Responda exatamente neste formato, uma informação por linha,
        em português brasileiro:
        TIPO: (tipo do objeto, em uma ou duas palavras)
        COR: (cor principal)
        MARCA: (marca visível, ou "nao identificado")
        DESCRICAO: (descrição curta e objetiva do objeto)
        """;

    private final RestClient restClient;
    private final String model;
    private final String visionModel;

    public OllamaService(
            @Value("${ollama.base-url}") String baseUrl,
            @Value("${ollama.model}") String model,
            @Value("${ollama.vision-model}") String visionModel,
            @Value("${ollama.timeout-seconds}") int timeoutSeconds) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        this.restClient = RestClient.builder()
            .baseUrl(baseUrl)
            .requestFactory(factory)
            .defaultHeader("Content-Type", "application/json; charset=UTF-8")
            .build();
        this.model = model;
        this.visionModel = visionModel;
    }

    public String generateDescription(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Informe os dados do objeto para gerar a descrição."
            );
        }

        String info = prompt.trim();
        if (info.length() > MAX_PROMPT_LENGTH) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O texto deve ter no máximo " + MAX_PROMPT_LENGTH + " caracteres."
            );
        }

        return generate(model, TEXT_INSTRUCTIONS + info, null);
    }

    public ImageDescription describeImage(byte[] image) {
        if (image == null || image.length == 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Envie uma foto do objeto.");
        }
        if (image.length > MAX_IMAGE_BYTES) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "A foto deve ter no máximo 5 MB.");
        }
        if (!isSupportedImage(image)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Formato de imagem não suportado. Use JPEG, PNG ou WebP.");
        }

        String text = generate(
            visionModel,
            IMAGE_INSTRUCTIONS,
            List.of(Base64.getEncoder().encodeToString(image))
        );

        return parseStructured(text);
    }

    private String generate(String modelName, String prompt, List<String> images) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", modelName);
        body.put("prompt", prompt);
        body.put("stream", false);
        body.put("options", Map.of("num_ctx", 8192));
        if (images != null) {
            body.put("images", images);
        }

        Map<?, ?> response;
        try {
            response = restClient.post()
                .uri("/api/generate")
                .body(body)
                .retrieve()
                .body(Map.class);
        } catch (RestClientException e) {
           e.printStackTrace();

      throw new ResponseStatusException(
        HttpStatus.SERVICE_UNAVAILABLE,
        "O assistente de IA está indisponível no momento. "
            + "Preencha os dados manualmente."
     );
      }

        Object text = response == null ? null : response.get("response");
        if (!(text instanceof String answer) || answer.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "O assistente de IA não devolveu uma resposta. "
                    + "Preencha os dados manualmente."
            );
        }

        return answer.trim();
    }

    private static ImageDescription parseStructured(String text) {
        String type = null;
        String color = null;
        String brand = null;
        String description = null;

        for (String line : text.split("\\R")) {
            int colon = line.indexOf(':');
            if (colon < 0) {
                continue;
            }

            String key = line.substring(0, colon)
                .replace("*", "").trim().toUpperCase(Locale.ROOT);
            String value = line.substring(colon + 1).trim();
            if (value.isEmpty()) {
                continue;
            }

            switch (key) {
                case "TIPO" -> type = clean(value);
                case "COR" -> color = clean(value);
                case "MARCA" -> brand = clean(value);
                case "DESCRICAO", "DESCRIÇÃO" -> description = value.replace("*", "").trim();
                default -> { }
            }
        }

        
        if (description == null || description.isBlank()) {
            description = text.trim();
        }

        return new ImageDescription(type, color, brand, description);
    }

    private static String clean(String value) {
        String cleaned = value.replace("*", "").replace("\"", "").trim();
        if (cleaned.endsWith(".")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1).trim();
        }
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static boolean isSupportedImage(byte[] b) {
        boolean jpeg = b.length > 3
            && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;

        boolean png = b.length > 8
            && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';

        boolean webp = b.length > 12
            && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
            && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';

        return jpeg || png || webp;
    }
}