package br.com.mraphaelpy.civitas.controller;

import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import br.com.mraphaelpy.civitas.service.OcorrenciaService;
import br.com.mraphaelpy.civitas.service.OcorrenciaEstatisticasService;
import br.com.mraphaelpy.civitas.service.OcorrenciaExportService;
import br.com.mraphaelpy.civitas.service.ImagemUploadService;
import br.com.mraphaelpy.civitas.repository.OcorrenciaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;




@WebMvcTest(OcorrenciaController.class)
@DisplayName("OcorrenciaController — Testes da camada Web")
class OcorrenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OcorrenciaService ocorrenciaService;

    @MockBean
    private ImagemUploadService imagemUploadService;

    @MockBean
    private OcorrenciaRepository ocorrenciaRepository;

    private OcorrenciaResponseDTO buildResponseDTO() {
        return OcorrenciaResponseDTO.builder()
                .id(1L)
                .descricao("Buraco enorme na rua")
                .tipo(TipoOcorrencia.BURACO)
                .status(StatusOcorrencia.ABERTO)
                .telefoneUsuario("5511999990001")
                .dataCriacao(LocalDateTime.now())
                .latitude(-23.550520)
                .longitude(-46.633308)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/ocorrencias — deve criar ocorrência e retornar 201")
    void deveCriarOcorrenciaERetornar201() throws Exception {
        OcorrenciaRequestDTO request = OcorrenciaRequestDTO.builder()
                .descricao("Buraco enorme na rua principal causando acidentes")
                .telefoneUsuario("5511999990001")
                .build();

        when(ocorrenciaService.criar(any())).thenReturn(buildResponseDTO());

        mockMvc.perform(post("/api/v1/ocorrencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.tipo").value("BURACO"))
                .andExpect(jsonPath("$.status").value("ABERTO"));
    }

    @Test
    @DisplayName("POST /api/v1/ocorrencias — deve retornar 400 para dados inválidos")
    void deveRetornar400ParaDadosInvalidos() throws Exception {
        OcorrenciaRequestDTO request = OcorrenciaRequestDTO.builder()
                .descricao("curto") 
                .telefoneUsuario("") 
                .build();

        mockMvc.perform(post("/api/v1/ocorrencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("GET /api/v1/ocorrencias — deve retornar lista paginada")
    void deveRetornarListaPaginada() throws Exception {
        when(ocorrenciaService.listar(any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(buildResponseDTO())));

        mockMvc.perform(get("/api/v1/ocorrencias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/ocorrencias/{id} — deve retornar ocorrência por ID")
    void deveRetornarOcorrenciaPorId() throws Exception {
        when(ocorrenciaService.buscarPorId(1L)).thenReturn(buildResponseDTO());

        mockMvc.perform(get("/api/v1/ocorrencias/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.descricao").value("Buraco enorme na rua"));
    }

    @Test
    @DisplayName("GET /api/v1/ocorrencias/estatisticas — deve retornar estatísticas")
    void deveRetornarEstatisticas() throws Exception {
        when(ocorrenciaService.obterEstatisticas()).thenReturn(
                br.com.mraphaelpy.civitas.dto.EstatisticasDTO.builder()
                        .totalOcorrencias(10L)
                        .porStatus(java.util.Map.of("ABERTO", 5L, "EM_ANALISE", 3L, "RESOLVIDO", 2L))
                        .porTipo(java.util.Map.of("BURACO", 4L, "LIXO", 3L))
                        .build()
        );

        mockMvc.perform(get("/api/v1/ocorrencias/estatisticas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOcorrencias").value(10));
    }
}
