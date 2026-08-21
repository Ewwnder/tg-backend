package com.tg.avisaai.model.Ocorrência;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
    private String categoriaNome;
    private LocalDateTime dataOcorrencia;
    private String urlFoto;
    private Localizacao localização;


}
