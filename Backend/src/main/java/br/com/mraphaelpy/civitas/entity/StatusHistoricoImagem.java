package br.com.mraphaelpy.civitas.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "status_historico_imagem")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StatusHistoricoImagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_historico_id", nullable = false)
    private StatusHistorico statusHistorico;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "imagem_dados", nullable = false)
    private byte[] imagemDados;

    @Column(name = "imagem_content_type", length = 100)
    private String imagemContentType;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;
}
