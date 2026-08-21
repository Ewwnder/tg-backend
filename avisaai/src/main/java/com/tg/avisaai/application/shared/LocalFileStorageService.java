package com.tg.avisaai.application.shared;

import com.tg.avisaai.application.categoria.InativarCategoriaUseCase;
import com.tg.avisaai.model.Ocorrência.FotoStorageRepository;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import javax.management.RuntimeErrorException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LocalFileStorageService implements FotoStorageRepository{

    private final InativarCategoriaUseCase inativarCategoriaUseCase;
    @Value("${file.upload-dir}")
    private String dir;


    LocalFileStorageService(InativarCategoriaUseCase inativarCategoriaUseCase) {
        this.inativarCategoriaUseCase = inativarCategoriaUseCase;
    }

    @Override
    public String salvarArquivo(MultipartFile arqFile){
        try{
            long tamanhoMaximo = 5 *1024*1024;
            if(arqFile.getSize()>tamanhoMaximo){
                throw new IllegalArgumentException("Tamanho da imagem é superior a 5MB.");
            }

            if(arqFile.isEmpty()){
                return null;
            }
            Path diretorioArquivos = Paths.get(dir).toAbsolutePath().normalize();
            if(!Files.exists(diretorioArquivos)){
                Files.createDirectories(diretorioArquivos);
            }

            String nomeOriginal = arqFile.getOriginalFilename();
            String nomeUnico = UUID.randomUUID().toString() + "_" + nomeOriginal;

            Path caminho = diretorioArquivos.resolve(nomeUnico);
            Files.write(caminho, arqFile.getBytes());

            return "/uploads/" + nomeUnico;
        }catch(Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }
}
