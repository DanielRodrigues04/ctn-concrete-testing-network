package br.com.ctn.controller;

import br.com.ctn.domain.CorpoDeProva;
import br.com.ctn.repository.CorpoDeProvaRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ensaios")
public class PesquisaController {
    private final CorpoDeProvaRepository repository;

    public PesquisaController(CorpoDeProvaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Page<Map<String, Object>> pesquisar(
            @RequestParam(required = false) LocalDate dataInicial,
            @RequestParam(required = false) LocalDate dataFinal,
            @RequestParam(required = false) String notaFiscal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("dataRegistro").descending());
        return repository.findAll((root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();
            if (dataInicial != null) predicates.add(builder.greaterThanOrEqualTo(root.get("dataRegistro"), dataInicial));
            if (dataFinal != null) predicates.add(builder.lessThanOrEqualTo(root.get("dataRegistro"), dataFinal));
            if (notaFiscal != null && !notaFiscal.isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("notaFiscal")), "%" + notaFiscal.toLowerCase() + "%"));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        }, pageable).map(this::toResponse);
    }

    private Map<String, Object> toResponse(CorpoDeProva corpo) {
        return Map.of("id", corpo.getId(), "dataRegistro", corpo.getDataRegistro(), "notaFiscal", corpo.getNotaFiscal(),
                "idade", corpo.getIdade().getDias(), "mpa", corpo.getMpaFinal(), "origem", corpo.getOrigemNotaFiscal());
    }
}
