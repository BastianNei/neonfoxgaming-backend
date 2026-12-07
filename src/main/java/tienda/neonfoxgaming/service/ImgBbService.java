package tienda.neonfoxgaming.service;

import tools.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;

@Service
public class ImgBbService {

    private final RestClient restClient;
    private final String apiKey;

    public ImgBbService(@Value("${imgbb.api.key:}") String apiKey) {
        this.apiKey = apiKey;
        this.restClient = RestClient.create("https://api.imgbb.com");
    }

    public Map<String, String> uploadImage(MultipartFile file, String nombre) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("La variable IMGBB_API_KEY no está configurada.");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar un archivo de imagen.");
        }

        String contentType = file.getContentType();
        String originalFilename = file.getOriginalFilename();
        boolean esWebpMime = contentType != null && "image/webp".equalsIgnoreCase(contentType.trim());
        boolean esWebpExtension = originalFilename != null
                && originalFilename.trim().toLowerCase(Locale.ROOT).endsWith(".webp");

        if (!esWebpMime || !esWebpExtension) {
            throw new IllegalArgumentException("Solo se permiten archivos en formato WEBP (.webp).");
        }

        if (file.getSize() > 32L * 1024 * 1024) {
            throw new IllegalArgumentException("La imagen supera el límite de 32 MB de ImgBB.");
        }

        try {
            String base64Image = Base64.getEncoder().encodeToString(file.getBytes());

            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("image", base64Image);
            if (nombre != null && !nombre.isBlank()) {
                formData.add("name", nombre.trim());
            }

            JsonNode response = restClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/1/upload")
                            .queryParam("key", apiKey)
                            .build())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formData)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null || !response.path("success").asBoolean(false)) {
                String msg = response != null
                        ? response.path("error").path("message").asText("Error al subir a ImgBB")
                        : "Respuesta vacía de ImgBB";
                throw new RuntimeException("ImgBB rechazó la subida: " + msg);
            }

            String url = response.path("data").path("url").asText(null);
            if (url == null || url.isBlank()) {
                url = response.path("data").path("display_url").asText(null);
            }
            if (url == null || url.isBlank()) {
                throw new RuntimeException("ImgBB no devolvió una URL válida.");
            }

            String deleteUrl = response.path("data").path("delete_url").asText("");
            return Map.of("url", url, "deleteUrl", deleteUrl);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer los bytes de la imagen.", e);
        }
    }
}