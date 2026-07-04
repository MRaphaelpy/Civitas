package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;




@DisplayName("ClassificacaoService — Testes de Classificação Automática")
class ClassificacaoServiceTest {

    private ClassificacaoService classificacaoService;

    @BeforeEach
    void setUp() {
        classificacaoService = new ClassificacaoService();
    }

    @ParameterizedTest(name = "'{0}' deve ser classificado como {1}")
    @CsvSource({
            "Buraco enorme na rua principal, BURACO",
            "Tem um buraco na calçada, BURACO",
            "Lixo acumulado na esquina, LIXO",
            "Muito lixo na rua, LIXO",
            "Vazamento de água no cano, VAZAMENTO",
            "Cano estourado na rua, VAZAMENTO",
            "Poste apagado há dias, ILUMINACAO",
            "Rua sem luz à noite, ILUMINACAO",
            "Rua alagada depois da chuva, ALAGAMENTO",
            "Cachorro ferido na calçada, ANIMAL",
            "Animal abandonado na rua, ANIMAL"
    })
    @DisplayName("Deve classificar corretamente por palavras-chave")
    void deveClassificarCorretamentePorPalavrasChave(String descricao, String tipoEsperado) {
        TipoOcorrencia resultado = classificacaoService.classificar(descricao);
        assertThat(resultado.name()).isEqualTo(tipoEsperado);
    }

    @Test
    @DisplayName("Deve retornar LIXO para descrição sem palavras-chave reconhecidas")
    void deveRetornarLixoParaDescricaoDesconhecida() {
        TipoOcorrencia resultado = classificacaoService.classificar("problema genérico sem categoria");
        assertThat(resultado).isEqualTo(TipoOcorrencia.LIXO);
    }

    @Test
    @DisplayName("Deve retornar LIXO para descrição nula")
    void deveRetornarLixoParaDescricaoNula() {
        TipoOcorrencia resultado = classificacaoService.classificar(null);
        assertThat(resultado).isEqualTo(TipoOcorrencia.LIXO);
    }

    @Test
    @DisplayName("Deve retornar LIXO para descrição em branco")
    void deveRetornarLixoParaDescricaoEmBranco() {
        TipoOcorrencia resultado = classificacaoService.classificar("   ");
        assertThat(resultado).isEqualTo(TipoOcorrencia.LIXO);
    }

    @Test
    @DisplayName("Classificação deve ser case-insensitive")
    void classificacaoDeveSercaseInsensitive() {
        assertThat(classificacaoService.classificar("BURACO NA RUA")).isEqualTo(TipoOcorrencia.BURACO);
        assertThat(classificacaoService.classificar("Buraco Na Rua")).isEqualTo(TipoOcorrencia.BURACO);
    }
}
