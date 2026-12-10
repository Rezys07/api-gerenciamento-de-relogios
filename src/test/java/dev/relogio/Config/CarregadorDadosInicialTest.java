package dev.relogio.Config;

import dev.relogio.Entity.Relogio;
import dev.relogio.Repository.RelogioRepository;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CarregadorDadosInicialTest {

    @Test
    void persisteOsRelogiosComIdsEstaveisQuandoOBancoEstaVazio() throws Exception {
        RelogioRepository repositorio = mock(RelogioRepository.class);
        when(repositorio.findAllById(any())).thenReturn(java.util.List.of());

        new CarregadorDadosInicial(repositorio).seedRelogios().run();

        verify(repositorio).saveAll(argThat(relogios -> {
            Set<UUID> ids = StreamSupport.stream(relogios.spliterator(), false)
                    .map(Relogio::getId)
                    .collect(Collectors.toSet());
            return ids.equals(Set.of(
                    UUID.fromString("00000000-0000-4000-8000-000000000001"),
                    UUID.fromString("00000000-0000-4000-8000-000000000002"),
                    UUID.fromString("00000000-0000-4000-8000-000000000003")
            ));
        }));
    }

    @Test
    void persisteSomenteExemplosAusentesQuandoOBancoJaTemDados() throws Exception {
        RelogioRepository repositorio = mock(RelogioRepository.class);
        Relogio relogioExistente = Relogio.builder()
                .id(UUID.fromString("00000000-0000-4000-8000-000000000002"))
                .build();
        when(repositorio.findAllById(any())).thenReturn(java.util.List.of(relogioExistente));

        new CarregadorDadosInicial(repositorio).seedRelogios().run();

        verify(repositorio).saveAll(argThat(relogios -> {
            Set<UUID> ids = StreamSupport.stream(relogios.spliterator(), false)
                    .map(Relogio::getId)
                    .collect(Collectors.toSet());
            return ids.equals(Set.of(
                    UUID.fromString("00000000-0000-4000-8000-000000000001"),
                    UUID.fromString("00000000-0000-4000-8000-000000000003")
            ));
        }));
    }
}
