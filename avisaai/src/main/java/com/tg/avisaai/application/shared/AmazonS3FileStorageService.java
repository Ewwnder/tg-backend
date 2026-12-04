package com.tg.avisaai.application.shared;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.ExternalResourceException;
import com.tg.avisaai.model.Ocorrencia.FotoStorageRepository;

import io.awspring.cloud.s3.S3Resource;
import io.awspring.cloud.s3.S3Template;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Uri;

@Service
@Primary 
public class AmazonS3FileStorageService implements FotoStorageRepository {

    @Autowired 
    private S3Template template;
    private String bucket = "avisaai-images";
    private final S3Client s3Client;
    private static final Logger log =
        LoggerFactory.getLogger(AmazonS3FileStorageService.class);
    
    public AmazonS3FileStorageService(S3Template template, S3Client s3Client){
        this.template = template;
        this.s3Client = s3Client;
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
public void excluir(String urlFoto) {

        // OCORRÊNCIA SEM FOTO

        if (urlFoto == null || urlFoto.isBlank()) {
            return;
        }

        // IDENTIFICAR BUCKET E CHAVE DO ARQUIVO

        S3Uri s3Uri = s3Client.utilities()
            .parseUri(URI.create(urlFoto));

        String bucketFoto = s3Uri.bucket()
            .orElseThrow(() ->
                new ExternalResourceException("Bucket da foto não identificado.")
            );

        String key = s3Uri.key()
            .orElseThrow(() ->
                new ExternalResourceException("Chave da foto não identificada.")
            );

        // VALIDAR SE A FOTO PERTENCE AO BUCKET

        if (!bucket.equals(bucketFoto)) {

            throw new ExternalResourceException("A foto não pertence ao bucket da aplicação.");
        }

        if (key.isBlank()) {

            throw new ExternalResourceException("Chave da foto inválida.");
        }

        // EXCLUIR ARQUIVO DO S3

        s3Client.deleteObject(request -> request
            .bucket(bucket)
            .key(key)
        );

        log.info(
            "Foto excluída do S3: {}",
            key
        );
    }

}
