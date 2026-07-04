package br.com.mraphaelpy.civitas.integration.bot;

import lombok.Value;

@Value
public class BotResposta {
    String texto;
    AcaoTeclado acaoTeclado;

    public enum AcaoTeclado {
        NENHUMA,
        MOSTRAR_BOTAO_LOCALIZACAO,
        REMOVER_TECLADO
    }

    public static BotResposta simples(String texto) {
        return new BotResposta(texto, AcaoTeclado.NENHUMA);
    }

    public static BotResposta comBotaoLocalizacao(String texto) {
        return new BotResposta(texto, AcaoTeclado.MOSTRAR_BOTAO_LOCALIZACAO);
    }

    public static BotResposta removendoTeclado(String texto) {
        return new BotResposta(texto, AcaoTeclado.REMOVER_TECLADO);
    }
}
