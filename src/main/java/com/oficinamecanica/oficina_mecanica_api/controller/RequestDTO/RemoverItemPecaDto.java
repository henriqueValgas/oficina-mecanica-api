package com.oficinamecanica.oficina_mecanica_api.controller.RequestDTO;

import java.util.UUID;

public record RemoverItemPecaDto(
        UUID itemPecaId,
        Integer quantidade
) {
}
