package br.com.whatservice.domain.mensagem;

import br.com.whatservice.common.ApiException;
import br.com.whatservice.common.ErrorCode;
import br.com.whatservice.domain.auth.AuthService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;

@Validated
@RestController
@RequestMapping("/api/mensagens")
class MensagemController {
    private final AuthService authService;
    private final MensagemService mensagens;
    private final MensagemRepository mensagemRepository;
    private final EnvioRateLimiter rateLimiter;

    MensagemController(AuthService authService, MensagemService mensagens, MensagemRepository mensagemRepository, EnvioRateLimiter rateLimiter) {
        this.authService = authService;
        this.mensagens = mensagens;
        this.mensagemRepository = mensagemRepository;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    EnvioResponse enviar(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam @NotBlank @Pattern(regexp = "^\\+55\\d{10,11}$") String numero,
            @RequestParam @NotBlank String mensagem,
            @RequestPart(required = false) MultipartFile arquivo
    ) {
        var usuario = authService.requireUser(authorization);
        rateLimiter.check(usuario.getId());
        return new EnvioResponse(mensagens.criar(usuario, numero, mensagem, arquivo).getId(), MensagemStatus.PENDENTE);
    }

    @GetMapping("/{id}")
    MensagemResponse buscar(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id
    ) {
        var usuario = authService.requireUser(authorization);
        return mensagemRepository.findByIdAndUsuarioId(id, usuario.getId())
                .map(MensagemResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.ERROR_RECURSO_001));
    }

    @GetMapping
    Page<MensagemResponse> listar(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) MensagemStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var usuario = authService.requireUser(authorization);
        var pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("dataCriacao").descending());
        var result = status == null
                ? mensagemRepository.findByUsuarioId(usuario.getId(), pageable)
                : mensagemRepository.findByUsuarioIdAndStatus(usuario.getId(), status, pageable);
        return result.map(MensagemResponse::from);
    }

    record EnvioResponse(Long id, MensagemStatus status) {}

    record MensagemResponse(
            Long id,
            String numero,
            String mensagem,
            MensagemStatus status,
            String motivoErro,
            Instant dataCriacao,
            Instant dataUltimaAlteracao
    ) {
        static MensagemResponse from(Mensagem mensagem) {
            return new MensagemResponse(
                    mensagem.getId(),
                    mensagem.getNumero(),
                    mensagem.getMensagem(),
                    mensagem.getStatus(),
                    mensagem.getMotivoErro(),
                    mensagem.getDataCriacao(),
                    mensagem.getDataUltimaAlteracao()
            );
        }
    }
}
