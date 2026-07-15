package br.com.ctn.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "corpo_de_prova", indexes = {
        @Index(name = "ix_cp_data", columnList = "data_registro"),
        @Index(name = "ix_cp_nf", columnList = "nota_fiscal"),
        @Index(name = "ix_cp_idade", columnList = "idade"),
        @Index(name = "ix_cp_origem", columnList = "origem")
})
public class CorpoDeProva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "diario_id", nullable = false)
    private DiarioAmbiental diarioAmbiental;

    @Column(name = "data_registro", nullable = false)
    private LocalDate dataRegistro;

    @Column(name = "nota_fiscal", nullable = false, length = 80)
    private String notaFiscal;

    @Column(name = "nota_fiscal_anexo", length = 255)
    private String notaFiscalAnexo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IdadeRompimento idade;

    @Column(name = "compressao1_kn", nullable = false, precision = 12, scale = 4)
    private BigDecimal compressao1Kn;

    @Column(name = "compressao2_kn", precision = 12, scale = 4)
    private BigDecimal compressao2Kn;

    @Column(name = "forca_selecionada_kn", nullable = false, precision = 12, scale = 4)
    private BigDecimal forcaRupturaSelecionadaKn;

    @Column(name = "mpa_final", nullable = false, precision = 12, scale = 4)
    private BigDecimal mpaFinal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parametro_resistencia_id")
    private ParametroResistencia parametroResistencia;

    @Column(name = "parametro_versao", precision = 10)
    private Integer parametroVersao;
    @Column(name = "parametro_diametro_mm", precision = 16, scale = 6)
    private BigDecimal parametroDiametroMm;
    @Column(name = "parametro_area_mm2", precision = 18, scale = 6)
    private BigDecimal parametroAreaMm2;
    @Column(name = "parametro_fator_divisor", precision = 18, scale = 8)
    private BigDecimal parametroFatorDivisor;
    @Column(name = "parametro_casas_decimais")
    private Integer parametroCasasDecimais;
    @Enumerated(EnumType.STRING)
    @Column(name = "parametro_regra_arredondamento", length = 20)
    private RegraArredondamento parametroRegraArredondamento;

    @Enumerated(EnumType.STRING)
    @Column(name = "origem", nullable = false, length = 20)
    private OrigemNotaFiscal origemNotaFiscal;

    private Instant createdAt;
    private Instant updatedAt;

    @Version
    private Long version;

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public DiarioAmbiental getDiarioAmbiental() { return diarioAmbiental; }
    public void setDiarioAmbiental(DiarioAmbiental value) { diarioAmbiental = value; }
    public LocalDate getDataRegistro() { return dataRegistro; }
    public void setDataRegistro(LocalDate value) { dataRegistro = value; }
    public String getNotaFiscal() { return notaFiscal; }
    public void setNotaFiscal(String value) { notaFiscal = value; }
    public String getNotaFiscalAnexo() { return notaFiscalAnexo; }
    public void setNotaFiscalAnexo(String value) { notaFiscalAnexo = value; }
    public IdadeRompimento getIdade() { return idade; }
    public void setIdade(IdadeRompimento value) { idade = value; }
    public BigDecimal getCompressao1Kn() { return compressao1Kn; }
    public void setCompressao1Kn(BigDecimal value) { compressao1Kn = value; }
    public BigDecimal getCompressao2Kn() { return compressao2Kn; }
    public void setCompressao2Kn(BigDecimal value) { compressao2Kn = value; }
    public BigDecimal getForcaRupturaSelecionadaKn() { return forcaRupturaSelecionadaKn; }
    public void setForcaRupturaSelecionadaKn(BigDecimal value) { forcaRupturaSelecionadaKn = value; }
    public BigDecimal getMpaFinal() { return mpaFinal; }
    public void setMpaFinal(BigDecimal value) { mpaFinal = value; }
    public ParametroResistencia getParametroResistencia() { return parametroResistencia; }
    public void setParametroResistencia(ParametroResistencia value) { parametroResistencia = value; }
    public Integer getParametroVersao() { return parametroVersao; }
    public void setParametroVersao(Integer value) { parametroVersao = value; }
    public void setParametroDiametroMm(BigDecimal value) { parametroDiametroMm = value; }
    public void setParametroAreaMm2(BigDecimal value) { parametroAreaMm2 = value; }
    public void setParametroFatorDivisor(BigDecimal value) { parametroFatorDivisor = value; }
    public void setParametroCasasDecimais(Integer value) { parametroCasasDecimais = value; }
    public void setParametroRegraArredondamento(RegraArredondamento value) { parametroRegraArredondamento = value; }
    public OrigemNotaFiscal getOrigemNotaFiscal() { return origemNotaFiscal; }
    public void setOrigemNotaFiscal(OrigemNotaFiscal value) { origemNotaFiscal = value; }
}
