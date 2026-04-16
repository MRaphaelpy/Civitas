package br.com.mraphaelpy.civitas.dto.mapper;

import br.com.mraphaelpy.civitas.dto.OcorrenciaRequestDTO;
import br.com.mraphaelpy.civitas.dto.OcorrenciaResponseDTO;
import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import org.mapstruct.*;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface OcorrenciaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "status", ignore = true)
    Ocorrencia toEntity(OcorrenciaRequestDTO dto);

    OcorrenciaResponseDTO toResponseDTO(Ocorrencia entity);

    List<OcorrenciaResponseDTO> toResponseDTOList(List<Ocorrencia> entities);
}
