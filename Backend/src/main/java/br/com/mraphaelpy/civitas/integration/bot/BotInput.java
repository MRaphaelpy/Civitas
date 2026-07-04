package br.com.mraphaelpy.civitas.integration.bot;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BotInput {
    String usuarioId;
    String texto;
    Double latitude;
    Double longitude;
    String enderecoAproximado;
    String imagemUrl;
    byte[] imagemDados;
    String imagemContentType;
    Plataforma plataforma;
}
