package com.tg.avisaai.application.ocorrencia;

import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mongodb.client.model.geojson.Point;
import com.mongodb.client.model.geojson.Position;
import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.infrastructure.security.SecurityUtils;
import com.tg.avisaai.model.Ocorrencia.FotoStorageRepository;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.model.valueobjects.Localizacao;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaCriarRequest;

@Service
public class RegistrarOcorrenciaUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final UsuarioRepository usuarioRepository;
    private final FireBaseSenderImplementation fireBaseSenderImplementation;
    public RegistrarOcorrenciaUseCase(OcorrenciaRepository ocorrenciaRepository, 
        UsuarioRepository usuarioRepository,
        FireBaseSenderImplementation fireBaseSenderImplementation
    ){
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.usuarioRepository = usuarioRepository;
        this.fireBaseSenderImplementation = fireBaseSenderImplementation;
    }

    public void executar(OcorrenciaCriarRequest request, String urlFoto){
        String userId = SecurityUtils.getUsuarioIdLogado();
        

        GeoJsonPoint point = new GeoJsonPoint(request.longitude(), request.latitude());
        Ocorrencia ocorrencia = new Ocorrencia(userId, 
        request.categoriaId(), 
        request.categoriaNome(), 
        request.descricao(), 
        urlFoto, 
        new Localizacao(
            request.longitude(), 
            request.latitude(), 
            request.logradouro(), 
            request.bairro(), 
            request.cidade(), 
            request.estado()
        ),
        point);
        
        ocorrenciaRepository.salvar(ocorrencia);
        fireBaseSenderImplementation.inscreverEmOcorrencia(userId, ocorrencia.getId());
    }
}
