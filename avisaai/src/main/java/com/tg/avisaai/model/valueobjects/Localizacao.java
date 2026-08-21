package com.tg.avisaai.model.valueobjects;

public class Localizacao {

    private double longitude;
    private double latitude;
    private String logradouro;
    private String bairro;
    private String cidade;
    private String estado;

    public Localizacao(){

    }
    public Localizacao(double longitude, double latitude, String logradouro, String bairro, String cidade, String estado){
        this.latitude = latitude;
        this.longitude =longitude;
        this.logradouro = logradouro;
        this.bairro = bairro;
        this.cidade = cidade;
        this.estado = estado;
    }
}
