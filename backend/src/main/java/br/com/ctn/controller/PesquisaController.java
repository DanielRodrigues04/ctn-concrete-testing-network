package br.com.ctn.controller;

import br.com.ctn.domain.CorpoDeProva;
import br.com.ctn.domain.IdadeRompimento;
import br.com.ctn.domain.OrigemNotaFiscal;
import br.com.ctn.domain.StatusDiario;
import br.com.ctn.repository.CorpoDeProvaRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.math.BigDecimal;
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
            @RequestParam(required = false) IdadeRompimento idade,
            @RequestParam(required = false) OrigemNotaFiscal origem,
            @RequestParam(required = false) BigDecimal mpaMinima,
            @RequestParam(required = false) BigDecimal mpaMaxima,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "dataRegistro") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String sortField = switch (sort) {
            case "notaFiscal" -> "notaFiscal";
            case "mpa" -> "mpaFinal";
            case "idade" -> "idade";
            default -> "dataRegistro";
        };
        Sort sortOrder = "asc".equalsIgnoreCase(direction)
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), sortOrder);
        return repository.findAll((root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();
            if (dataInicial != null) predicates.add(builder.greaterThanOrEqualTo(root.get("dataRegistro"), dataInicial));
            if (dataFinal != null) predicates.add(builder.lessThanOrEqualTo(root.get("dataRegistro"), dataFinal));
            if (notaFiscal != null && !notaFiscal.isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("notaFiscal")), "%" + notaFiscal.toLowerCase() + "%"));
            }
            if (idade != null) predicates.add(builder.equal(root.get("idade"), idade));
            if (origem != null) predicates.add(builder.equal(root.get("origemNotaFiscal"), origem));
            if (mpaMinima != null) predicates.add(builder.greaterThanOrEqualTo(root.get("mpaFinal"), mpaMinima));
            if (mpaMaxima != null) predicates.add(builder.lessThanOrEqualTo(root.get("mpaFinal"), mpaMaxima));
            if ("ABERTO".equalsIgnoreCase(status) || "FECHADO".equalsIgnoreCase(status)) {
                predicates.add(builder.equal(root.get("diarioAmbiental").get("status"), StatusDiario.valueOf(status.toUpperCase())));
            }
            if ("VALIDO".equalsIgnoreCase(status)) predicates.add(builder.isNotNull(root.get("mpaFinal")));
            if ("INVALIDO".equalsIgnoreCase(status)) predicates.add(builder.isNull(root.get("mpaFinal")));
            return builder.and(predicates.toArray(Predicate[]::new));
        }, pageable).map(this::toResponse);
    }

    private Map<String, Object> toResponse(CorpoDeProva corpo) {
        return Map.of("id", corpo.getId(), "diarioId", corpo.getDiarioAmbiental().getId(), "dataRegistro", corpo.getDataRegistro(), "notaFiscal", corpo.getNotaFiscal(),
                "idade", corpo.getIdade().getDias(), "mpa", corpo.getMpaFinal(), "origem", corpo.getOrigemNotaFiscal());
    }
}
