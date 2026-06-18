package br.com.whatservice.domain.mensagem;

import jakarta.persistence.*;

@Entity
@Table(name = "anexo_mensagem", schema = "whatservice")
public class AnexoMensagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mensagem")
    private Mensagem mensagem;
    @Column(name = "caminho_bucket")
    private String caminhoBucket;

    protected AnexoMensagem() {}

    public AnexoMensagem(Mensagem mensagem, String caminhoBucket) {
        this.mensagem = mensagem;
        this.caminhoBucket = caminhoBucket;
    }

    public String getCaminhoBucket() {
        return caminhoBucket;
    }
}
