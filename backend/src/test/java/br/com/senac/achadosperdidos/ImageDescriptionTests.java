package br.com.senac.achadosperdidos;

import br.com.senac.achadosperdidos.dto.ImageDescription;
import br.com.senac.achadosperdidos.service.OllamaService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:sqlite:target/test-achados.db?foreign_keys=on",
    "ollama.vision-model=modelo-visao-teste",
    "ollama.timeout-seconds=5"
})
class ImageDescriptionTests {

    private static final byte[] PNG = {
        (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0
    };

    private static HttpServer fakeOllama;
    private static final AtomicInteger replyStatus = new AtomicInteger(200);
    private static final AtomicReference<String> replyBody = new AtomicReference<>("{}");
    private static final AtomicReference<String> lastRequestBody = new AtomicReference<>("");

    @BeforeAll
    static void startFakeOllama() throws IOException {
        fakeOllama = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        fakeOllama.createContext("/api/generate", exchange -> {
            lastRequestBody.set(new String(
                exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));

            byte[] body = replyBody.get().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(replyStatus.get(), body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        fakeOllama.start();
    }

    @AfterAll
    static void stopFakeOllama() {
        fakeOllama.stop(0);
    }

    @DynamicPropertySource
    static void ollamaProperties(DynamicPropertyRegistry registry) {
        registry.add("ollama.base-url",
            () -> "http://localhost:" + fakeOllama.getAddress().getPort());
    }

    @Autowired
    OllamaService ollamaService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private static void fakeReply(int status, String body) {
        replyStatus.set(status);
        replyBody.set(body);
    }

    private static int statusOf(ResponseStatusException e) {
        return e.getStatusCode().value();
    }

    @Test
    void returnsStructuredDescription() {
        fakeReply(200, "{\"response\":\"TIPO: garrafa\\nCOR: azul\\n"
            + "MARCA: Stanley\\nDESCRICAO: Garrafa azul de metal.\"}");

        ImageDescription result = ollamaService.describeImage(PNG);

        assertEquals("garrafa", result.type());
        assertEquals("azul", result.color());
        assertEquals("Stanley", result.brand());
        assertEquals("Garrafa azul de metal.", result.description());
    }

    @Test
    void toleratesMarkdownInTheModelAnswer() {
        fakeReply(200, "{\"response\":\"**TIPO:** garrafa.\\n**COR:** azul\\n"
            + "**DESCRICAO:** Garrafa azul.\"}");

        ImageDescription result = ollamaService.describeImage(PNG);

        assertEquals("garrafa", result.type());
        assertEquals("azul", result.color());
        assertEquals("Garrafa azul.", result.description());
    }

    @Test
    void usesWholeAnswerAsDescriptionWhenFormatIsIgnored() {
        fakeReply(200, "{\"response\":\"Uma garrafa azul.\"}");

        ImageDescription result = ollamaService.describeImage(PNG);

        assertNull(result.type());
        assertNull(result.color());
        assertNull(result.brand());
        assertEquals("Uma garrafa azul.", result.description());
    }

    @Test
    void sendsTheImageAndTheVisionModelToOllama() {
        fakeReply(200, "{\"response\":\"DESCRICAO: ok\"}");

        ollamaService.describeImage(PNG);

        String sent = lastRequestBody.get();
        assertTrue(sent.contains("modelo-visao-teste"));
        assertTrue(sent.contains("\"images\""));
        assertTrue(sent.contains(Base64.getEncoder().encodeToString(PNG)));
    }

    @Test
    void rejectsEmptyImage() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> ollamaService.describeImage(new byte[0]));

        assertEquals(400, statusOf(e));
    }

    @Test
    void rejectsFilesThatAreNotImages() {
        byte[] text = "isto nao e uma imagem".getBytes(StandardCharsets.UTF_8);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> ollamaService.describeImage(text));

        assertEquals(400, statusOf(e));
    }

    @Test
    void rejectsImageLargerThan5Mb() {
        byte[] big = new byte[5 * 1024 * 1024 + 1];
        System.arraycopy(PNG, 0, big, 0, PNG.length);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> ollamaService.describeImage(big));

        assertEquals(400, statusOf(e));
    }

    @Test
    void returns503WhenOllamaFails() {
        fakeReply(500, "{\"error\":\"falha\"}");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
            () -> ollamaService.describeImage(PNG));

        assertEquals(503, statusOf(e));
    }

    @Test
    void describingAnImageNeverSavesAnything() {
        fakeReply(200, "{\"response\":\"TIPO: garrafa\\nDESCRICAO: Garrafa.\"}");
        Integer itemsBefore =
            jdbcTemplate.queryForObject("SELECT COUNT(*) FROM items", Integer.class);

        ollamaService.describeImage(PNG);

        Integer itemsAfter =
            jdbcTemplate.queryForObject("SELECT COUNT(*) FROM items", Integer.class);
        assertEquals(itemsBefore, itemsAfter);
    }
}