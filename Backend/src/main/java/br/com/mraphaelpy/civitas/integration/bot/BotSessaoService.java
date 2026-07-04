package br.com.mraphaelpy.civitas.integration.bot;

import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BotSessaoService {

    private final Map<String, SessaoBot> sessoes = new ConcurrentHashMap<>();

    public SessaoBot obterSessao(String usuarioId) {
        SessaoBot sessao = sessoes.get(usuarioId);
        if (sessao != null && sessao.estaExpirada()) {
            sessoes.remove(usuarioId);
            return null;
        }
        return sessao;
    }

    public SessaoBot iniciarSessao(String usuarioId) {
        SessaoBot sessao = new SessaoBot(usuarioId);
        sessoes.put(usuarioId, sessao);
        return sessao;
    }

    public void encerrarSessao(String usuarioId) {
        sessoes.remove(usuarioId);
    }

    public boolean isCancelamento(String texto) {
        if (texto == null) return false;
        String t = texto.trim().toLowerCase();
        return t.equals("/cancelar") || t.equals("cancelar") || t.equals("sair") || t.equals("0");
    }

    public TipoOcorrencia parsearOpcaoMenu(String texto) {
        if (texto == null) return null;
        return switch (texto.trim()) {
            case "1" -> TipoOcorrencia.BURACO;
            case "2" -> TipoOcorrencia.LIXO;
            case "3" -> TipoOcorrencia.VAZAMENTO;
            case "4" -> TipoOcorrencia.ILUMINACAO;
            case "5" -> TipoOcorrencia.ALAGAMENTO;
            case "6" -> TipoOcorrencia.ANIMAL;
            default   -> null;
        };
    }
}
