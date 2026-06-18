package br.com.whatservice.domain.mensagem;

import br.com.whatservice.domain.usuario.Usuario;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "mensagem", schema = "whatservice")
public class Mensagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;
    private String numero;
    private String mensagem;
    @Column(name = "data_criacao")
    private Instant dataCriacao;
    @Column(name = "data_ultima_alteracao")
    private Instant dataUltimaAlteracao;
    @Enumerated(EnumType.STRING)
    private MensagemStatus status;
    @Column(name = "motivo_erro")
    private String motivoErro;

    protected Mensagem() {}

    public Mensagem(Usuario usuario, String numero, String mensagem) {
        this.usuario = usuario;
        this.numero = numero;
        this.mensagem = mensagem;
        this.status = MensagemStatus.PENDENTE;
        this.dataCriacao = Instant.now();
        this.dataUltimaAlteracao = this.dataCriacao;
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public String getMensagem() { return mensagem; }
    public Instant getDataCriacao() { return dataCriacao; }
    public Instant getDataUltimaAlteracao() { return dataUltimaAlteracao; }
    public MensagemStatus getStatus() { return status; }
    public String getMotivoErro() { return motivoErro; }

    public void processando() {
        this.status = MensagemStatus.PROCESSANDO;
        this.motivoErro = null;
        this.dataUltimaAlteracao = Instant.now();
    }

    public void sucesso() {
        this.status = MensagemStatus.SUCESSO;
        this.dataUltimaAlteracao = Instant.now();
    }

    public void erro(String motivo) {
        this.status = MensagemStatus.ERRO;
        this.motivoErro = motivo;
        this.dataUltimaAlteracao = Instant.now();
    }
}
