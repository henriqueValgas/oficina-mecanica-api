package com.oficinamecanica.oficina_mecanica_api.service;

import com.oficinamecanica.oficina_mecanica_api.controller.RequestDTO.*;
import com.oficinamecanica.oficina_mecanica_api.controller.ResponseDTO.OrdemServicoResponseDTO;
import com.oficinamecanica.oficina_mecanica_api.exceptions.DadoInvalidoException;
import com.oficinamecanica.oficina_mecanica_api.exceptions.RegistroNaoEncontradoException;
import com.oficinamecanica.oficina_mecanica_api.mapper.OrdemServicoMapper;
import com.oficinamecanica.oficina_mecanica_api.model.entity.*;
import com.oficinamecanica.oficina_mecanica_api.repository.OrdemServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;

    private final PessoaService pessoaService;

    private final VeiculoService veiculoService;

    private final FuncionarioService funcionarioService;

    private final ServicoService servicoService;

    private final ItemPecaService itemPecaService;

    private final ItemServicoService itemServicoService;

    private final PecaService pecaService;

    private final OrdemServicoMapper ordemServicoMapper;

    @Transactional
    public OrdemServicoResponseDTO salvar(OrdemServicoRequestDTO request) {

        OrdemServico ordemServico = ordemServicoMapper.toEntity(request);

        Pessoa cliente = pessoaService.buscaPorDocumento(request.cpfCnpj());

        Veiculo veiculo = veiculoService.buscarPorPlaca(request.placa());

        Funcionario funcionario = funcionarioService.buscarEntidadePorMatricula(request.matricula());

        ordemServico.setPessoa(cliente);
        ordemServico.setVeiculo(veiculo);
        ordemServico.setFuncionario(funcionario);
        ordemServico.setDataEntrada(LocalDate.now());
        ordemServico.setNumeroOs(gerarNumeroOS(ordemServico.getDataEntrada()));

        ordemServicoRepository.save(ordemServico);

        return ordemServicoMapper.toDto(ordemServico);
    }

    @Transactional
    public void addItemPeca(UUID ordemServicoID, ItemPecaRequestDTO request) {

        Peca peca = pecaService.buscarPorId(request.pecaId());
        OrdemServico ordemServico = buscarOrdemServico(ordemServicoID);

        ItemPeca itemPeca = itemPecaService.criar(peca, request.desconto(), request.quantidade(), request.observacoes());

        itemPeca.setOrdemServico(ordemServico);
        ordemServico.getItemPeca().add(itemPeca);

        ordemServico.setSubTotalPecas(calculaSubTotalPecas(ordemServico.getItemPeca()));
        ordemServico.setDescontos(ordemServico.getDescontos().add(itemPeca.getDesconto()));

        ordemServicoRepository.save(ordemServico);
    }

    @Transactional
    public void addItemServico(UUID ordemServicoID, ItemServicoRequestDTO request) {

        Servico servico = servicoService.buscarPorId(request.servicoId());
        OrdemServico ordemServico = buscarOrdemServico(ordemServicoID);

        ItemServico itemServico = itemServicoService.criar(servico, request.desconto(), request.quantidade(), request.observacoes());

        itemServico.setOrdemServico(ordemServico);
        ordemServico.getItemServico().add(itemServico);

        ordemServico.setSubTotalServicos(calculaSubTotalServicos(ordemServico.getItemServico()));
        ordemServico.setDescontos(ordemServico.getDescontos().add(itemServico.getDesconto()));

        ordemServicoRepository.save(ordemServico);
    }

    @Transactional
    public void removerItemPeca(UUID ordemPecaId, ItemPecaRequestDTO request) {

        OrdemServico ordemServico = buscarOrdemServico(ordemPecaId);

        Iterator<ItemPeca> iterator = ordemServico.getItemPeca().iterator();

        while (iterator.hasNext()) {
            ItemPeca itemPeca = iterator.next();

            if (itemPeca.getPeca().getId().equals(request.pecaId())) {
                iterator.remove();
            }
        }

        ordemServico.setSubTotalPecas(calculaSubTotalPecas(ordemServico.getItemPeca()));

        ordemServicoRepository.save(ordemServico);
    }

    @Transactional
    public void removerItemServico(UUID ordemServicoID, ItemServicoRequestDTO request) {

        OrdemServico ordemServico = buscarOrdemServico(ordemServicoID);

        Iterator<ItemServico> iterator = ordemServico.getItemServico().iterator();

        while (iterator.hasNext()) {
            ItemServico itemServico = iterator.next();

            if (itemServico.getServico().getId().equals(request.servicoId())) {
                iterator.remove();
            }
        }

        ordemServico.setSubTotalServicos(calculaSubTotalServicos(ordemServico.getItemServico()));

        ordemServicoRepository.save(ordemServico);
    }

    @Transactional
    public void removerPecaPorUnidade(UUID ordemServicoID, RemoverItemPecaDto request) {

        OrdemServico ordemServico = buscarOrdemServico(ordemServicoID);

        Iterator<ItemPeca> iterator = ordemServico.getItemPeca().iterator();

        while (iterator.hasNext()) {
            ItemPeca itemPeca = iterator.next();

            if (itemPeca.getId().equals(request.itemPecaId())) {

                if (itemPeca.getQuantidade() > 1) {

                    itemPeca.setQuantidade(itemPeca.getQuantidade() - 1);

                    itemPecaService.recalculaValorTotal(itemPeca);

                } else if (itemPeca.getQuantidade() == 1) {

                    iterator.remove();
                    break;
                } else {

                    throw new DadoInvalidoException("Quantidade não permitida");
                }
            }
        }

        ordemServico.setSubTotalPecas(calculaSubTotalPecas(ordemServico.getItemPeca()));

        ordemServicoRepository.save(ordemServico);
    }

    @Transactional
    public void removerServicoPorUnidade(UUID ordemServicoID, RemoverItemServicoDTO request) {

        OrdemServico ordemServico = buscarOrdemServico(ordemServicoID);

        Iterator<ItemServico> iterator = ordemServico.getItemServico().iterator();

        while (iterator.hasNext()) {
            ItemServico itemServico = iterator.next();

            if (itemServico.getId().equals(request.itemServicoId())) {

                if (itemServico.getQuantidade() > 1) {

                    itemServico.setQuantidade(itemServico.getQuantidade() - 1);

                    itemServicoService.recalculaValorTotal(itemServico);

                } else if (itemServico.getQuantidade() == 1) {

                    iterator.remove();
                    break;
                } else {

                    throw new DadoInvalidoException("Quantidade inválida");
                }
            }
        }

        ordemServico.setSubTotalServicos(calculaSubTotalServicos(ordemServico.getItemServico()));

        ordemServicoRepository.save(ordemServico);
    }

    @Transactional
    public void finalizar(UUID id) {
        OrdemServico ordemServico = buscarOrdemServico(id);

        ordemServico.setValorTotal(calcularTotalOs(ordemServico));


        ordemServicoRepository.save(ordemServico);
    }

    /**
     * --metodos auxiliares classe Ordem serviço service
     */

    private OrdemServico buscarOrdemServico(UUID id) {
        return ordemServicoRepository
                .findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Ordem de serviço não encontrada"));
    }

    private String gerarNumeroOS(LocalDate dataEntrada) {

        Long sequencia = ordemServicoRepository.obterProximoNumeroOs();
        return String.format("OS-%d-%06d", dataEntrada.getYear(), sequencia);
    }

    private BigDecimal calculaSubTotalPecas(List<ItemPeca> itemPecas) {
        BigDecimal subTotal = BigDecimal.ZERO;

        subTotal = itemPecas.stream()
                .map(ItemPeca::getValorTotal)
                .reduce(subTotal, (vlr1, vlr2) -> vlr1.add(vlr2));

        return subTotal;
    }

    private BigDecimal calculaSubTotalServicos(List<ItemServico> itemServicos) {
        BigDecimal subTotal = BigDecimal.ZERO;

        subTotal = itemServicos.stream()
                .map(i -> i.getValorTotal())
                .reduce(subTotal, (vlr1, vlr2) -> vlr1.add(vlr2));

        return subTotal;
    }

    private BigDecimal calcularTotalOs(OrdemServico ordemServico) {

        if (ordemServico.getSubTotalPecas() == null) {

            ordemServico.setSubTotalPecas(BigDecimal.ZERO);
        }
        if (ordemServico.getSubTotalServicos() == null) {

            ordemServico.setSubTotalServicos(BigDecimal.ZERO);
        }
        if (ordemServico.getDescontos() == null) {

            ordemServico.setDescontos(BigDecimal.ZERO);
        }

        return (ordemServico.getSubTotalPecas().add(ordemServico.getSubTotalServicos()))
                .subtract(ordemServico.getDescontos());
    }
}