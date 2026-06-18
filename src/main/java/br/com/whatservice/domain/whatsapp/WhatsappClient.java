package br.com.whatservice.domain.whatsapp;

import br.com.whatservice.config.EvolutionProperties;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class WhatsappClient {
    private final RestClient rest;
    private final S3Client s3;
    private final String instance;

    public WhatsappClient(
            RestClient.Builder builder,
            S3Client s3,
            EvolutionProperties properties
    ) {
        this.rest = builder.baseUrl(properties.baseUrl()).defaultHeader("apikey", properties.apiKey()).build();
        this.s3 = s3;
        this.instance = properties.instance();
    }

    public void enviar(String numero, String texto, String caminhoArquivo) {
        if (caminhoArquivo == null) {
            rest.post().uri("/message/sendText/{instance}", instance)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new TextoRequest(limparNumero(numero), texto))
                    .retrieve().toBodilessEntity();
            return;
        }
        var temp = baixarS3(caminhoArquivo);
        try {
            var arquivo = temp == null ? Path.of(caminhoArquivo) : temp;
            var body = new LinkedMultiValueMap<String, Object>();
            body.add("number", limparNumero(numero));
            body.add("mediatype", mediaType(arquivo));
            body.add("media", new FileSystemResource(arquivo));
            body.add("caption", texto);
            body.add("fileName", arquivo.getFileName().toString());
            rest.post().uri("/message/sendMedia/{instance}", instance)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve().toBodilessEntity();
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                }
            }
        }
    }

    private String limparNumero(String numero) {
        return numero.replace("+", "");
    }

    private Path baixarS3(String caminhoArquivo) {
        if (!caminhoArquivo.startsWith("s3://")) {
            return null;
        }
        Path temp = null;
        try {
            var uri = URI.create(caminhoArquivo);
            var key = uri.getPath().substring(1);
            var fileName = Path.of(key).getFileName().toString();
            temp = Files.createTempFile("whatsapp-", "-" + fileName);
            s3.getObject(GetObjectRequest.builder().bucket(uri.getHost()).key(key).build(), temp);
            return temp;
        } catch (RuntimeException | IOException ex) {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                }
            }
            throw new IllegalStateException("Falha ao baixar anexo do S3", ex);
        }
    }

    private String mediaType(Path arquivo) {
        try {
            var type = Files.probeContentType(arquivo);
            if (type == null) {
                return "document";
            }
            if (type.startsWith("image/")) {
                return "image";
            }
            if (type.startsWith("video/")) {
                return "video";
            }
            if (type.startsWith("audio/")) {
                return "audio";
            }
            return "document";
        } catch (IOException ex) {
            return "document";
        }
    }

    record TextoRequest(String number, String text) {}
}
