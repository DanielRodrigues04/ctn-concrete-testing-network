package br.com.ctn.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Contrato provisório: sem URL/token fornecidos, retorna lista vazia para o fallback manual. */
@RestController
@RequestMapping("/api/v1/notas-fiscais")
public class NotaFiscalController {
    @GetMapping
    public List<Map<String, String>> consultar(@RequestParam LocalDate data) {
        return List.of();
    }
}
