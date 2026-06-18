package br.com.whatservice.domain.mensagem;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {
    @Query(value = """
            select *
            from whatservice.mensagem
            where status = 'PENDENTE'
            order by data_criacao
            limit :limit
            for update skip locked
            """, nativeQuery = true)
    List<Mensagem> lockPendentes(@Param("limit") int limit);

    Optional<Mensagem> findByIdAndUsuarioId(Long id, Long usuarioId);

    Page<Mensagem> findByUsuarioId(Long usuarioId, Pageable pageable);

    Page<Mensagem> findByUsuarioIdAndStatus(Long usuarioId, MensagemStatus status, Pageable pageable);

    @Modifying
    @Query("update Mensagem m set m.status = br.com.whatservice.domain.mensagem.MensagemStatus.PENDENTE, m.dataUltimaAlteracao = ?2 where m.status = br.com.whatservice.domain.mensagem.MensagemStatus.PROCESSANDO and m.dataUltimaAlteracao < ?1")
    int resetProcessingOlderThan(Instant olderThan, Instant now);

    @Modifying
    @Query("update Mensagem m set m.status = br.com.whatservice.domain.mensagem.MensagemStatus.PENDENTE, m.dataUltimaAlteracao = ?2 where m.status = br.com.whatservice.domain.mensagem.MensagemStatus.ERRO and m.dataUltimaAlteracao < ?1")
    int retryErrorsOlderThan(Instant olderThan, Instant now);
}
