package dev.relogio.Entity;

import dev.relogio.Entity.Enums.MaterialCaixa;
import dev.relogio.Entity.Enums.TipoMovimento;
import dev.relogio.Entity.Enums.TipoVidro;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "relogio" , indexes = {

        @Index(name = "IDX_RELOGIO_MARCA" , columnList = "marca"),
        @Index(name = "RELOGIO_CRIADO_EM" , columnList = "criado_em"),
        @Index(name = "IDX_RELOGIO_PRECO" , columnList = "precoEmCentavos"),

})

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Relogio {
    @Id
    @Column(nullable = false , updatable = false)
    private UUID id;

    @Column(nullable = false , length = 80)
    private String marca;

    @Column(nullable = false , length = 110)
    private String modelo;

    @Column(nullable = false , length = 80)
    private String referencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , length = 20)
    private TipoMovimento tipoMovimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , length = 20)
    private MaterialCaixa materialCaixa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , length = 20)
    private TipoVidro tipoVidro;

    @Column(nullable = false)
    private int resistenciaAguaM;

    @Column(nullable = false)
    private int diametroMm;

    @Column(nullable = false)
    private int lugToLugMm;

    @Column(nullable = false)
    private int espressuraMm;

    @Column(nullable = false)
    private int larguraMm;

    @Column(nullable = false)
    private long precoEmCentavos;

    @Column(nullable = false , length = 600)
    private String urlImagem;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @PrePersist
    void prePersist() {
        if(id == null) id = UUID.randomUUID();
        if (criadoEm == null) criadoEm = Instant.now();

        normalizar();

    }

    @PreUpdate
    void preUpdate() {
        normalizar();
    }

    private void normalizar() {
        if(marca != null) marca = marca.trim();
        if(modelo != null) modelo = modelo.trim();
        if(referencia != null) referencia = referencia.trim();
        if(urlImagem != null) urlImagem = urlImagem.trim();
    }

}
