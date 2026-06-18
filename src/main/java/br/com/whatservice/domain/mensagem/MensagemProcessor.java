package br.com.whatservice.domain.mensagem;

import br.com.whatservice.config.ProcessorProperties;
import br.com.whatservice.domain.whatsapp.WhatsappClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Component
public class MensagemProcessor {
    private static final Logger LOGGER = LoggerFactory.getLogger(MensagemProcessor.class);

    private final MensagemRepository mensagens;
    private final AnexoMensagemRepository anexos;
    private final MensagemService mensagemService;
    private final WhatsappClient whatsapp;
    private final Duration processingTimeout;
    private final Duration errorRetryDelay;

    public MensagemProcessor(
            MensagemRepository mensagens,
            AnexoMensagemRepository anexos,
            MensagemService mensagemService,
            WhatsappClient whatsapp,
            ProcessorProperties properties
    ) {
        this.mensagens = mensagens;
        this.anexos = anexos;
        this.mensagemService = mensagemService;
        this.whatsapp = whatsapp;
        this.processingTimeout = properties.processingTimeout();
        this.errorRetryDelay = properties.errorRetryDelay();
    }

    @Scheduled(fixedDelayString = "${app.processor.delay:5m}")
    @Transactional
    public void processarPendentes() {
        var now = Instant.now();
        mensagens.resetProcessingOlderThan(now.minus(processingTimeout), now);
        // ponytail: sem contador no schema controlado pelo DBA; retry de ERRO antigo ate existir coluna de tentativas.
        mensagens.retryErrorsOlderThan(now.minus(errorRetryDelay), now);
        for (var mensagem : mensagens.lockPendentes(20)) {
            mensagem.processando();
            try {
                var anexo = anexos.findByMensagemId(mensagem.getId()).map(AnexoMensagem::getCaminhoBucket).orElse(null);
                whatsapp.enviar(mensagem.getNumero(), mensagem.getMensagem(), anexo);
                mensagem.sucesso();
                try {
                    mensagemService.excluirArquivo(anexo);
                } catch (RuntimeException cleanupError) {
                    LOGGER.warn("Mensagem {} enviada, mas falhou ao excluir anexo: {}", mensagem.getId(), cleanupError.getMessage());
                }
            } catch (RuntimeException ex) {
                mensagem.erro(ex.getMessage());
            }
        }
    }
}
