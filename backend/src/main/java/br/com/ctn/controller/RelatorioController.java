package br.com.ctn.controller;

import br.com.ctn.domain.CorpoDeProva;
import br.com.ctn.service.RelatorioService;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/relatorios")
public class RelatorioController {
    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @GetMapping("/resumo")
    public Map<String, Object> resumo(@RequestParam LocalDate inicio, @RequestParam LocalDate fim,
                                      @RequestParam(required = false) BigDecimal limiteMpa) {
        return service.resumo(inicio, fim, limiteMpa);
    }

    @GetMapping(value = "/exportar", produces = "text/csv")
    public ResponseEntity<byte[]> csv(@RequestParam LocalDate inicio, @RequestParam LocalDate fim) {
        return file("relatorio-ctn.csv", "text/csv; charset=UTF-8", csvContent(service.listar(inicio, fim)));
    }

    @GetMapping(value = "/exportar.xlsx", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> excel(@RequestParam LocalDate inicio, @RequestParam LocalDate fim) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Ensaios");
            Row header = sheet.createRow(0);
            String[] columns = {"Data", "Nota fiscal", "Idade", "Compressão 1 kN", "Compressão 2 kN", "MPa", "Origem"};
            for (int column = 0; column < columns.length; column++) header.createCell(column).setCellValue(columns[column]);
            int rowIndex = 1;
            for (CorpoDeProva item : service.listar(inicio, fim)) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(item.getDataRegistro().toString());
                row.createCell(1).setCellValue(item.getNotaFiscal());
                row.createCell(2).setCellValue(item.getIdade().getDias());
                row.createCell(3).setCellValue(item.getCompressao1Kn().doubleValue());
                row.createCell(4).setCellValue(item.getCompressao2Kn() == null ? 0 : item.getCompressao2Kn().doubleValue());
                row.createCell(5).setCellValue(item.getMpaFinal().doubleValue());
                row.createCell(6).setCellValue(item.getOrigemNotaFiscal().name());
            }
            workbook.write(output);
            return file("relatorio-ctn.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", output.toByteArray());
        }
    }

    @GetMapping(value = "/exportar.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@RequestParam LocalDate inicio, @RequestParam LocalDate fim) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, output);
        document.open();
        document.add(new Paragraph("CTN - Relatório de ensaios"));
        document.add(new Paragraph("Período: " + inicio + " até " + fim));
        for (CorpoDeProva item : service.listar(inicio, fim)) {
            document.add(new Paragraph(item.getDataRegistro() + " | NF " + item.getNotaFiscal()
                    + " | " + item.getIdade().getDias() + " dias | " + item.getMpaFinal() + " MPa"));
        }
        document.close();
        return file("relatorio-ctn.pdf", MediaType.APPLICATION_PDF_VALUE, output.toByteArray());
    }

    private String csvContent(List<CorpoDeProva> ensaios) {
        StringBuilder content = new StringBuilder("Data;Nota fiscal;Idade;Compressão 1 kN;Compressão 2 kN;MPa;Origem\n");
        for (CorpoDeProva item : ensaios) {
            content.append(item.getDataRegistro()).append(';').append(item.getNotaFiscal()).append(';')
                    .append(item.getIdade().getDias()).append(';').append(item.getCompressao1Kn()).append(';')
                    .append(item.getCompressao2Kn() == null ? "" : item.getCompressao2Kn()).append(';')
                    .append(item.getMpaFinal()).append(';').append(item.getOrigemNotaFiscal()).append('\n');
        }
        return "\uFEFF" + content;
    }

    private ResponseEntity<byte[]> file(String name, String contentType, String content) {
        return file(name, contentType, content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private ResponseEntity<byte[]> file(String name, String contentType, byte[] content) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentDisposition(ContentDisposition.attachment().filename(name).build());
        return ResponseEntity.ok().headers(headers).body(content);
    }
}
