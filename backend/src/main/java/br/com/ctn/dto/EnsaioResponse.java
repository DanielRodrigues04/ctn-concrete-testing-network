package br.com.ctn.dto;

import br.com.ctn.domain.OrigemNotaFiscal;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EnsaioResponse(
        Long id,
        LocalDate dataRegistro,
        String notaFiscal,
        int idade,
        BigDecimal compressao1Kn,
        BigDecimal compressao2Kn,
        BigDecimal forcaSelecionadaKn,
        BigDecimal mpa,
        OrigemNotaFiscal origem,
        String notaFiscalAnexo) {
}
