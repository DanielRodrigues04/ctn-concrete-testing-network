package br.com.ctn.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "parametro_resistencia", indexes = {
        @Index(name = "ix_param_res_ativo", columnList = "ativo"),
        @Index(name = "ix_param_res_padrao", columnList = "padrao"),
        @Index(name = "ix_param_res_inicio", columnList = "data_inicio_vigencia"),
        @Index(name = "ix_param_res_fim", columnList = "data_fim_vigencia")
})
public class ParametroResistencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;
    @Column(length = 500)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "formato_corpo_prova", nullable = false, length = 20)
    private FormatoCorpoProva formatoCorpoProva;
    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal diametro;
    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_diametro", nullable = false, length = 10)
    private UnidadeComprimento unidadeDiametro;
    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal altura;
    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_altura", nullable = false, length = 10)
    private UnidadeComprimento unidadeAltura;
    @Column(name = "diametro_mm", nullable = false, precision = 16, scale = 6)
    private BigDecimal diametroMm;
    @Column(name = "area_mm2", nullable = false, precision = 18, scale = 6)
    private BigDecimal areaMm2;
    @Column(name = "fator_divisor", nullable = false, precision = 18, scale = 8)
    private BigDecimal fatorDivisor;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_forca", nullable = false, length = 10)
    private UnidadeForca unidadeForca;
    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_resultado", nullable = false, length = 10)
    private UnidadeResistencia unidadeResultado;
    @Column(name = "casas_decimais", nullable = false)
    private Integer casasDecimais;
    @Enumerated(EnumType.STRING)
    @Column(name = "regra_arredondamento", nullable = false, length = 20)
    private RegraArredondamento regraArredondamento;
    @Column(name = "data_inicio_vigencia", nullable = false)
    private LocalDate dataInicioVigencia;
    @Column(name = "data_fim_vigencia")
    private LocalDate dataFimVigencia;
    @Column(nullable = false)
    private Boolean padrao;
    @Column(nullable = false)
    private Boolean ativo;
    @Column(name = "versao_configuracao", nullable = false)
    private Integer versaoConfiguracao;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;

    @PrePersist
    void prePersist() { createdAt = Instant.now(); updatedAt = createdAt; }

    @PreUpdate
    void preUpdate() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String value) { nome = value; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String value) { descricao = value; }
    public FormatoCorpoProva getFormatoCorpoProva() { return formatoCorpoProva; }
    public void setFormatoCorpoProva(FormatoCorpoProva value) { formatoCorpoProva = value; }
    public BigDecimal getDiametro() { return diametro; }
    public void setDiametro(BigDecimal value) { diametro = value; }
    public UnidadeComprimento getUnidadeDiametro() { return unidadeDiametro; }
    public void setUnidadeDiametro(UnidadeComprimento value) { unidadeDiametro = value; }
    public BigDecimal getAltura() { return altura; }
    public void setAltura(BigDecimal value) { altura = value; }
    public UnidadeComprimento getUnidadeAltura() { return unidadeAltura; }
    public void setUnidadeAltura(UnidadeComprimento value) { unidadeAltura = value; }
    public BigDecimal getDiametroMm() { return diametroMm; }
    public void setDiametroMm(BigDecimal value) { diametroMm = value; }
    public BigDecimal getAreaMm2() { return areaMm2; }
    public void setAreaMm2(BigDecimal value) { areaMm2 = value; }
    public BigDecimal getFatorDivisor() { return fatorDivisor; }
    public void setFatorDivisor(BigDecimal value) { fatorDivisor = value; }
    public UnidadeForca getUnidadeForca() { return unidadeForca; }
    public void setUnidadeForca(UnidadeForca value) { unidadeForca = value; }
    public UnidadeResistencia getUnidadeResultado() { return unidadeResultado; }
    public void setUnidadeResultado(UnidadeResistencia value) { unidadeResultado = value; }
    public Integer getCasasDecimais() { return casasDecimais; }
    public void setCasasDecimais(Integer value) { casasDecimais = value; }
    public RegraArredondamento getRegraArredondamento() { return regraArredondamento; }
    public void setRegraArredondamento(RegraArredondamento value) { regraArredondamento = value; }
    public LocalDate getDataInicioVigencia() { return dataInicioVigencia; }
    public void setDataInicioVigencia(LocalDate value) { dataInicioVigencia = value; }
    public LocalDate getDataFimVigencia() { return dataFimVigencia; }
    public void setDataFimVigencia(LocalDate value) { dataFimVigencia = value; }
    public Boolean getPadrao() { return padrao; }
    public void setPadrao(Boolean value) { padrao = value; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean value) { ativo = value; }
    public Integer getVersaoConfiguracao() { return versaoConfiguracao; }
    public void setVersaoConfiguracao(Integer value) { versaoConfiguracao = value; }
}
