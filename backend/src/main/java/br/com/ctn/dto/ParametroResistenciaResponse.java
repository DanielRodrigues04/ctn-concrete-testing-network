package br.com.ctn.dto;

import br.com.ctn.domain.ParametroResistencia;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ParametroResistenciaResponse(
        Long id,
        String nome,
        String descricao,
        String formatoCorpoProva,
        BigDecimal diametro,
        String unidadeDiametro,
        BigDecimal altura,
        String unidadeAltura,
        BigDecimal diametroMm,
        BigDecimal areaMm2,
        BigDecimal fatorDivisor,
        String unidadeForca,
        String unidadeResultado,
        Integer casasDecimais,
        String regraArredondamento,
        LocalDate dataInicioVigencia,
        LocalDate dataFimVigencia,
        Boolean padrao,
        Boolean ativo,
        Integer versaoConfiguracao) {

    public static ParametroResistenciaResponse from(ParametroResistencia parameter) {
        return new ParametroResistenciaResponse(
                parameter.getId(), parameter.getNome(), parameter.getDescricao(),
                parameter.getFormatoCorpoProva().name(), parameter.getDiametro(), parameter.getUnidadeDiametro().name(),
                parameter.getAltura(), parameter.getUnidadeAltura().name(), parameter.getDiametroMm(),
                parameter.getAreaMm2(), parameter.getFatorDivisor(), parameter.getUnidadeForca().name(),
                parameter.getUnidadeResultado().name(), parameter.getCasasDecimais(),
                parameter.getRegraArredondamento().name(), parameter.getDataInicioVigencia(),
                parameter.getDataFimVigencia(), parameter.getPadrao(), parameter.getAtivo(),
                parameter.getVersaoConfiguracao());
    }
}
