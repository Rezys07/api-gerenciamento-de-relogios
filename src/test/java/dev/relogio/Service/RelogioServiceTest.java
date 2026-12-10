package dev.relogio.Service;

import dev.relogio.Entity.Relogio;
import dev.relogio.Mapper.RelogioMapper;
import dev.relogio.Repository.RelogioRepository;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RelogioServiceTest {

    @Test
    void ordenacaoPadraoUsaPropriedadeJavaCriadoEm() {
        RelogioRepository repositorio = mock(RelogioRepository.class);
        RelogioMapper mapeador = mock(RelogioMapper.class);
        when(repositorio.findAll(
                org.mockito.ArgumentMatchers.<Specification<Relogio>>any(),
                any(Pageable.class)
        )).thenReturn(Page.empty());

        RelogioService servico = new RelogioService(repositorio, mapeador);

        servico.listar(1, 12, "seiko", null, null, null, null, null, null,
                null, null, null, null, null);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(repositorio).findAll(
                org.mockito.ArgumentMatchers.<Specification<Relogio>>any(),
                pageableCaptor.capture()
        );

        Sort.Order ordem = pageableCaptor.getValue().getSort().getOrderFor("criadoEm");
        assertNotNull(ordem);
        assertEquals(Sort.Direction.DESC, ordem.getDirection());
    }

    @Test
    void ordenarPorDiametroDecrescenteEnviaSortDescendenteAoRepositorio() {
        RelogioRepository repositorio = mock(RelogioRepository.class);
        RelogioMapper mapeador = mock(RelogioMapper.class);
        when(repositorio.findAll(
                org.mockito.ArgumentMatchers.<Specification<Relogio>>any(),
                any(Pageable.class)
        )).thenReturn(Page.empty());

        RelogioService servico = new RelogioService(repositorio, mapeador);

        servico.listar(1, 20, null, null, null, null, null, null, null,
                null, null, null, null, "diameter_desc");

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(repositorio).findAll(
                org.mockito.ArgumentMatchers.<Specification<Relogio>>any(),
                pageableCaptor.capture()
        );

        Sort.Order ordem = pageableCaptor.getValue().getSort().getOrderFor("diametroMm");
        assertNotNull(ordem);
        assertEquals(Sort.Direction.DESC, ordem.getDirection());
    }
}
