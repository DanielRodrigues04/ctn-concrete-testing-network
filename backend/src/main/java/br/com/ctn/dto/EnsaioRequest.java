package br.com.ctn.dto;

import br.com.ctn.domain.IdadeRompimento;
import br.com.ctn.domain.OrigemNotaFiscal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EnsaioRequest(
        @NotNull LocalDate dataRegistro,
        @NotBlank @Size(max = 80) String notaFiscal,
        @Size(max = 255) String notaFiscalAnexo,
        @NotNull IdadeRompimento idade,
        @NotNull @DecimalMin("0.0") BigDecimal compressao1Kn,
        @DecimalMin("0.0") BigDecimal compressao2Kn,
        @NotNull OrigemNotaFiscal origemNotaFiscal) {
}
