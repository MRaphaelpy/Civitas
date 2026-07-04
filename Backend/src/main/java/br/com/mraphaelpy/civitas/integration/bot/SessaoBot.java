package br.com.mraphaelpy.civitas.integration.bot;

import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessaoBot {
    private String usuarioId;
    private EstadoSessao estado;
    private TipoOcorrencia tipoSelecionado;
    private Double latitude;
    private Double longitude;
    private String enderecoAproximado;
    private String imagemUrl;
    private byte[] imagemDados;
    private String imagemContentType;
    private String descricaoFinal;
    private String ultimaMensagem;
    private LocalDateTime dataAtualizacao;
    private int tentativasInvalidas;

    public SessaoBot(String usuarioId) {
        this.usuarioId = usuarioId;
        this.estado = EstadoSessao.ESCOLHENDO_TIPO;
        this.dataAtualizacao = LocalDateTime.now();
        this.tentativasInvalidas = 0;
    }

    public void atualizar() {
        this.dataAtualizacao = LocalDateTime.now();
    }

    public boolean estaExpirada() {
        return dataAtualizacao.isBefore(LocalDateTime.now().minusMinutes(30));
    }
}
