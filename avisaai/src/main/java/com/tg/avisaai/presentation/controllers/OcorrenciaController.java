package com.tg.avisaai.presentation.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.tg.avisaai.application.ocorrencia.AtualizarOcorrenciaUseCase;
import com.tg.avisaai.application.ocorrencia.AvaliarOcorrenciaUseCase;
import com.tg.avisaai.application.ocorrencia.BuscarOcorrenciaPorIdUseCase;
import com.tg.avisaai.application.ocorrencia.BuscarOcorrenciasProximasUseCase;
import com.tg.avisaai.application.ocorrencia.ListarOcorrenciasUseCase;
import com.tg.avisaai.application.ocorrencia.RegistrarOcorrenciaUseCase;
import com.tg.avisaai.application.shared.AmazonS3FileStorageService;
import com.tg.avisaai.application.shared.LocalFileStorageService;
import com.tg.avisaai.infrastructure.security.SecurityUtils;
import com.tg.avisaai.model.Ocorrencia.FotoStorageRepository;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.presentation.dto.localizacao.LocalizacaoRequest;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaCriarRequest;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaListagemResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaProximasSugestaoResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaAtualizarRequest;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaCompletaResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaResumidaResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciasProximasRequest;

import jakarta.validation.Valid;

import java.util.List;

import javax.swing.SortOrder;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;




@RequestMapping("ocorrencia")
@RestController
public class OcorrenciaController {

    private final RegistrarOcorrenciaUseCase registrarOcorrenciaUseCase;
    private final ListarOcorrenciasUseCase listarOcorrenciasUseCase;
    private final BuscarOcorrenciasProximasUseCase buscarOcorrenciasProximasUseCase;
    private final FotoStorageRepository fotoStorageRepository;
    private final BuscarOcorrenciaPorIdUseCase buscarOcorrenciaPorIdUseCase;
    private final AvaliarOcorrenciaUseCase avaliarOcorrenciaUseCase;
    private final AtualizarOcorrenciaUseCase atualizarOcorrenciaUseCase;
    public OcorrenciaController(RegistrarOcorrenciaUseCase registrarOcorrenciaUseCase, 
        FotoStorageRepository fotoStorageRepository, 
        BuscarOcorrenciasProximasUseCase buscarOcorrenciasProximasUseCase,
        ListarOcorrenciasUseCase listarOcorrenciasUseCase,
        BuscarOcorrenciaPorIdUseCase buscarOcorrenciaPorIdUseCase,
        AvaliarOcorrenciaUseCase avaliarOcorrenciaUseCase,
        AtualizarOcorrenciaUseCase atualizarOcorrenciaUseCase){
        this.registrarOcorrenciaUseCase = registrarOcorrenciaUseCase;
        this.fotoStorageRepository = fotoStorageRepository;
        this.buscarOcorrenciasProximasUseCase = buscarOcorrenciasProximasUseCase;
        this.listarOcorrenciasUseCase = listarOcorrenciasUseCase;
        this.buscarOcorrenciaPorIdUseCase = buscarOcorrenciaPorIdUseCase;
        this.avaliarOcorrenciaUseCase = avaliarOcorrenciaUseCase;
        this.atualizarOcorrenciaUseCase = atualizarOcorrenciaUseCase;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registrarOcorrencia(@Valid @RequestPart("ocorrencia") OcorrenciaCriarRequest dadosRequest, @RequestPart(value="foto", required = false) MultipartFile foto) {
       
        String urlFoto = "";
        if(foto != null && !foto.isEmpty() && foto.getOriginalFilename() != null && !foto.getOriginalFilename().isBlank()){
            urlFoto = fotoStorageRepository.salvarArquivo(foto);
        }

        registrarOcorrenciaUseCase.executar(dadosRequest, urlFoto);

        return ResponseEntity.status(201).body("Ocorrencia registrada com sucesso");

    }

    @PostMapping("proximas")
    public ResponseEntity<List<OcorrenciaResumidaResponse>> buscarOcorrenciasProximas(@RequestBody @Valid LocalizacaoRequest dto) {
    
        return ResponseEntity.ok(buscarOcorrenciasProximasUseCase.executar(dto.latitude(), dto.longitude()));
    }

    @GetMapping
    public ResponseEntity<Page<OcorrenciaListagemResponse>> listarTodas(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String categoria,
        @RequestParam(required = false) Boolean feitosPorMim,
        @PageableDefault(page = 0, size = 5, sort = "dataOcorrencia", direction = Direction.DESC) 
        Pageable pageable) {
        return ResponseEntity.ok(listarOcorrenciasUseCase.executar(status, categoria, feitosPorMim, pageable));
    }
    
    @GetMapping("{id}")
    public ResponseEntity<OcorrenciaCompletaResponse> buscarOcorrenciaPorId(@PathVariable String id, Authentication authentication) {
        String usuarioIdLogado = null;
        if (authentication != null && authentication.isAuthenticated()) {
            usuarioIdLogado = SecurityUtils.getUsuarioIdLogado(); 
        }

        return ResponseEntity.ok(buscarOcorrenciaPorIdUseCase.executar(id, usuarioIdLogado));
    }

    @PostMapping("{id}/avaliar")
    public ResponseEntity<String> avaliarOcorrencia(@PathVariable String id, @RequestParam String tipoAvaliacao, Authentication authentication) {
        String usuarioIdLogado = null;
        if (authentication != null && authentication.isAuthenticated()) {
            usuarioIdLogado = SecurityUtils.getUsuarioIdLogado(); 
        }
        avaliarOcorrenciaUseCase.executar(tipoAvaliacao, id, usuarioIdLogado);
        return ResponseEntity.ok("Avaliado com sucesso");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(path="{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> atualizarStatus(@PathVariable String id, @Valid @RequestPart("ocorrenciaAtualizacao") OcorrenciaAtualizarRequest dadosRequest, @RequestPart(value="foto", required = false) MultipartFile foto) {
        String urlFoto = "";
        if(foto != null && !foto.isEmpty() && foto.getOriginalFilename() != null && !foto.getOriginalFilename().isBlank()){
            urlFoto = fotoStorageRepository.salvarArquivo(foto);
        }
   
    

        atualizarOcorrenciaUseCase.executar(id, dadosRequest, urlFoto);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("proximas/sugestao")
    public ResponseEntity<List<OcorrenciaProximasSugestaoResponse>> buscarProximasSugestao(@RequestBody @Valid OcorrenciasProximasRequest request) {
        return ResponseEntity.ok(buscarOcorrenciasProximasUseCase.executarSugestao(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(path="{id}/criticidade", params="novoGrau")
    public ResponseEntity<Void> atualizarGrauCriticidade(@PathVariable String id, @RequestParam String novoGrau) {
        
        atualizarOcorrenciaUseCase.atualizarGrauCriticidade(id, novoGrau);
        return ResponseEntity.noContent().build();
    }
    
    
    

}
