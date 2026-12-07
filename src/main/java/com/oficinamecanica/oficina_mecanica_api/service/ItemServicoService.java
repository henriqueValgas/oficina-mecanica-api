package com.oficinamecanica.oficina_mecanica_api.service;

import com.oficinamecanica.oficina_mecanica_api.controller.RequestDTO.ItemServicoRequestDTO;
import com.oficinamecanica.oficina_mecanica_api.exceptions.DadoInvalidoException;
import com.oficinamecanica.oficina_mecanica_api.model.entity.ItemServico;
import com.oficinamecanica.oficina_mecanica_api.model.entity.Servico;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ItemServicoService {

    ServicoService servicoService;

    @Transactional
    public ItemServico criar(Servico servico, BigDecimal desconto, Integer quantidade, String observacoes) {

        ItemServico itemServico = new ItemServico();
        itemServico.setServico(servico);
        itemServico.setDesconto(desconto);
        itemServico.setQuantidade(quantidade);
        itemServico.setValorTotal(calcularValorTotal(desconto, itemServico.getValorUnitario(), quantidade));
        itemServico.setObservacoes(observacoes);

        return itemServico;
    }

    private BigDecimal calcularValorTotal(BigDecimal desconto, BigDecimal valorUnitario, Integer quantidade) {

        verificarQuantidade(quantidade);

        if(desconto == null || desconto.compareTo(BigDecimal.ZERO) == 0){
            desconto = BigDecimal.ZERO;
        }

        return valorUnitario.multiply(BigDecimal.valueOf(quantidade)).subtract(desconto);
    }

    private void verificarQuantidade(Integer quantidade) {

        if (quantidade == null || quantidade <= 0) {
            throw new DadoInvalidoException("Por favor informe quantidade");
        }
    }


}
