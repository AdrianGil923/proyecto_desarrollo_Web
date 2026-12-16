package integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Pruebas HTTP de humo para una instancia desplegada de GlassFish. */
@EnabledIfSystemProperty(named = "integration.baseUrl", matches = "https?://.+")
class AplicacionDesplegadaTest {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @Test
    void paginaInicialRespondeYPresentaLaAplicacion() throws IOException, InterruptedException {
        HttpResponse<String> response = get("index.xhtml");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("SOFT W - LEARN"));
        assertTrue(response.body().contains("Bienvenido a SOFT W-LEARN"));
    }

    @Test
    void catalogoDesplegadoMuestraFiltroYPaginacion() throws IOException, InterruptedException {
        HttpResponse<String> response = get("consultarCatalogo.xhtml");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Buscar por nombre, marca o categoría"));
        assertTrue(response.body().contains("Página 1 de"));
        assertTrue(response.body().contains("articulos:filtro"));
    }

    private HttpResponse<String> get(String page) throws IOException, InterruptedException {
        String base = System.getProperty("integration.baseUrl").replaceAll("/+$", "");
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/" + page))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
