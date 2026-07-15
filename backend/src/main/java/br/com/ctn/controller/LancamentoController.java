package br.com.ctn.controller;

import br.com.ctn.domain.DiarioAmbiental;
import br.com.ctn.dto.EnsaioResponse;
import br.com.ctn.dto.LancamentoRequest;
import br.com.ctn.dto.ResistenciaResponse;
import br.com.ctn.dto.ResultadoCalculoResistenciaDTO;
import br.com.ctn.service.ParametroResistenciaService;
import br.com.ctn.service.ResistenciaConcretoService;
import br.com.ctn.service.LancamentoService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class LancamentoController {
    private final LancamentoService lancamentoService;
    private final ResistenciaConcretoService calculoService;
    private final ParametroResistenciaService parametroService;

    public LancamentoController(LancamentoService lancamentoService, ResistenciaConcretoService calculoService,
                                ParametroResistenciaService parametroService) {
        this.lancamentoService = lancamentoService;
        this.calculoService = calculoService;
        this.parametroService = parametroService;
    }

    @PostMapping("/diarios")
    public ResponseEntity<Map<String, Object>> criar(@Valid @RequestBody LancamentoRequest request) {
        Long id = lancamentoService.salvar(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", id, "message", "Lançamento salvo com sucesso."));
    }

    @GetMapping("/diarios/{data}")
    public DiarioResponse consultar(@PathVariable LocalDate data) {
        return DiarioResponse.from(lancamentoService.buscar(data));
    }

    @PutMapping("/diarios/{id}")
    public ResponseEntity<Void> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody LancamentoRequest request) {
        lancamentoService.atualizar(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/diarios/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        lancamentoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/calculos/resistencia")
    public ResultadoCalculoResistenciaDTO calcular(@RequestBody Map<String, Object> body) {
        return calculoService.calcular(new BigDecimal(body.get("compressaoKn").toString()), parametroService.buscarAtivo());
    }

    public record DiarioResponse(
            LocalDate dataRegistro,
            BigDecimal temperaturaMinima,
            BigDecimal temperaturaMaxima,
            Boolean chuva,
            List<EnsaioResponse> ensaios) {
        static DiarioResponse from(DiarioAmbiental diario) {
            List<EnsaioResponse> ensaios = diario.getCorposDeProva().stream()
                    .map(corpo -> new EnsaioResponse(
                            corpo.getId(), corpo.getDataRegistro(), corpo.getNotaFiscal(), corpo.getIdade().getDias(),
                            corpo.getCompressao1Kn(), corpo.getCompressao2Kn(), corpo.getForcaRupturaSelecionadaKn(),
                            corpo.getMpaFinal(), corpo.getOrigemNotaFiscal()))
                    .toList();
            return new DiarioResponse(diario.getDataRegistro(), diario.getTemperaturaMinima(),
                    diario.getTemperaturaMaxima(), diario.getChuva(), ensaios);
        }
    }
}
