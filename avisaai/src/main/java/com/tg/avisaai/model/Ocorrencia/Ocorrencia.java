package com.tg.avisaai.model.Ocorrencia;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.cglib.core.Local;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.mongodb.client.model.geojson.Point;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoOcorrencia;
import com.tg.avisaai.model.valueobjects.Localizacao;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Document(collection = "ocorrencias")
public class Ocorrencia {

    @Id
    private String id;
    
    private String usuarioId;
    private String categoriaId;
    private String descricao;
    private Instant dataOcorrencia;
    
    private String urlFoto;
    private Localizacao localizacao;
    private Long avaliacoesPositivas;
    private Long avaliacoesNegativas;
    private StatusOcorrencia statusOcorrencia;

    private String adminResponsavelId;
    private GrauCriticidade grauCriticidade;
    private Instant dataEstimadaSolucao;
    private List<HistoricoOcorrencia> historicoOcorrencias;

    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)     
    private GeoJsonPoint geoLocalizacao;
    private boolean historicoConsolidado = false;
    
public Ocorrencia() {}

public Ocorrencia(
    String usuarioId,
    String categoriaId,
    String descricao,
    String urlFoto,
    Localizacao localizacao,
    GeoJsonPoint geoLocalizacao
) {

    this.usuarioId = usuarioId;
    this.categoriaId = categoriaId;
    this.descricao = descricao;
    this.dataOcorrencia = Instant.now();

    this.urlFoto = (urlFoto == null) ? "" : urlFoto;

    this.statusOcorrencia = StatusOcorrencia.PENDENTE;

    this.localizacao = localizacao;
    this.historicoConsolidado = false;
    this.avaliacoesNegativas = 0L;
    this.avaliacoesPositivas = 0L;

    this.adminResponsavelId = null;

    this.geoLocalizacao = geoLocalizacao;

    this.grauCriticidade = GrauCriticidade.BAIXA;

    this.dataEstimadaSolucao = this.dataOcorrencia.plus(
        this.grauCriticidade.getPrazoDias(),
        ChronoUnit.DAYS
    );

    this.historicoOcorrencias = new ArrayList<>();

    this.historicoOcorrencias.add(
        new HistoricoOcorrencia(
            usuarioId,
            "Ocorrência criada",
            StatusOcorrencia.PENDENTE,
            this.urlFoto
        )
    );
}


    public void adicionarAvaliacaoPositiva(){
        this.avaliacoesPositivas++;
    }
    
    public void adicionarAvaliacaoNegativa(){
       this.avaliacoesNegativas++;
    }

    public void removerAvaliacaoPositiva(){
        if (this.avaliacoesPositivas > 0) {
            this.avaliacoesPositivas--;
        }
    }

    public void removerAvaliacaoNegativa(){
       if (this.avaliacoesNegativas > 0) {
            this.avaliacoesNegativas--;
        }
    }
}
