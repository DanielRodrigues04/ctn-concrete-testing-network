package br.com.ctn.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.com.ctn.domain.FormatoCorpoProva;
import br.com.ctn.domain.ParametroResistencia;
import br.com.ctn.domain.RegraArredondamento;
import br.com.ctn.domain.UnidadeComprimento;
import br.com.ctn.domain.UnidadeForca;
import br.com.ctn.domain.UnidadeResistencia;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ResistenciaConcretoServiceTest {
    private final ResistenciaConcretoService service = new ResistenciaConcretoService();

    @Test
    void calcula279KnComCorpo10Cm() {
        ParametroResistencia parameter = new ParametroResistencia();
        parameter.setFormatoCorpoProva(FormatoCorpoProva.CILINDRICO);
        parameter.setDiametro(new BigDecimal("10"));
        parameter.setUnidadeDiametro(UnidadeComprimento.CM);
        parameter.setAltura(new BigDecimal("20"));
        parameter.setUnidadeAltura(UnidadeComprimento.CM);
        parameter.setUnidadeForca(UnidadeForca.KN);
        parameter.setUnidadeResultado(UnidadeResistencia.MPA);
        parameter.setCasasDecimais(2);
        parameter.setRegraArredondamento(RegraArredondamento.HALF_UP);

        var result = service.calcular(new BigDecimal("279"), parameter);

        assertEquals(new BigDecimal("100"), result.diametroMm());
        assertEquals(new BigDecimal("7853.981634"), result.areaMm2());
        assertEquals(new BigDecimal("35.52"), result.mpaFinal());
    }
}
