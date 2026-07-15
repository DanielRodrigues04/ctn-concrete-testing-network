package br.com.ctn.controller;

import br.com.ctn.domain.ParametroResistencia;
import br.com.ctn.dto.ParametroResistenciaRequest;
import br.com.ctn.dto.ParametroResistenciaResponse;
import br.com.ctn.dto.ResultadoCalculoResistenciaDTO;
import br.com.ctn.service.ParametroResistenciaService;
import br.com.ctn.service.ResistenciaConcretoService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/parametros-resistencia")
public class ParametroResistenciaController {
    private final ParametroResistenciaService parameterService;
    private final ResistenciaConcretoService calculationService;

    public ParametroResistenciaController(ParametroResistenciaService parameterService,
                                           ResistenciaConcretoService calculationService) {
        this.parameterService = parameterService;
        this.calculationService = calculationService;
    }

    @GetMapping
    public List<ParametroResistenciaResponse> listar() {
        return parameterService.listar().stream().map(ParametroResistenciaResponse::from).toList();
    }

    @GetMapping("/ativo")
    public ParametroResistenciaResponse ativo() {
        return ParametroResistenciaResponse.from(parameterService.buscarAtivo());
    }

    @GetMapping("/{id}")
    public ParametroResistenciaResponse buscar(@PathVariable Long id) {
        return ParametroResistenciaResponse.from(parameterService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<ParametroResistenciaResponse> criar(@Valid @RequestBody ParametroResistenciaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ParametroResistenciaResponse.from(parameterService.criar(request)));
    }

    @PutMapping("/{id}")
    public ParametroResistenciaResponse atualizar(@PathVariable Long id,
                                                    @Valid @RequestBody ParametroResistenciaRequest request) {
        return ParametroResistenciaResponse.from(parameterService.atualizar(id, request));
    }

    @PatchMapping("/{id}/ativar")
    public ParametroResistenciaResponse ativar(@PathVariable Long id) {
        return ParametroResistenciaResponse.from(parameterService.ativar(id, true));
    }

    @PatchMapping("/{id}/inativar")
    public ParametroResistenciaResponse inativar(@PathVariable Long id) {
        return ParametroResistenciaResponse.from(parameterService.ativar(id, false));
    }

    @PatchMapping("/{id}/definir-padrao")
    public ParametroResistenciaResponse definirPadrao(@PathVariable Long id) {
        return ParametroResistenciaResponse.from(parameterService.definirPadrao(id));
    }

    @PostMapping("/simular")
    public ResultadoCalculoResistenciaDTO simular(@Valid @RequestBody SimulacaoRequest request) {
        ParametroResistencia parameter = new ParametroResistencia();
        parameter.setDiametro(request.diametro());
        parameter.setUnidadeDiametro(request.unidadeDiametro());
        parameter.setAltura(new BigDecimal("20"));
        parameter.setUnidadeAltura(br.com.ctn.domain.UnidadeComprimento.CM);
        parameter.setCasasDecimais(request.casasDecimais());
        parameter.setRegraArredondamento(request.regraArredondamento());
        return calculationService.calcular(request.forcaKn(), parameter);
    }

    public record SimulacaoRequest(
            @jakarta.validation.constraints.NotNull(message = "Informe o diâmetro.") @jakarta.validation.constraints.DecimalMin(value = "0.0001", message = "O diâmetro deve ser maior que zero.") BigDecimal diametro,
            @jakarta.validation.constraints.NotNull br.com.ctn.domain.UnidadeComprimento unidadeDiametro,
            @jakarta.validation.constraints.NotNull(message = "Informe a força em kN.") @jakarta.validation.constraints.DecimalMin(value = "0.0", message = "A força não pode ser negativa.") BigDecimal forcaKn,
            @jakarta.validation.constraints.NotNull(message = "Informe as casas decimais.") @jakarta.validation.constraints.Min(value = 0, message = "Use entre 0 e 8 casas decimais.") @jakarta.validation.constraints.Max(value = 8, message = "Use entre 0 e 8 casas decimais.") Integer casasDecimais,
            @jakarta.validation.constraints.NotNull br.com.ctn.domain.RegraArredondamento regraArredondamento) {
    }
}
