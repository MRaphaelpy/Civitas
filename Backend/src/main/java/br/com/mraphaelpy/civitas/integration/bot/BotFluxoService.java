package br.com.mraphaelpy.civitas.integration.bot;

import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import br.com.mraphaelpy.civitas.service.OcorrenciaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BotFluxoService {

    private final BotSessaoService sessaoService;
    private final BotMensagemService mensagemService;
    private final OcorrenciaService ocorrenciaService;

    public String processar(BotInput input) {
        String usuarioId = input.getUsuarioId();
        Plataforma pl = input.getPlataforma();

        if (sessaoService.isCancelamento(input.getTexto())) {
            sessaoService.encerrarSessao(usuarioId);
            return mensagemService.obterMensagemCancelamento(pl);
        }

        SessaoBot sessao = sessaoService.obterSessao(usuarioId);

        if (sessao == null) {
            sessaoService.iniciarSessao(usuarioId);
            return mensagemService.obterBoasVindas(pl);
        }

        sessao.atualizar();

        return switch (sessao.getEstado()) {
            case ESCOLHENDO_TIPO    -> processarEscolhaTipo(sessao, input);
            case AGUARDANDO_LOCALIZACAO -> processarLocalizacao(sessao, input);
            case AGUARDANDO_FOTO    -> processarFoto(sessao, input);
            case AGUARDANDO_DESCRICAO -> processarDescricao(sessao, input);
            case AGUARDANDO_DESCRICAO_TEXTO -> processarDescricaoTexto(sessao, input);
            case CONFIRMANDO        -> processarConfirmacao(sessao, input, usuarioId);
        };
    }

    private String processarEscolhaTipo(SessaoBot sessao, BotInput input) {
        Plataforma pl = input.getPlataforma();
        TipoOcorrencia tipo = sessaoService.parsearOpcaoMenu(input.getTexto());
        if (tipo == null) {
            sessao.setTentativasInvalidas(sessao.getTentativasInvalidas() + 1);
            return mensagemService.obterMensagemOpcaoInvalida(pl);
        }
        sessao.setTipoSelecionado(tipo);
        sessao.setTentativasInvalidas(0);
        sessao.setEstado(EstadoSessao.AGUARDANDO_LOCALIZACAO);
        return mensagemService.obterMensagemPedeLocalizacao(tipo, pl);
    }

    private String processarLocalizacao(SessaoBot sessao, BotInput input) {
        Plataforma pl = input.getPlataforma();
        if (input.getLatitude() != null && input.getLongitude() != null) {
            sessao.setLatitude(input.getLatitude());
            sessao.setLongitude(input.getLongitude());
            if (input.getEnderecoAproximado() != null) {
                sessao.setEnderecoAproximado(input.getEnderecoAproximado());
            }
        } else if (input.getTexto() != null) {
            sessao.setEnderecoAproximado(input.getTexto());
        } else {
            return mensagemService.obterMensagemLocalizacaoInvalida(pl);
        }
        sessao.setTentativasInvalidas(0);
        sessao.setEstado(EstadoSessao.AGUARDANDO_FOTO);
        return mensagemService.obterMensagemPedeFoto(pl);
    }

    private String processarFoto(SessaoBot sessao, BotInput input) {
        Plataforma pl = input.getPlataforma();
        boolean temImagemUrl = input.getImagemUrl() != null;
        boolean temImagemBytes = input.getImagemDados() != null && input.getImagemDados().length > 0;
        String resposta = normalizar(input.getTexto());

        if (temImagemUrl) {
            sessao.setImagemUrl(input.getImagemUrl());
        }
        if (temImagemBytes) {
            sessao.setImagemDados(input.getImagemDados());
            sessao.setImagemContentType(input.getImagemContentType());
        }

        if (temImagemUrl || temImagemBytes) {
            sessao.setEstado(EstadoSessao.AGUARDANDO_DESCRICAO);
            return mensagemService.obterMensagemPedeDescricaoOpcional(pl);
        }

        if ("1".equals(resposta)) {
            return mensagemService.obterMensagemEnvieFotoAgora(pl);
        }

        if ("2".equals(resposta)) {
            sessao.setEstado(EstadoSessao.AGUARDANDO_DESCRICAO);
            return mensagemService.obterMensagemPedeDescricaoOpcional(pl);
        }

        return mensagemService.obterMensagemFotoInvalida(pl);
    }

    private String processarDescricao(SessaoBot sessao, BotInput input) {
        Plataforma pl = input.getPlataforma();
        String resposta = normalizar(input.getTexto());

        if ("1".equals(resposta)) {
            sessao.setEstado(EstadoSessao.AGUARDANDO_DESCRICAO_TEXTO);
            return mensagemService.obterMensagemDigiteDescricao(pl);
        }

        if ("2".equals(resposta)) {
            sessao.setDescricaoFinal("Ocorrência registrada via bot.");
            sessao.setEstado(EstadoSessao.CONFIRMANDO);
            return mensagemService.obterResumoConfirmacao(sessao, pl);
        }

        return mensagemService.obterMensagemDescricaoOpcaoInvalida(pl);
    }

    private String processarDescricaoTexto(SessaoBot sessao, BotInput input) {
        Plataforma pl = input.getPlataforma();
        String texto = input.getTexto() != null ? input.getTexto().trim() : null;

        if (texto == null || texto.isBlank()) {
            return mensagemService.obterMensagemDescricaoInvalida(pl);
        }

        sessao.setDescricaoFinal(texto);
        sessao.setEstado(EstadoSessao.CONFIRMANDO);
        return mensagemService.obterResumoConfirmacao(sessao, pl);
    }

    private String normalizar(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase();
    }

    private String processarConfirmacao(SessaoBot sessao, BotInput input, String usuarioId) {
        Plataforma pl = input.getPlataforma();
        String resposta = input.getTexto() != null ? input.getTexto().trim() : "";

        if ("1".equals(resposta)) {
            return confirmarEPersistir(sessao, usuarioId, pl);
        } else if ("2".equals(resposta)) {
            sessaoService.encerrarSessao(usuarioId);
            return mensagemService.obterMensagemCancelamento(pl);
        } else {
            return mensagemService.obterMensagemConfirmacaoInvalida(pl);
        }
    }

    private String confirmarEPersistir(SessaoBot sessao, String usuarioId, Plataforma plataforma) {
        OcorrenciaRequestDTO dto = OcorrenciaRequestDTO.builder()
                .descricao(sessao.getDescricaoFinal())
                .tipo(sessao.getTipoSelecionado())
                .latitude(sessao.getLatitude())
                .longitude(sessao.getLongitude())
                .imagemUrl(sessao.getImagemUrl())
                .telefoneUsuario(usuarioId)
                .enderecoAproximado(sessao.getEnderecoAproximado())
                .plataforma(plataforma.toPlataformaOcorrencia())
                .build();
        try {
            OcorrenciaResponseDTO ocorrencia = ocorrenciaService.criar(dto);

            if (sessao.getImagemDados() != null && sessao.getImagemDados().length > 0) {
                ocorrenciaService.vincularImagemDados(
                        ocorrencia.getId(),
                        sessao.getImagemDados(),
                        sessao.getImagemContentType()
                );
            }

            log.info("Ocorrência #{} criada (protocolo {})", ocorrencia.getId(), ocorrencia.getProtocolo());
            sessaoService.encerrarSessao(usuarioId);
            return mensagemService.obterMensagemSucesso(ocorrencia.getProtocolo(), plataforma);
        } catch (Exception e) {
            log.error("Erro ao persistir ocorrência para usuário {}: {}", usuarioId, e.getMessage(), e);
            return mensagemService.obterMensagemErro(plataforma);
        }
    }
}
