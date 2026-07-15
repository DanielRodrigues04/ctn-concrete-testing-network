package br.com.ctn.service;

import br.com.ctn.domain.ParametroResistencia;
import br.com.ctn.dto.ParametroResistenciaRequest;
import br.com.ctn.repository.ParametroResistenciaRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class ParametroResistenciaService {
    private final ParametroResistenciaRepository repository;
    private final ResistenciaConcretoService calculationService;

    public ParametroResistenciaService(ParametroResistenciaRepository repository,
                                       ResistenciaConcretoService calculationService) {
        this.repository = repository;
        this.calculationService = calculationService;
    }

    public List<ParametroResistencia> listar() { return repository.findAllByOrderByCreatedAtDesc(); }

    public ParametroResistencia buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Parâmetro não encontrado."));
    }

    public ParametroResistencia buscarAtivo() {
        return repository.findFirstByAtivoTrueAndPadraoTrueOrderByVersaoConfiguracaoDesc()
                .orElseThrow(() -> new IllegalStateException("Nenhum parâmetro padrão ativo foi configurado."));
    }

    @Transactional
    public ParametroResistencia criar(ParametroResistenciaRequest request) {
        validar(request, null);
        if (request.padrao() && request.ativo()) desmarcarPadroes();
        ParametroResistencia entity = fromRequest(request, new ParametroResistencia());
        entity.setVersaoConfiguracao(proximaVersao());
        return repository.save(calculationService.calcularGeometria(entity));
    }

    @Transactional
    public ParametroResistencia atualizar(Long id, ParametroResistenciaRequest request) {
        ParametroResistencia entity = buscar(id);
        validar(request, id);
        if (request.padrao() && request.ativo()) desmarcarPadroes();
        fromRequest(request, entity);
        entity.setVersaoConfiguracao(entity.getVersaoConfiguracao() + 1);
        return repository.save(calculationService.calcularGeometria(entity));
    }

    @Transactional
    public ParametroResistencia ativar(Long id, boolean active) {
        ParametroResistencia entity = buscar(id);
        entity.setAtivo(active);
        return repository.save(entity);
    }

    @Transactional
    public ParametroResistencia definirPadrao(Long id) {
        ParametroResistencia entity = buscar(id);
        if (!entity.getAtivo()) throw new IllegalStateException("Ative o parâmetro antes de defini-lo como padrão.");
        desmarcarPadroes();
        entity.setPadrao(true);
        return repository.save(entity);
    }

    private ParametroResistencia fromRequest(ParametroResistenciaRequest request, ParametroResistencia entity) {
        entity.setNome(request.nome()); entity.setDescricao(request.descricao());
        entity.setFormatoCorpoProva(request.formatoCorpoProva()); entity.setDiametro(request.diametro());
        entity.setUnidadeDiametro(request.unidadeDiametro()); entity.setAltura(request.altura());
        entity.setUnidadeAltura(request.unidadeAltura()); entity.setUnidadeForca(request.unidadeForca());
        entity.setUnidadeResultado(request.unidadeResultado()); entity.setCasasDecimais(request.casasDecimais());
        entity.setRegraArredondamento(request.regraArredondamento()); entity.setDataInicioVigencia(request.dataInicioVigencia());
        entity.setDataFimVigencia(request.dataFimVigencia()); entity.setPadrao(request.padrao()); entity.setAtivo(request.ativo());
        return entity;
    }

    private void validar(ParametroResistenciaRequest request, Long id) {
        if (request.dataFimVigencia() != null && request.dataFimVigencia().isBefore(request.dataInicioVigencia())) {
            throw new IllegalArgumentException("A data final não pode ser anterior à data inicial.");
        }
        if (request.padrao() && request.ativo() && repository.existsByPadraoTrueAndAtivoTrueAndIdNot(id)) {
            desmarcarPadroes();
        }
    }

    private void desmarcarPadroes() {
        repository.findAll().stream().filter(ParametroResistencia::getPadrao).forEach(parameter -> {
            parameter.setPadrao(false);
            repository.save(parameter);
        });
    }

    private int proximaVersao() {
        return repository.findAll().stream().mapToInt(ParametroResistencia::getVersaoConfiguracao).max().orElse(0) + 1;
    }
}
