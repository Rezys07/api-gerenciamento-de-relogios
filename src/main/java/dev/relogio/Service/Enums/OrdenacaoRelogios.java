package dev.relogio.Service.Enums;

public enum OrdenacaoRelogios {
    MAIS_RECENTES,
    PRECO_CRESC,
    PRECO_DESC,
    DIAMETRO_DESC,
    RESISTENCIA_DESC;

    /** Converte a opção de ordenação pública para a opção interna do serviço. */
    public static OrdenacaoRelogios fromApi(String valor) {
        if (valor == null || valor.isBlank()) return MAIS_RECENTES;

        return switch (valor) {
            case "newest" -> MAIS_RECENTES;
            case "price_asc" -> PRECO_CRESC;
            case "price_desc" -> PRECO_DESC;
            case "diameter_desc" -> DIAMETRO_DESC;
            case "wr_desc" -> RESISTENCIA_DESC;
            default -> throw new IllegalArgumentException("Ordenação inválida: " + valor);
        };

    }
}

