package br.com.ctn.service;

import br.com.ctn.domain.ParametroResistencia;
import br.com.ctn.domain.RegraArredondamento;
import br.com.ctn.domain.UnidadeComprimento;
import br.com.ctn.dto.ResultadoCalculoResistenciaDTO;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class ResistenciaConcretoService {
    private static final MathContext CALCULATION_CONTEXT = new MathContext(30, RoundingMode.HALF_UP);
    private static final BigDecimal PI = new BigDecimal("3.141592653589793238462643383279");
    private static final BigDecimal THOUSAND = new BigDecimal("1000");

    public BigDecimal converterParaMm(BigDecimal value, UnidadeComprimento unit) {
        return unit == UnidadeComprimento.CM ? value.multiply(BigDecimal.TEN) : value;
    }

    public ParametroResistencia calcularGeometria(ParametroResistencia parameter) {
        BigDecimal diameterMm = converterParaMm(parameter.getDiametro(), parameter.getUnidadeDiametro());
        BigDecimal area = PI.multiply(diameterMm.pow(2), CALCULATION_CONTEXT)
                .divide(BigDecimal.valueOf(4), CALCULATION_CONTEXT);
        parameter.setDiametroMm(diameterMm);
        parameter.setAreaMm2(area.setScale(6, RoundingMode.HALF_UP));
        parameter.setFatorDivisor(area.divide(THOUSAND, CALCULATION_CONTEXT).setScale(8, RoundingMode.HALF_UP));
        return parameter;
    }

    public ResultadoCalculoResistenciaDTO calcular(BigDecimal forcaKn, ParametroResistencia parameter) {
        if (forcaKn == null || forcaKn.signum() < 0) {
            throw new IllegalArgumentException("A força deve ser zero ou maior.");
        }
        calcularGeometria(parameter);
        BigDecimal forcaNewton = forcaKn.multiply(THOUSAND, CALCULATION_CONTEXT);
        BigDecimal mpa = forcaNewton.divide(parameter.getAreaMm2(), CALCULATION_CONTEXT);
        RoundingMode roundingMode = toRoundingMode(parameter.getRegraArredondamento());
        BigDecimal finalValue = mpa.setScale(parameter.getCasasDecimais(), roundingMode);
        String formula = "MPa = (" + forcaKn.toPlainString() + " × 1000) ÷ "
                + parameter.getAreaMm2().toPlainString();
        return new ResultadoCalculoResistenciaDTO(parameter.getDiametroMm(), parameter.getAreaMm2(),
                parameter.getFatorDivisor(), forcaKn, forcaNewton, mpa, finalValue,
                parameter.getCasasDecimais(), parameter.getRegraArredondamento().name(), formula);
    }

    public RoundingMode toRoundingMode(RegraArredondamento rule) {
        return switch (rule) {
            case HALF_UP -> RoundingMode.HALF_UP;
            case HALF_EVEN -> RoundingMode.HALF_EVEN;
            case DOWN -> RoundingMode.DOWN;
            case UP -> RoundingMode.UP;
        };
    }
}
