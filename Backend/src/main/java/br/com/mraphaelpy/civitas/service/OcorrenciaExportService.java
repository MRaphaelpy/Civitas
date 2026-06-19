package br.com.mraphaelpy.civitas.service;

import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import br.com.mraphaelpy.civitas.exception.RegraDeNegocioException;
import br.com.mraphaelpy.civitas.repository.OcorrenciaRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OcorrenciaExportService {

    private final OcorrenciaRepository repository;

    @Transactional(readOnly = true)
    public String exportarCsv(StatusOcorrencia status, TipoOcorrencia tipo) {
        Specification<Ocorrencia> spec = construirSpecification(status, tipo);
        List<Ocorrencia> ocorrencias = repository.findAll(spec);

        StringBuilder csv = new StringBuilder();
        csv.append("id,descricao,tipo,status,latitude,longitude,imagemUrl,telefoneUsuario,enderecoAproximado,dataCriacao,dataAtualizacao\n");

        try {
            for (Ocorrencia o : ocorrencias) {
                csv.append(escapeCsv(String.valueOf(o.getId()))).append(',')
                        .append(escapeCsv(o.getDescricao())).append(',')
                        .append(escapeCsv(o.getTipo().name())).append(',')
                        .append(escapeCsv(o.getStatus().name())).append(',')
                        .append(escapeCsv(o.getLatitude() != null ? String.valueOf(o.getLatitude()) : "")).append(',')
                        .append(escapeCsv(o.getLongitude() != null ? String.valueOf(o.getLongitude()) : "")).append(',')
                        .append(escapeCsv(o.getImagemUrl() != null ? o.getImagemUrl() : "")).append(',')
                        .append(escapeCsv(o.getTelefoneUsuario())).append(',')
                        .append(escapeCsv(o.getEnderecoAproximado() != null ? o.getEnderecoAproximado() : "")).append(',')
                        .append(escapeCsv(o.getDataCriacao() != null ? o.getDataCriacao().toString() : "")).append(',')
                        .append(escapeCsv(o.getDataAtualizacao() != null ? o.getDataAtualizacao().toString() : ""))
                        .append('\n');
            }
        } catch (Exception e) {
            throw new RegraDeNegocioException("Erro ao gerar exportação CSV");
        }

        return csv.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return '"' + value.replace("\"", "\"\"") + '"';
    }

    private Specification<Ocorrencia> construirSpecification(StatusOcorrencia status, TipoOcorrencia tipo) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (tipo != null) predicates.add(cb.equal(root.get("tipo"), tipo));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
