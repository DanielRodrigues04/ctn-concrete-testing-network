package br.com.ctn.service;

import br.com.ctn.domain.CorpoDeProva;
import br.com.ctn.domain.DiarioAmbiental;
import br.com.ctn.domain.IdadeRompimento;
import br.com.ctn.dto.LancamentoRequest;
import br.com.ctn.repository.DiarioRepository;
import br.com.ctn.domain.HistoricoDiario;
import br.com.ctn.domain.StatusDiario;
import br.com.ctn.repository.HistoricoDiarioRepository;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import jakarta.persistence.OptimisticLockException;
import org.springframework.stereotype.Service;

@Service
public class LancamentoService {
    private final DiarioRepository diarios;
    private final ResistenciaConcretoService calculo;
    private final ParametroResistenciaService parametroService;
    private final HistoricoDiarioRepository historicos;

    public LancamentoService(DiarioRepository diarios, ResistenciaConcretoService calculo,
                             ParametroResistenciaService parametroService,
                             HistoricoDiarioRepository historicos) {
        this.diarios = diarios;
        this.calculo = calculo;
        this.parametroService = parametroService;
        this.historicos = historicos;
    }

    @Transactional
    public Long salvar(LancamentoRequest request) {
        if (request.temperaturaMinima().compareTo(request.temperaturaMaxima()) > 0) {
            throw new IllegalArgumentException("A temperatura mínima não pode ser maior que a máxima.");
        }
        if (diarios.findByDataRegistro(request.dataRegistro()).isPresent()) {
            throw new IllegalStateException("Já existe lançamento para esta data.");
        }

        DiarioAmbiental diario = new DiarioAmbiental();
        diario.setDataRegistro(request.dataRegistro());
        diario.setTemperaturaMinima(request.temperaturaMinima());
        diario.setTemperaturaMaxima(request.temperaturaMaxima());
        diario.setChuva(request.chuva());

        request.ensaios().forEach(ensaio -> adicionarEnsaio(diario, ensaio));
        DiarioAmbiental saved = diarios.save(diario);
        registrarHistorico(saved, "CRIACAO", "Lançamento criado com " + saved.getCorposDeProva().size() + " ensaio(s).");
        return saved.getId();
    }

    @Transactional
    public void atualizar(Long id, LancamentoRequest request) {
        DiarioAmbiental diario = diarios.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Lançamento não encontrado."));
        if (request.version() != null && !request.version().equals(diario.getVersion())) {
            throw new OptimisticLockException("O lançamento foi alterado por outro usuário.");
        }
        validarTemperaturas(request);
        if (diarios.existsByDataRegistroAndIdNot(request.dataRegistro(), id)) {
            throw new IllegalStateException("Já existe lançamento para esta data.");
        }

        diario.setDataRegistro(request.dataRegistro());
        diario.setTemperaturaMinima(request.temperaturaMinima());
        diario.setTemperaturaMaxima(request.temperaturaMaxima());
        diario.setChuva(request.chuva());
        diario.getCorposDeProva().clear();
        request.ensaios().forEach(ensaio -> adicionarEnsaio(diario, ensaio));
        diarios.save(diario);
        registrarHistorico(diario, "EDICAO", "Lançamento e ensaios atualizados.");
    }

    @Transactional
    public void excluir(Long id) {
        if (!diarios.existsById(id)) {
            throw new NoSuchElementException("Lançamento não encontrado.");
        }
        registrarHistorico(diarios.findById(id).orElseThrow(), "EXCLUSAO", "Lançamento excluído.");
        diarios.deleteById(id);
    }

    @Transactional
    public void reabrir(Long id) {
        DiarioAmbiental diario = diarios.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Lançamento não encontrado."));
        diario.setStatus(StatusDiario.ABERTO);
        diarios.save(diario);
        registrarHistorico(diario, "REABERTURA", "Lançamento reaberto para edição.");
    }

    private void adicionarEnsaio(DiarioAmbiental diario, br.com.ctn.dto.EnsaioRequest request) {
        BigDecimal forcaSelecionada = request.compressao2Kn() == null
                ? request.compressao1Kn()
                : request.compressao1Kn().max(request.compressao2Kn());
        CorpoDeProva corpo = new CorpoDeProva();
        corpo.setDiarioAmbiental(diario);
        corpo.setDataRegistro(request.dataRegistro());
        corpo.setNotaFiscal(request.notaFiscal().trim());
        corpo.setNotaFiscalAnexo(request.notaFiscalAnexo());
        corpo.setIdade(request.idade());
        corpo.setCompressao1Kn(request.compressao1Kn());
        corpo.setCompressao2Kn(request.compressao2Kn());
        corpo.setForcaRupturaSelecionadaKn(forcaSelecionada);
        var parametro = parametroService.buscarAtivo();
        var resultado = calculo.calcular(forcaSelecionada, parametro);
        corpo.setMpaFinal(resultado.mpaFinal());
        corpo.setParametroResistencia(parametro);
        corpo.setParametroVersao(parametro.getVersaoConfiguracao());
        corpo.setParametroDiametroMm(resultado.diametroMm());
        corpo.setParametroAreaMm2(resultado.areaMm2());
        corpo.setParametroFatorDivisor(resultado.fatorDivisor());
        corpo.setParametroCasasDecimais(resultado.casasDecimais());
        corpo.setParametroRegraArredondamento(parametro.getRegraArredondamento());
        corpo.setOrigemNotaFiscal(request.origemNotaFiscal());
        diario.getCorposDeProva().add(corpo);
    }

    public DiarioAmbiental buscar(LocalDate data) {
        return diarios.findByDataRegistro(data)
                .orElseThrow(() -> new NoSuchElementException("Lançamento não encontrado."));
    }

    private void validarTemperaturas(LancamentoRequest request) {
        if (request.temperaturaMinima().compareTo(request.temperaturaMaxima()) > 0) {
            throw new IllegalArgumentException("A temperatura mínima não pode ser maior que a máxima.");
        }
    }

    private void registrarHistorico(DiarioAmbiental diario, String acao, String descricao) {
        HistoricoDiario historico = new HistoricoDiario();
        historico.setDiarioId(diario.getId());
        historico.setAcao(acao);
        historico.setVersao(diario.getVersion() == null ? 0L : diario.getVersion());
        historico.setDescricao(descricao);
        historicos.save(historico);
    }
}
