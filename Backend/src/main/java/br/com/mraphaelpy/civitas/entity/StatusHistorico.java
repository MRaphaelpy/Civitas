package br.com.mraphaelpy.civitas.entity;

import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ocorrencia_status_historico")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StatusHistorico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ocorrencia_id", nullable = false)
    private Ocorrencia ocorrencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior", length = 20)
    private StatusOcorrencia statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo", nullable = false, length = 20)
    private StatusOcorrencia statusNovo;

    @Column(name = "responsavel_nome", nullable = false, length = 120)
    private String responsavelNome;

    @Column(name = "prova_texto", nullable = false, length = 3000)
    private String provaTexto;

    @Column(name = "prova_imagem_url", length = 500)
    private String provaImagemUrl;

    @CreationTimestamp
    @Column(name = "data_alteracao", nullable = false, updatable = false)
    private LocalDateTime dataAlteracao;

    @OneToMany(mappedBy = "statusHistorico", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StatusHistoricoImagem> imagens = new ArrayList<>();
}
