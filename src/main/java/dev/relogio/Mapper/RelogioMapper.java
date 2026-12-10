package dev.relogio.Mapper;

import dev.relogio.DTO.RelogioDto;
import dev.relogio.Entity.Enums.MaterialCaixa;
import dev.relogio.Entity.Enums.TipoMovimento;
import dev.relogio.Entity.Enums.TipoVidro;
import dev.relogio.Entity.Relogio;
import org.springframework.stereotype.Component;

@Component
public class RelogioMapper {
    public RelogioDto toDto(Relogio r) {
        return RelogioDto.builder()
                .id(r.getId())
                .marca(r.getMarca())
                .modelo(r.getModelo())
                .referencia(r.getReferencia())
                .tipoMovimento(r.getTipoMovimento().toApi())
                .materialCaixa(r.getMaterialCaixa().toApi())
                .tipoVidro(r.getTipoVidro().toApi())
                .resistenciaAguaM(r.getResistenciaAguaM())
                .diametroMm(r.getDiametroMm())
                .lugToLugMm(r.getLugToLugMm())
                .espessuraMm(r.getEspressuraMm())
                .larguraLugMm(r.getLarguraMm())
                .precoEmCentavos(r.getPrecoEmCentavos())
                .urlImagem(r.getUrlImagem())
                .etiquetaResistenciaAgua(etiquetaResistenciaAgua(r.getResistenciaAguaM()))
                .pontuacaoColecionador(pontuacaoColecionador(r))
                .build();
    }

    private String etiquetaResistenciaAgua(int resistenciaM) {
        if(resistenciaM < 50) return "respingos";
        if(resistenciaM < 100) return "uso diario";
        if(resistenciaM < 200) return "natação";
        return "mergulho";
    }

    private int pontuacaoColecionador(Relogio r) {
        int pontos = 0;
        if(r.getTipoVidro() == TipoVidro.SAFIRA) pontos += 25;

        if(r.getResistenciaAguaM() >= 100) pontos += 15;
        if(r.getResistenciaAguaM() >= 200) pontos += 10;

        if(r.getTipoMovimento() == TipoMovimento.AUTOMATICO) pontos += 20;

        if(r.getMaterialCaixa() == MaterialCaixa.CERAMICA || r.getMaterialCaixa() == MaterialCaixa.TITANIO) pontos += 12;

        if(r.getDiametroMm() >= 38 && r.getDiametroMm() <= 42) pontos += 8;

        return pontos;
    }
}
