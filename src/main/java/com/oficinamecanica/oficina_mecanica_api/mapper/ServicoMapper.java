package com.oficinamecanica.oficina_mecanica_api.mapper;

import com.oficinamecanica.oficina_mecanica_api.controller.RequestDTO.ServicoCreateRequestDTO;
import com.oficinamecanica.oficina_mecanica_api.controller.RequestDTO.ServicoUpdateResquestDTO;
import com.oficinamecanica.oficina_mecanica_api.controller.ResponseDTO.ServicoResponseDTO;
import com.oficinamecanica.oficina_mecanica_api.model.entity.Servico;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ServicoMapper {

    Servico toEntity(ServicoCreateRequestDTO request);

    @BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void toUpdate(ServicoUpdateResquestDTO request, @MappingTarget Servico entity);

    ServicoResponseDTO toDTO(Servico entity);
}
