package br.com.mraphaelpy.civitas.repository;

import br.com.mraphaelpy.civitas.dto.RankingBairroDTO;
import br.com.mraphaelpy.civitas.entity.Ocorrencia;
import br.com.mraphaelpy.civitas.entity.enums.PlataformaOcorrencia;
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

    long countByPlataforma(PlataformaOcorrencia plataforma);

    List<Ocorrencia> findByDataCriacaoAfter(LocalDateTime data);

    @Query(value = """
            SELECT 
                ROUND(CAST(latitude AS numeric), 3) as latitude,
                ROUND(CAST(longitude AS numeric), 3) as longitude,
                COUNT(*) as peso
            FROM ocorrencias
            WHERE latitude IS NOT NULL AND longitude IS NOT NULL
            GROUP BY ROUND(CAST(latitude AS numeric), 3), ROUND(CAST(longitude AS numeric), 3)
            """, nativeQuery = true)
    List<Object[]> findHeatmapPontosRaw();

    @Query("""
        SELECT new br.com.mraphaelpy.civitas.dto.RankingBairroDTO(
            o.enderecoAproximado,
            COUNT(o)
        )
        FROM Ocorrencia o
        WHERE o.enderecoAproximado IS NOT NULL AND TRIM(o.enderecoAproximado) <> ''
        GROUP BY o.enderecoAproximado
        ORDER BY COUNT(o) DESC
        """)
    List<RankingBairroDTO> findRankingBairros(Pageable pageable);

    @Query(value = """
            SELECT tipo, AVG(EXTRACT(EPOCH FROM (data_atualizacao - data_criacao)) / 86400.0) 
            FROM ocorrencias 
            WHERE status = 'RESOLVIDO' AND data_atualizacao IS NOT NULL
            GROUP BY tipo
            """, nativeQuery = true)
    List<Object[]> findTempoMedioResolucaoDiasPorTipo();

    @Query("SELECT COUNT(o) FROM Ocorrencia o WHERE o.dataCriacao BETWEEN :inicio AND :fim")
    long countByDataCriacaoBetween(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
