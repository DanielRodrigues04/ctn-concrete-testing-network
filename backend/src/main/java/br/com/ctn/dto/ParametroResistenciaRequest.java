package br.com.ctn.dto;

import br.com.ctn.domain.FormatoCorpoProva;
import br.com.ctn.domain.RegraArredondamento;
import br.com.ctn.domain.UnidadeComprimento;
import br.com.ctn.domain.UnidadeForca;
import br.com.ctn.domain.UnidadeResistencia;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ParametroResistenciaRequest(
        @NotBlank(message = "Informe o nome da configuração.") @Size(max = 120, message = "Use no máximo 120 caracteres.") String nome,
        @Size(max = 500) String descricao,
        @NotNull FormatoCorpoProva formatoCorpoProva,
        @NotNull(message = "Informe o diâmetro.") @DecimalMin(value = "0.0001", message = "O diâmetro deve ser maior que zero.") BigDecimal diametro,
        @NotNull UnidadeComprimento unidadeDiametro,
        @NotNull(message = "Informe a altura.") @DecimalMin(value = "0.0001", message = "A altura deve ser maior que zero.") BigDecimal altura,
        @NotNull UnidadeComprimento unidadeAltura,
        @NotNull UnidadeForca unidadeForca,
        @NotNull UnidadeResistencia unidadeResultado,
        @NotNull(message = "Informe a quantidade de casas decimais.") @Min(value = 0, message = "Use entre 0 e 8 casas decimais.") @Max(value = 8, message = "Use entre 0 e 8 casas decimais.") Integer casasDecimais,
        @NotNull RegraArredondamento regraArredondamento,
        @NotNull LocalDate dataInicioVigencia,
        LocalDate dataFimVigencia,
        @NotNull Boolean padrao,
        @NotNull Boolean ativo) {
}
