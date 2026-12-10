package dev.relogio.Config;

import dev.relogio.Entity.Enums.MaterialCaixa;
import dev.relogio.Entity.Enums.TipoMovimento;
import dev.relogio.Entity.Enums.TipoVidro;
import dev.relogio.Entity.Relogio;
import dev.relogio.Repository.RelogioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Configuration
@RequiredArgsConstructor
public class CarregadorDadosInicial {

    private static final UUID ID_CASIO = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID ID_SEIKO = UUID.fromString("00000000-0000-4000-8000-000000000002");
    private static final UUID ID_CITIZEN = UUID.fromString("00000000-0000-4000-8000-000000000003");

    private final RelogioRepository repositorio;

    @Bean
    CommandLineRunner seedRelogios() {
        return args -> {
            Instant agora = Instant.now();

            List<Relogio> relogios = List.of(
                Relogio.builder()
                        .id(ID_CASIO)
                        .marca("Casio")
                        .modelo("F-91W")
                        .referencia("F-91W-1")
                        .tipoMovimento(TipoMovimento.QUARTZ)
                        .materialCaixa(MaterialCaixa.RESINA)
                        .tipoVidro(TipoVidro.ACRILICO)
                        .resistenciaAguaM(30)
                        .diametroMm(35)
                        .lugToLugMm(38)
                        .espressuraMm(9)
                        .larguraMm(18)
                        .precoEmCentavos(12990)
                        .urlImagem("https://picsum.photos/seed/relogio1/800/800")
                        .criadoEm(agora.minusSeconds(50000))
                        .build(),

                    Relogio.builder()
                            .id(ID_SEIKO)
                            .marca("Seiko")
                            .modelo("Diver 200m")
                            .referencia("SKX-Style")
                            .tipoMovimento(TipoMovimento.AUTOMATICO)
                            .materialCaixa(MaterialCaixa.ACO)
                            .tipoVidro(TipoVidro.MINERAL)
                            .resistenciaAguaM(200)
                            .diametroMm(42)
                            .lugToLugMm(46)
                            .espressuraMm(13)
                            .larguraMm(22)
                            .precoEmCentavos(159990)
                            .urlImagem("https://picsum.photos/seed/relogio2/800/800")
                            .criadoEm(agora.minusSeconds(30000))
                            .build(),

                    Relogio.builder()
                            .id(ID_CITIZEN)
                            .marca("Citizen")
                            .modelo("Eco-Drive Field")
                            .referencia("BM8180-03E")
                            .tipoMovimento(TipoMovimento.QUARTZ)
                            .materialCaixa(MaterialCaixa.ACO)
                            .tipoVidro(TipoVidro.MINERAL)
                            .resistenciaAguaM(100)
                            .diametroMm(37)
                            .lugToLugMm(44)
                            .espressuraMm(11)
                            .larguraMm(18)
                            .precoEmCentavos(99990)
                            .urlImagem("https://picsum.photos/seed/relogio3/800/800")
                            .criadoEm(agora.minusSeconds(10000))
                            .build()
            );

            // Procura os IDs fixos para não duplicar exemplos nem sobrescrever dados existentes.
            List<UUID> ids = relogios.stream().map(Relogio::getId).toList();
            Set<UUID> idsExistentes = StreamSupport.stream(
                            repositorio.findAllById(ids).spliterator(), false)
                    .map(Relogio::getId)
                    .collect(Collectors.toSet());

            List<Relogio> relogiosAusentes = relogios.stream()
                    .filter(relogio -> !idsExistentes.contains(relogio.getId()))
                    .toList();

            // Construir a lista não persiste as entidades; saveAll grava somente os exemplos ausentes.
            if (!relogiosAusentes.isEmpty()) {
                repositorio.saveAll(relogiosAusentes);
            }
        };
    }
}
