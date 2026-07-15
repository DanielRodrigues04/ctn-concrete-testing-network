package br.com.ctn.service;

import br.com.ctn.domain.CorpoDeProva;
import br.com.ctn.repository.CorpoDeProvaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

@Service
public class RelatorioService {
    private final CorpoDeProvaRepository repository;

    public RelatorioService(CorpoDeProvaRepository repository) {
        this.repository = repository;
    }

    public List<CorpoDeProva> listar(LocalDate inicio, LocalDate fim) {
        return repository.findAll((root, query, builder) ->
                builder.between(root.get("dataRegistro"), inicio, fim),
                Sort.by(Sort.Direction.DESC, "dataRegistro"));
    }

    public Map<String, Object> resumo(LocalDate inicio, LocalDate fim, BigDecimal limiteMpa) {
        List<CorpoDeProva> ensaios = listar(inicio, fim);
        List<BigDecimal> valores = ensaios.stream().map(CorpoDeProva::getMpaFinal).toList();
        BigDecimal media = valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, valores.size())), 4, RoundingMode.HALF_UP);
        Map<String, Long> porIdade = ensaios.stream().collect(java.util.stream.Collectors.groupingBy(
                item -> String.valueOf(item.getIdade().getDias()), LinkedHashMap::new, java.util.stream.Collectors.counting()));
        Map<String, Long> porNota = ensaios.stream().collect(java.util.stream.Collectors.groupingBy(
                CorpoDeProva::getNotaFiscal, LinkedHashMap::new, java.util.stream.Collectors.counting()));
        long abaixoDoLimite = limiteMpa == null ? 0 : valores.stream().filter(value -> value.compareTo(limiteMpa) < 0).count();
        return Map.of("quantidadeEnsaios", ensaios.size(), "mediaMpa", media,
                "maiorMpa", valores.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
                "menorMpa", valores.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
                "porIdade", porIdade, "porNotaFiscal", porNota, "abaixoDoLimite", abaixoDoLimite);
    }
}
