package dev.relogio.Service.Specs;

import dev.relogio.Entity.Enums.MaterialCaixa;
import dev.relogio.Entity.Enums.TipoMovimento;
import dev.relogio.Entity.Enums.TipoVidro;
import dev.relogio.Entity.Relogio;
import org.springframework.data.jpa.domain.Specification;

public class RelogioSpecs {

    private RelogioSpecs() {

    }

    public static Specification<Relogio> tudo() {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.conjunction());
    }

    public static Boolean blank(String str) {
        return  str == null || str.isBlank();
    }


    public static Specification<Relogio> busca(String termo) {
        if(blank(termo)) return tudo();
        String like = "%" + termo.toLowerCase() + "%";
        return (root , query, cb) -> cb.or(
                cb.like(cb.lower(root.get("marca")) , like),
                cb.like(cb.lower(root.get("modelo")) , like),
                cb.like(cb.lower(root.get("referencia")) , like)
        );
    }

    public static Specification<Relogio> marcaIgual(String marca) {
        if(blank(marca)) return tudo();
        return (root , query , cb) -> cb.equal(root.get("marca") , marca);
    }

    public static Specification<Relogio> referenciaIgual(String referencia) {
        if(blank(referencia)) return tudo();
        return (root, query, cb) -> cb.equal(root.get("referencia") , referencia);

    }

    public static Specification<Relogio> tipoMovimentoIgual(TipoMovimento movimento) {
        if (movimento == null) return tudo();
        return (root, query, cb) -> cb.equal(root.get("tipoMovimento"), movimento);
    }

    public static Specification<Relogio> materialCaixaIgual(MaterialCaixa material) {
        if (material == null) return tudo();
        return (root, query, cb) -> cb.equal(root.get("materialCaixa"), material);
    }

    public static Specification<Relogio> tipoVidroIgual(TipoVidro tipo) {
        if (tipo == null) return tudo();
        return (root, q, cb) -> cb.equal(root.get("tipoVidro"), tipo);
    }

    public static Specification<Relogio> resistenciaAguaEntre(Integer min, Integer max) {
        if (min == null && max == null) return tudo();
        return (root, q, cb) -> {
            if (min != null && max != null) return cb.between(root.get("resistenciaAguaM"), min, max);
            if (min != null) return cb.greaterThanOrEqualTo(root.get("resistenciaAguaM"), min);
            return cb.lessThanOrEqualTo(root.get("resistenciaAguaM"), max);
        };
    }

    public static Specification<Relogio> precoEntre(Long min, Long max) {
        if (min == null && max == null) return tudo();
        return (root, q, cb) -> {
            if (min != null && max != null) return cb.between(root.get("precoEmCentavos"), min, max);
            if (min != null) return cb.greaterThanOrEqualTo(root.get("precoEmCentavos"), min);
            return cb.lessThanOrEqualTo(root.get("precoEmCentavos"), max);
        };
    }

    public static Specification<Relogio> diametroEntre(Integer min, Integer max) {
        if (min == null && max == null) return tudo();
        return (root, q, cb) -> {
            if (min != null && max != null) return cb.between(root.get("diametroMm"), min, max);
            if (min != null) return cb.greaterThanOrEqualTo(root.get("diametroMm"), min);
            return cb.lessThanOrEqualTo(root.get("diametroMm"), max);
        };

    }


}
