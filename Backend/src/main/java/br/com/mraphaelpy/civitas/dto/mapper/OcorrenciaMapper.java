package br.com.mraphaelpy.civitas.dto.mapper;

import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface OcorrenciaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "protocolo", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "status", ignore = true)
    Ocorrencia toEntity(OcorrenciaRequestDTO dto);

    @Mapping(target = "imagemUrl", expression = "java(resolverImagemUrl(entity))")
    @Mapping(target = "temImagem", expression = "java(entity.getImagemDados() != null && entity.getImagemDados().length > 0)")
    OcorrenciaResponseDTO toResponseDTO(Ocorrencia entity);

    List<OcorrenciaResponseDTO> toResponseDTOList(List<Ocorrencia> entities);

    default String resolverImagemUrl(Ocorrencia entity) {
        if (entity == null || entity.getId() == null) {
            return null;
        }
        if (entity.getImagemDados() == null || entity.getImagemDados().length == 0) {
            return null;
        }
        return "/api/v1/ocorrencias/" + entity.getId() + "/imagem";
    }
}
