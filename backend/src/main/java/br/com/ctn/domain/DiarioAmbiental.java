package br.com.ctn.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "diario_ambiental", uniqueConstraints = @UniqueConstraint(
        name = "uk_diario_data", columnNames = "data_registro"))
public class DiarioAmbiental {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_registro", nullable = false)
    private LocalDate dataRegistro;

    @Column(name = "temperatura_minima", nullable = false, precision = 8, scale = 2)
    private BigDecimal temperaturaMinima;

    @Column(name = "temperatura_maxima", nullable = false, precision = 8, scale = 2)
    private BigDecimal temperaturaMaxima;

    @Column(nullable = false)
    private Boolean chuva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusDiario status;

    @OneToMany(mappedBy = "diarioAmbiental", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CorpoDeProva> corposDeProva = new ArrayList<>();

    @Version
    private Long version;
    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        if (status == null) status = StatusDiario.FECHADO;
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public LocalDate getDataRegistro() { return dataRegistro; }
    public void setDataRegistro(LocalDate value) { dataRegistro = value; }
    public BigDecimal getTemperaturaMinima() { return temperaturaMinima; }
    public void setTemperaturaMinima(BigDecimal value) { temperaturaMinima = value; }
    public BigDecimal getTemperaturaMaxima() { return temperaturaMaxima; }
    public void setTemperaturaMaxima(BigDecimal value) { temperaturaMaxima = value; }
    public Boolean getChuva() { return chuva; }
    public void setChuva(Boolean value) { chuva = value; }
    public StatusDiario getStatus() { return status; }
    public void setStatus(StatusDiario value) { status = value; }
    public List<CorpoDeProva> getCorposDeProva() { return corposDeProva; }
}
