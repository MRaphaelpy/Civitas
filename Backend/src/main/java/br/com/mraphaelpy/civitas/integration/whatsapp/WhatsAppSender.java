package br.com.mraphaelpy.civitas.integration.whatsapp;

import br.com.mraphaelpy.civitas.integration.whatsapp.dto.WhatsAppMessageRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppSender {

    private final WebClient.Builder webClientBuilder;

    @Value("${whatsapp.token:}")
    private String token;

    @Value("${whatsapp.phone-id:}")
    private String phoneId;

    @Value("${whatsapp.api-url:https://graph.facebook.com/v25.0}")
    private String apiUrl;

    @Value("${whatsapp.enabled:false}")
    private boolean enabled;

    public void enviar(String destinatario, String texto) {
        if (!enabled) {
            log.info("[MOCK] WhatsApp → {} : {}", destinatario, texto);
            return;
        }

        WhatsAppMessageRequest request = WhatsAppMessageRequest.textMessage(destinatario, texto);
        String url = String.format("%s/%s/messages", apiUrl, phoneId);

        webClientBuilder.build()
                .post()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(Mono.just(request), WhatsAppMessageRequest.class)
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(resp -> log.info("Mensagem aceita pela Meta para {}. response={}", destinatario, resp))
                .doOnError(WebClientResponseException.class, err ->
                        log.error("Meta API recusou mensagem para {}. Motivo: {}", destinatario, err.getResponseBodyAsString()))
                .doOnError(err ->
                        log.error("Erro ao enviar mensagem WhatsApp para {}: {}", destinatario, err.getMessage()))
                .subscribe();
    }
}
