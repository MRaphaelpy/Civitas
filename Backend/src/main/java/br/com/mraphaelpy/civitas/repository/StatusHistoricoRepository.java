package br.com.mraphaelpy.civitas.repository;

import br.com.mraphaelpy.civitas.entity.StatusHistorico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusHistoricoRepository extends JpaRepository<StatusHistorico, Long> {
    List<StatusHistorico> findByOcorrenciaIdOrderByDataAlteracaoDesc(Long ocorrenciaId);
}
