package br.com.ctn.dto;

import java.math.BigDecimal;

public record ResultadoCalculoResistenciaDTO(
        BigDecimal diametroMm,
        BigDecimal areaMm2,
        BigDecimal fatorDivisor,
        BigDecimal forcaKn,
        BigDecimal forcaNewton,
        BigDecimal mpaSemArredondamento,
        BigDecimal mpaFinal,
        Integer casasDecimais,
        String regraArredondamento,
        String formulaAplicada) {
}
