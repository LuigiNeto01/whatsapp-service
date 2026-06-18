package br.com.whatservice.domain.usuario;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "usuarios", schema = "whatservice")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String senha;
    @Column(name = "data_criacao")
    private Instant dataCriacao;

    public Long getId() {
        return id;
    }

    public String getSenha() {
        return senha;
    }
}
