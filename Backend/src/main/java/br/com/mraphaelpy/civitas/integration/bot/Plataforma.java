package br.com.mraphaelpy.civitas.integration.bot;

import br.com.mraphaelpy.civitas.entity.enums.PlataformaOcorrencia;

public enum Plataforma {
    WHATSAPP,
    TELEGRAM;

    public PlataformaOcorrencia toPlataformaOcorrencia() {
        return switch (this) {
            case WHATSAPP -> PlataformaOcorrencia.WHATSAPP;
            case TELEGRAM -> PlataformaOcorrencia.TELEGRAM;
        };
    }
}
