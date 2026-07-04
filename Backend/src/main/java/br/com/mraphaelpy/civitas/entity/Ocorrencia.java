package br.com.mraphaelpy.civitas.entity;

import br.com.mraphaelpy.civitas.entity.enums.PlataformaOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.StatusOcorrencia;
import br.com.mraphaelpy.civitas.entity.enums.TipoOcorrencia;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ocorrencias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"descricao"})
@EqualsAndHashCode(of = "id")
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 12, updatable = false)
    private String protocolo;

    @PrePersist
    private void gerarProtocolo() {
        if (this.protocolo == null || this.protocolo.isBlank()) {
            String uid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            this.protocolo = "CIV-" + uid;
        }
    }

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoOcorrencia tipo;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "imagem_dados")
    private byte[] imagemDados;

    @Column(name = "imagem_content_type", length = 100)
    private String imagemContentType;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusOcorrencia status = StatusOcorrencia.ABERTO;

    @Column(name = "telefone_usuario", nullable = false, length = 30)
    private String telefoneUsuario;

    @Column(name = "endereco_aproximado", length = 300)
    private String enderecoAproximado;

    @Enumerated(EnumType.STRING)
    @Column(name = "plataforma", length = 20)
    @Builder.Default
    private PlataformaOcorrencia plataforma = PlataformaOcorrencia.API;

    @Column(name = "cancelado_por", length = 120)
    private String canceladoPor;

    @Column(name = "motivo_cancelamento", length = 500)
    private String motivoCancelamento;

    @Column(name = "data_cancelamento")
    private LocalDateTime dataCancelamento;
}
