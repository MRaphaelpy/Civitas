package br.com.mraphaelpy.civitas.service.notificacao;

import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import br.com.mraphaelpy.civitas.entity.StatusHistorico;
import br.com.mraphaelpy.civitas.entity.enums.PlataformaOcorrencia;
import br.com.mraphaelpy.civitas.integration.whatsapp.WhatsAppSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppNotificador implements Notificador {

    private final WhatsAppSender sender;

    @Override
    public PlataformaOcorrencia getPlataforma() {
        return PlataformaOcorrencia.WHATSAPP;
    }

    @Override
    public void notificarConclusao(Ocorrencia ocorrencia, StatusHistorico historico) {
        String msg = construirMensagem(ocorrencia, historico);
        sender.enviar(ocorrencia.getTelefoneUsuario(), msg);
        log.info("Notificação de conclusão enviada via WhatsApp para ocorrência {}", ocorrencia.getId());
    }

    private String construirMensagem(Ocorrencia ocorrencia, StatusHistorico historico) {
        String recado = StringUtils.hasText(historico.getProvaTexto())
                ? historico.getProvaTexto().trim()
                : "Concluímos o atendimento.";
        String tipo = ocorrencia.getTipo() != null ? ocorrencia.getTipo().name() : "Ocorrência";
        return String.format("✅ Boa notícia! Sua ocorrência (%s) foi resolvida! Recado da equipe: %s", tipo, recado);
    }
}
