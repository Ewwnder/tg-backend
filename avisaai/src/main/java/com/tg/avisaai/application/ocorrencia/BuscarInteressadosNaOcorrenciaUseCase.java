package com.tg.avisaai.application.ocorrencia;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.avaliacao.OcorrenciaAvaliacaoRepository;

@Service 
public class BuscarInteressadosNaOcorrenciaUseCase {

    private final OcorrenciaAvaliacaoRepository ocorrenciaAvaliacaoRepository;
    private final OcorrenciaRepository ocorrenciaRepository;
    
    public BuscarInteressadosNaOcorrenciaUseCase(OcorrenciaAvaliacaoRepository ocorrenciaAvaliacaoRepository,
        OcorrenciaRepository ocorrenciaRepository
    ){
        this.ocorrenciaAvaliacaoRepository = ocorrenciaAvaliacaoRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    public List<String> executar(String ocorrenciaId){

        List<String> usuariosQueAvaliaram = new ArrayList<>(ocorrenciaAvaliacaoRepository.buscarUsuariosQueAvaliaram(ocorrenciaId));
        String usuarioQueCriou = ocorrenciaRepository.buscarPorId(ocorrenciaId).getUsuarioId();
        usuariosQueAvaliaram.add(usuarioQueCriou);
        
        return usuariosQueAvaliaram.stream().distinct().toList();
    }

}
