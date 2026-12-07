
package br.com.senac.achadosperdidos.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class OllamaService {

    private final RestClient restClient = RestClient.builder()
    .baseUrl("http://localhost:11434")
    .defaultHeader(
        "Content-Type",
        "application/json; charset=UTF-8"
    )
    .build();

    public String generateDescription(String prompt) {

        String instructions = """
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
            """ + prompt;

        Map<?, ?> response = restClient.post()
            .uri("/api/generate")
            .body(Map.of(
                "model", "qwen2.5:3b",
                "prompt", instructions,
                "stream", false
            ))
            .retrieve()
            .body(Map.class);

        String result = (String) response.get("response");

return result;
    }
}
