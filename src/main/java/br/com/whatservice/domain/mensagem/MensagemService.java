package br.com.whatservice.domain.mensagem;

import br.com.whatservice.common.ApiException;
import br.com.whatservice.common.ErrorCode;
import br.com.whatservice.config.BucketProperties;
import br.com.whatservice.config.S3Properties;
import br.com.whatservice.domain.usuario.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class MensagemService {
    private final MensagemRepository mensagens;
    private final AnexoMensagemRepository anexos;
    private final Path bucketDir;
    private final S3Client s3;
    private final S3Properties s3Properties;

    public MensagemService(
            MensagemRepository mensagens,
            AnexoMensagemRepository anexos,
            S3Client s3,
            BucketProperties bucketProperties,
            S3Properties s3Properties
    ) {
        this.mensagens = mensagens;
        this.anexos = anexos;
        this.s3 = s3;
        this.bucketDir = bucketProperties.dir();
        this.s3Properties = s3Properties;
    }

    @Transactional
    public Mensagem criar(Usuario usuario, String numero, String texto, MultipartFile arquivo) {
        var mensagem = mensagens.save(new Mensagem(usuario, numero, texto));
        if (arquivo != null && !arquivo.isEmpty()) {
            validarBucket();
            anexos.save(new AnexoMensagem(mensagem, salvar(arquivo)));
        }
        return mensagem;
    }

    public void excluirArquivo(String caminhoArquivo) {
        if (caminhoArquivo == null || caminhoArquivo.isBlank()) {
            return;
        }
        try {
            if (caminhoArquivo.startsWith("s3://")) {
                var uri = URI.create(caminhoArquivo);
                s3.deleteObject(DeleteObjectRequest.builder()
                        .bucket(uri.getHost())
                        .key(uri.getPath().substring(1))
                        .build());
                return;
            }
            Files.deleteIfExists(Path.of(caminhoArquivo));
        } catch (IOException | S3Exception ex) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.ERROR_BUCKET_004);
        }
    }

    private void validarBucket() {
        if (s3Properties.enabled()) {
            try {
                s3.headBucket(HeadBucketRequest.builder().bucket(s3Properties.bucket()).build());
                return;
            } catch (S3Exception ex) {
                throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.ERROR_BUCKET_002);
            }
        }
        if (!Files.isDirectory(bucketDir) || !Files.isReadable(bucketDir) || !Files.isWritable(bucketDir)) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.ERROR_BUCKET_001);
        }
    }

    private String salvar(MultipartFile arquivo) {
        try {
            var name = UUID.randomUUID() + "-" + Path.of(arquivo.getOriginalFilename() == null ? "arquivo" : arquivo.getOriginalFilename()).getFileName();
            if (s3Properties.enabled()) {
                var key = s3Properties.normalizedPrefix() + name;
                s3.putObject(PutObjectRequest.builder()
                                .bucket(s3Properties.bucket())
                                .key(key)
                                .contentType(arquivo.getContentType() == null ? "application/octet-stream" : arquivo.getContentType())
                                .build(),
                        RequestBody.fromBytes(arquivo.getBytes()));
                return "s3://" + s3Properties.bucket() + "/" + key;
            }
            var destino = bucketDir.resolve(name);
            arquivo.transferTo(destino);
            return destino.toString();
        } catch (IOException | S3Exception ex) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, ErrorCode.ERROR_BUCKET_003);
        }
    }
}
