package dev.relogio.Service;

import dev.relogio.DTO.AtualizarRelogioRequest;
import dev.relogio.DTO.CriarRelogioRequest;
import dev.relogio.DTO.PaginaRelogioDto;
import dev.relogio.DTO.RelogioDto;
import dev.relogio.Entity.Enums.MaterialCaixa;
import dev.relogio.Entity.Enums.TipoMovimento;
import dev.relogio.Entity.Enums.TipoVidro;
import dev.relogio.Entity.Relogio;
import dev.relogio.Exception.NaoEncontradoException;
import dev.relogio.Mapper.RelogioMapper;
import dev.relogio.Repository.RelogioRepository;
import dev.relogio.Service.Enums.OrdenacaoRelogios;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

import static dev.relogio.Service.Specs.RelogioSpecs.*;

@Service
@RequiredArgsConstructor
public class RelogioService {

    // O repositório consulta e grava relógios; o mapeador cria as respostas da API.
    private final RelogioRepository repositorio;
    private final RelogioMapper mapeador;

    /**
     * Lista relógios aplicando paginação, ordenação e filtros opcionais.
     * A API recebe páginas começando em 1, mas o Spring Data começa em 0.
     */
    public PaginaRelogioDto listar(
            int pagina,
            int porPagina,
            String busca,
            String marca,
            String tipoMovimento,
            String materialCaixa,
            String tipoVidro,
            Integer resistenciaMin,
            Integer resistenciaMax,
            Long precoMin,
            Long precoMax,
            Integer diametroMin,
            Integer diametroMax,
            String ordenar
    ) {
        // Mantém a paginação dentro de limites válidos e evita páginas grandes demais.
        int paginaSegura = Math.max(1, pagina);
        int porPaginaSeguro = Math.min(60, Math.max(1, porPagina));

        // Converte os valores públicos da API para enums; valores vazios não filtram.
        TipoMovimento movimento = TipoMovimento.fromApi(tipoMovimento);
        MaterialCaixa material = MaterialCaixa.fromApi(materialCaixa);
        TipoVidro vidro = TipoVidro.fromApi(tipoVidro);

        OrdenacaoRelogios ordenacao = OrdenacaoRelogios.fromApi(ordenar);

        // Usa os nomes das propriedades Java da entidade nas expressões de ordenação.
        Sort sort = switch (ordenacao) {
            case MAIS_RECENTES -> Sort.by(Sort.Direction.DESC, "criadoEm");
            case PRECO_CRESC -> Sort.by(Sort.Direction.ASC, "precoEmCentavos");
            case PRECO_DESC -> Sort.by(Sort.Direction.DESC, "precoEmCentavos");
            case DIAMETRO_DESC -> Sort.by(Sort.Direction.DESC, "diametroMm");
            case RESISTENCIA_DESC -> Sort.by(Sort.Direction.DESC, "resistenciaAguaM");
        };

        Pageable pageable = PageRequest.of(paginaSegura - 1, porPaginaSeguro, sort);

        // Combina os filtros: cada Specification ignora seus parâmetros vazios/nulos.
        Specification<Relogio> spec = Specification.where(busca(busca))
                .and(marcaIgual(marca))
                .and(tipoMovimentoIgual(movimento))
                .and(materialCaixaIgual(material))
                .and(tipoVidroIgual(vidro))
                .and(resistenciaAguaEntre(resistenciaMin, resistenciaMax))
                .and(precoEntre(precoMin, precoMax))
                .and(diametroEntre(diametroMin, diametroMax));

        Page<Relogio> resultado = repositorio.findAll(spec, pageable);

        // A página contém apenas os itens selecionados; o total conta todos os resultados filtrados.
        return new PaginaRelogioDto(
                resultado.getContent().stream().map(mapeador::toDto).toList(),
                resultado.getTotalElements()
        );
    }

    /** Busca pelo ID e converte a ausência do relógio em uma resposta de não encontrado. */
    public RelogioDto buscarPorId(UUID id) {
        Relogio r = repositorio.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Relógio não encontrado: " + id));
        return mapeador.toDto(r);
    }

    /** Monta uma nova entidade, persiste-a e devolve a representação pública. */
    public RelogioDto criar(CriarRelogioRequest req) {
        Relogio r = Relogio.builder()
                .id(UUID.randomUUID())
                .marca(req.marca())
                .modelo(req.modelo())
                .referencia(req.referencia())
                .tipoMovimento(TipoMovimento.fromApi(req.tipoMovimento()))
                .materialCaixa(MaterialCaixa.fromApi(req.materialCaixa()))
                .tipoVidro(TipoVidro.fromApi(req.tipoVidro()))
                .resistenciaAguaM(req.resistenciaAguaM())
                .diametroMm(req.diametroMm())
                .lugToLugMm(req.lugToLugMm())
                // Os nomes da entidade preservam os identificadores existentes no modelo.
                .espressuraMm(req.espessuraMm())
                .larguraMm(req.larguraLugMm())
                .precoEmCentavos(req.precoEmCentavos())
                .urlImagem(req.urlImagem())
                .criadoEm(Instant.now())
                .build();

        Relogio salvo = repositorio.save(r);
        return mapeador.toDto(salvo);
    }

    /** Substitui os dados editáveis do relógio e persiste a entidade atualizada. */
    public RelogioDto atualizar(UUID id, AtualizarRelogioRequest req) {
        Relogio r = repositorio.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Relógio não encontrado: " + id));

        r.setMarca(req.marca());
        r.setModelo(req.modelo());
        r.setReferencia(req.referencia());
        r.setTipoMovimento(TipoMovimento.fromApi(req.tipoMovimento()));
        r.setMaterialCaixa(MaterialCaixa.fromApi(req.materialCaixa()));
        r.setTipoVidro(TipoVidro.fromApi(req.tipoVidro()));
        r.setResistenciaAguaM(req.resistenciaAguaM());
        r.setDiametroMm(req.diametroMm());
        r.setLugToLugMm(req.lugToLugMm());
        r.setEspressuraMm(req.espessuraMm());
        r.setLarguraMm(req.larguraLugMm());
        r.setPrecoEmCentavos(req.precoEmCentavos());
        r.setUrlImagem(req.urlImagem());

        Relogio salvo = repositorio.save(r);
        return mapeador.toDto(salvo);
    }

    /** Remove o relógio existente ou retorna não encontrado se o ID não existir. */
    public void remover(UUID id) {
        if (!repositorio.existsById(id)) {
            throw new NaoEncontradoException("Relógio não encontrado: " + id);
        }
        repositorio.deleteById(id);
    }
}