package br.com.mraphaelpy.civitas.service.notificacao;

import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import br.com.mraphaelpy.civitas.entity.StatusHistorico;
import br.com.mraphaelpy.civitas.entity.enums.PlataformaOcorrencia;

public interface Notificador {

    PlataformaOcorrencia getPlataforma();

    void notificarConclusao(Ocorrencia ocorrencia, StatusHistorico historico);
}
