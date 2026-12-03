package com.tg.avisaai.application.shared;

import java.io.IOException;
import java.util.List;
import java.util.UUID;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.ExternalResourceException;
import com.tg.avisaai.model.Ocorrencia.FotoStorageRepository;

import io.awspring.cloud.s3.S3Resource;
import io.awspring.cloud.s3.S3Template;

@Service
@Primary 
public class AmazonS3FileStorageService implements FotoStorageRepository {

    @Autowired 
    private S3Template template;
    private String bucket = "avisaai-images";

    
    public AmazonS3FileStorageService(S3Template template){
        this.template = template;
    }

    @Override
    public String salvarArquivo(MultipartFile arqFile) {
        
        try(var file = arqFile.getInputStream()){
            String key = UUID.randomUUID().toString(); 
            String nomeOriginal = arqFile.getOriginalFilename();
            String tipoArquivo = nomeOriginal.substring(nomeOriginal.lastIndexOf(".")).toLowerCase();
            
            if(!validarTipoArquivo(tipoArquivo)){
                throw new BusinessException("Tipo de arquivo não permitido: " + tipoArquivo);
            }

            StringBuilder nomeArquivo = new StringBuilder(key);
            nomeArquivo.append(tipoArquivo);
            String arquivo = nomeArquivo.toString();
        

            
            S3Resource uploaded = template.upload(bucket, arquivo, file);
            String urlAmazonS3 = String.format(
                "https://%s.s3.sa-east-1.amazonaws.com/%s",
                this.bucket,
                nomeArquivo
            );            
            return urlAmazonS3;
        } catch(IOException ex){
            throw new ExternalResourceException("Ocorreu um erro ao salvar a imagem no S3:  " + ex.getMessage());
        }

    }

    public boolean validarTipoArquivo(String tipoArquivo){
      List<String> extensoesPermitidas = List.of(".jpg", ".jpeg", ".png", ".webp");
        if(!extensoesPermitidas.contains(tipoArquivo.toLowerCase())){
            return false;
        }
        return true;

    }

}
