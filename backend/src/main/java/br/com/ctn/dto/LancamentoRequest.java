package br.com.ctn.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record LancamentoRequest(
        Long version,
        @NotNull LocalDate dataRegistro,
        @NotNull BigDecimal temperaturaMinima,
        @NotNull BigDecimal temperaturaMaxima,
        @NotNull Boolean chuva,
        @NotEmpty List<@Valid EnsaioRequest> ensaios) {
}
