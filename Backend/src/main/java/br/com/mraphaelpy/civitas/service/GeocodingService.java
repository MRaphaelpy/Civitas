package br.com.mraphaelpy.civitas.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class GeocodingService {

    private final WebClient webClient;

    public GeocodingService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader(HttpHeaders.USER_AGENT, "Civitas/1.0 (admin@civitas.com)")
                .build();
    }

    public Coordenada obterCoordenadas(String enderecoAproximado) {
        if (enderecoAproximado == null || enderecoAproximado.trim().isEmpty()) {
            return null;
        }

        try {
            List<Map> results = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", enderecoAproximado)
                            .queryParam("format", "json")
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .collectList()
                    .block();

            if (results != null && !results.isEmpty()) {
                Map<String, Object> result = results.get(0);
                String latStr = (String) result.get("lat");
                String lonStr = (String) result.get("lon");

                if (latStr != null && lonStr != null) {
                    log.info("Geocoding retornado com sucesso para {}: lat={}, lon={}", enderecoAproximado, latStr, lonStr);
                    return new Coordenada(Double.parseDouble(latStr), Double.parseDouble(lonStr));
                }
            }
            log.warn("Nenhum resultado de geocoding encontrado para: {}", enderecoAproximado);
            return null;
        } catch (Exception e) {
            log.error("Erro ao buscar coordenadas para {}: {}", enderecoAproximado, e.getMessage());
            return null;
        }
    }

    public String obterEnderecoAproximado(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }

        try {
            Map result = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/reverse")
                            .queryParam("lat", latitude)
                            .queryParam("lon", longitude)
                            .queryParam("format", "json")
                            .queryParam("addressdetails", 1)
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (result != null) {
                String displayName = (String) result.get("display_name");
                if (displayName != null) {
                    String[] partes = displayName.split(",");
                    String resumo = partes.length >= 3
                            ? (partes[0].trim() + ", " + partes[1].trim() + " - " + partes[partes.length - 3].trim())
                            : displayName;
                    log.info("Reverse geocoding: lat={}, lon={} → {}", latitude, longitude, resumo);
                    return resumo;
                }
            }
            return null;
        } catch (Exception e) {
            log.error("Erro no reverse geocoding para lat={}, lon={}: {}", latitude, longitude, e.getMessage());
            return null;
        }
    }

    public record Coordenada(Double latitude, Double longitude) {
    }
}
