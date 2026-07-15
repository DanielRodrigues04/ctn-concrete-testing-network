package br.com.ctn.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "historico_diario")
public class HistoricoDiario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "diario_id", nullable = false)
    private Long diarioId;

    @Column(nullable = false, length = 20)
    private String acao;

    @Column(nullable = false)
    private Long versao;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    public void setDiarioId(Long value) { diarioId = value; }
    public void setAcao(String value) { acao = value; }
    public void setVersao(Long value) { versao = value; }
    public void setDescricao(String value) { descricao = value; }
    public Long getId() { return id; }
    public Long getDiarioId() { return diarioId; }
    public String getAcao() { return acao; }
    public Long getVersao() { return versao; }
    public String getDescricao() { return descricao; }
    public Instant getCreatedAt() { return createdAt; }
}
