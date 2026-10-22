package com.tg.avisaai.presentation.controllers;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController 
public class DeepLinkController {

@GetMapping(value = "/redefinir-senha", produces = MediaType.TEXT_HTML_VALUE)
public String abrirApp(@RequestParam String token) {

    String deepLink = "tgreactnative://redefinir-senha?token=" + token;

    return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
        </head>
        <body style="font-family:Arial;text-align:center;padding:40px">
            <h2>Redefinir senha - AvisaAí</h2>
            <p>Clique abaixo para abrir o aplicativo.</p>

            <a href="%s">
                Abrir AvisaAí
            </a>
        </body>
        </html>
        """.formatted(deepLink);
}

}
