package dev.relogio.DTO;

import java.util.List;

public record PaginaRelogioDto(
        List<RelogioDto> itens,
        long total
) {

}
