package br.com.mraphaelpy.civitas.repository;

import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long>,
        JpaSpecificationExecutor<Ocorrencia> {

    Page<Ocorrencia> findByStatus(StatusOcorrencia status, Pageable pageable);

    Page<Ocorrencia> findByTipo(TipoOcorrencia tipo, Pageable pageable);

    Page<Ocorrencia> findByStatusAndTipo(StatusOcorrencia status, TipoOcorrencia tipo, Pageable pageable);

    List<Ocorrencia> findByTelefoneUsuario(String telefoneUsuario);

    @Query("""
            SELECT o FROM Ocorrencia o
            WHERE o.latitude BETWEEN :latMin AND :latMax
              AND o.longitude BETWEEN :lonMin AND :lonMax
            """)
    List<Ocorrencia> findByBoundingBox(
            @Param("latMin") Double latMin,
            @Param("latMax") Double latMax,
            @Param("lonMin") Double lonMin,
            @Param("lonMax") Double lonMax
    );

    @Query("""
            SELECT o FROM Ocorrencia o
            WHERE (6371 * acos(
                cos(radians(:lat)) * cos(radians(o.latitude)) *
                cos(radians(o.longitude) - radians(:lon)) +
                sin(radians(:lat)) * sin(radians(o.latitude))
            )) <= :raioKm
            """)
    List<Ocorrencia> findByRaioKm(
            @Param("lat") Double lat,
            @Param("lon") Double lon,
            @Param("raioKm") Double raioKm
    );

    long countByStatus(StatusOcorrencia status);

    long countByTipo(TipoOcorrencia tipo);
}
