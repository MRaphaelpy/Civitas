package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class ClassificacaoService {

    private static final Map<TipoOcorrencia, String[]> PALAVRAS_CHAVE = Map.of(
            TipoOcorrencia.BURACO, new String[]{
                    "buraco", "cratera", "buracos", "rachadura", "pavimento", "asfalto danificado",
                    "estrada ruim", "calçada quebrada", "fissura"
            },
            TipoOcorrencia.LIXO, new String[]{
                    "lixo", "lixão", "entulho", "descarte", "lixeira", "resíduo", "descartado",
                    "sujeira", "sujo", "acúmulo", "lixo na rua", "lixo na calçada"
            },
            TipoOcorrencia.VAZAMENTO, new String[]{
                    "água", "agua", "vazamento", "vazamento de água", "cano estourado", "cano",
                    "encharcado", "enchente", "vazando", "falar de água", "esgoto", "infiltração"
            },
            TipoOcorrencia.ILUMINACAO, new String[]{
                    "luz", "iluminação", "poste", "lâmpada", "lanterna", "escuro", "sem luz",
                    "poste apagado", "lâmpada queimada", "reator", "noite perigosa"
            },
            TipoOcorrencia.ALAGAMENTO, new String[]{
                    "alagamento", "inundação", "alagado", "enchente", "cheio de água",
                    "rua alagada", "transbordamento", "chuva"
            },
            TipoOcorrencia.ANIMAL, new String[]{
                    "animal", "cachorro", "gato", "cão", "vira-lata", "bicho", "ferido",
                    "abandonado", "maltratado", "animal solto", "fauna"
            }
    );

    public TipoOcorrencia classificar(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            log.warn("Descrição vazia ou nula para classificação. Retornando padrão LIXO.");
            return TipoOcorrencia.LIXO;
        }

        String descricaoNormalizada = descricao.toLowerCase().trim();

        for (Map.Entry<TipoOcorrencia, String[]> entry : PALAVRAS_CHAVE.entrySet()) {
            for (String palavra : entry.getValue()) {
                if (descricaoNormalizada.contains(palavra)) {
                    log.info("Ocorrência classificada como '{}' pela palavra-chave '{}'", entry.getKey(), palavra);
                    return entry.getKey();
                }
            }
        }

        log.warn("Nenhuma palavra-chave encontrada para: '{}'. Usando LIXO como padrão.", descricao.substring(0, Math.min(50, descricao.length())));
        return TipoOcorrencia.LIXO;
    }
}
