package br.com.whatservice.domain.mensagem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnexoMensagemRepository extends JpaRepository<AnexoMensagem, Long> {
    Optional<AnexoMensagem> findByMensagemId(Long mensagemId);
}
