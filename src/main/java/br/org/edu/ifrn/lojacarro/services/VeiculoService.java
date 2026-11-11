package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.dto.FiltroVeiculo;
import br.org.edu.ifrn.lojacarro.dto.VeiculoRequest;
import br.org.edu.ifrn.lojacarro.dto.VeiculoResponse;
import br.org.edu.ifrn.lojacarro.model.*;
import br.org.edu.ifrn.lojacarro.repository.AgendamentoRepository;
import br.org.edu.ifrn.lojacarro.repository.VeiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class VeiculoService {

    private static final int MAXIMO_FOTOS = 10;

    private final VeiculoRepository veiculoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final ArmazenamentoFotos armazenamento;

    public VeiculoService(VeiculoRepository veiculoRepository, AgendamentoRepository agendamentoRepository,
                          ArmazenamentoFotos armazenamento) {
        this.veiculoRepository = veiculoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.armazenamento = armazenamento;
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar(FiltroVeiculo filtro, SituacaoVeiculo situacao) {
        String busca = null;
        if (filtro.busca() != null && !filtro.busca().isBlank()) {
            busca = "%" + filtro.busca().trim().toLowerCase(Locale.ROOT) + "%";
        }
        return veiculoRepository.filtrar(situacao, busca, filtro.precoMin(), filtro.precoMax(),
                        filtro.anoMin(), filtro.anoMax())
                .stream()
                .map(VeiculoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public VeiculoResponse detalhar(Long id, boolean mostrarInativo) {
        Veiculo veiculo = buscarEntidade(id);
        if (!mostrarInativo && veiculo.getSituacao() == SituacaoVeiculo.INATIVO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado");
        }
        return VeiculoResponse.de(veiculo);
    }

    @Transactional
    public VeiculoResponse cadastrar(VeiculoRequest request, MultipartFile foto) {
        validarAnos(request);
        FotoVeiculo fotoSalva = armazenamento.salvar(foto);

        Veiculo veiculo = new Veiculo();
        preencher(veiculo, request);
        veiculo.adicionarFoto(fotoSalva);
        return VeiculoResponse.de(veiculoRepository.save(veiculo));
    }

    @Transactional
    public VeiculoResponse atualizar(Long id, VeiculoRequest request) {
        validarAnos(request);
        Veiculo veiculo = buscarEntidade(id);
        preencher(veiculo, request);
        return VeiculoResponse.de(veiculoRepository.save(veiculo));
    }

    @Transactional
    public VeiculoResponse adicionarFoto(Long id, MultipartFile foto) {
        Veiculo veiculo = buscarEntidade(id);
        if (veiculo.getFotos().size() >= MAXIMO_FOTOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada veículo pode ter no máximo 10 fotos");
        }
        veiculo.adicionarFoto(armazenamento.salvar(foto));
        return VeiculoResponse.de(veiculoRepository.save(veiculo));
    }

    @Transactional
    public VeiculoResponse removerFoto(Long id, Long fotoId) {
        Veiculo veiculo = buscarEntidade(id);
        if (veiculo.getFotos().size() == 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O veículo precisa ter pelo menos uma foto");
        }

        FotoVeiculo foto = veiculo.getFotos().stream()
                .filter(f -> f.getId().equals(fotoId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto não encontrada"));

        veiculo.getFotos().remove(foto);
        if (foto.isPrincipal()) {
            veiculo.getFotos().get(0).setPrincipal(true);
        }
        armazenamento.apagar(foto.getArquivo());
        return VeiculoResponse.de(veiculoRepository.save(veiculo));
    }

    @Transactional
    public VeiculoResponse mudarSituacao(Long id, SituacaoVeiculo situacao) {
        Veiculo veiculo = buscarEntidade(id);
        mudarSituacao(veiculo, situacao);
        return VeiculoResponse.de(veiculo);
    }

    public void mudarSituacao(Veiculo veiculo, SituacaoVeiculo situacao) {
        veiculo.setSituacao(situacao);
        veiculoRepository.save(veiculo);

        if (situacao != SituacaoVeiculo.DISPONIVEL) {
            List<Agendamento> futuros = agendamentoRepository.findByVeiculoAndSituacaoAndInicioAfter(
                    veiculo, SituacaoAgendamento.CONFIRMADO, LocalDateTime.now());
            for (Agendamento agendamento : futuros) {
                agendamento.setSituacao(SituacaoAgendamento.CANCELADO);
            }
            agendamentoRepository.saveAll(futuros);
        }
    }

    public Veiculo buscarEntidade(Long id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado"));
    }

    private void validarAnos(VeiculoRequest request) {
        int diferenca = request.anoModelo() - request.anoFabricacao();
        if (diferenca < 0 || diferenca > 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O ano do modelo precisa ser igual ao de fabricação ou um ano depois");
        }
    }

    private void preencher(Veiculo veiculo, VeiculoRequest request) {
        veiculo.setMarca(request.marca().trim());
        veiculo.setModelo(request.modelo().trim());
        veiculo.setAnoFabricacao(request.anoFabricacao());
        veiculo.setAnoModelo(request.anoModelo());
        veiculo.setCor(request.cor().trim());
        veiculo.setQuilometragem(request.quilometragem());
        veiculo.setCombustivel(request.combustivel());
        veiculo.setTransmissao(request.transmissao());
        veiculo.setPreco(request.preco());
        veiculo.setDescricao(request.descricao());
    }
}
