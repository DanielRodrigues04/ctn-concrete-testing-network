package br.com.ctn.controller;

import br.com.ctn.repository.CorpoDeProvaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/relatorios")
public class RelatorioController {
    private final CorpoDeProvaRepository repository;

    public RelatorioController(CorpoDeProvaRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/resumo")
    public Map<String, Object> resumo(@RequestParam LocalDate inicio, @RequestParam LocalDate fim) {
        var ensaios = repository.findAll((root, query, builder) -> builder.between(root.get("dataRegistro"), inicio, fim));
        List<BigDecimal> valores = ensaios.stream().map(corpo -> corpo.getMpaFinal()).toList();
        BigDecimal media = valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, valores.size())), 4, RoundingMode.HALF_UP);
        return Map.of("quantidadeEnsaios", ensaios.size(), "mediaMpa", media,
                "maiorMpa", valores.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
                "menorMpa", valores.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO));
    }
}
