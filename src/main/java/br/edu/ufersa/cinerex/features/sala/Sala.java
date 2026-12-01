package br.edu.ufersa.cinerex.features.sala;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sala")
class Sala {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true)
    private Integer numero;

    @Column(name = "nome", length = 100)
    private String nome;

    @Column(name = "numero_assentos", nullable = false)
    private Integer numeroAssentos;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoSala tipoSala;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusSala statusSala;

    // Metodos de validacao
    private static Integer validarNumero(Integer numero) {
        if (numero == null || numero <= 0) throw new IllegalArgumentException("Numero da sala deve ser maior que zero");
        return numero;
    }

    private static String validarNome(String nome, Integer numero) {
        if (nome == null || nome.isBlank()) {
            return "Sala " + numero;
        }
        return nome.trim();
    }

    private static Integer validarNumeroAssentos(Integer numeroAssentos) {
        if (numeroAssentos == null || numeroAssentos <= 0) throw new IllegalArgumentException("Numero de assentos deve ser maior que zero");
        return numeroAssentos;
    }

    private static TipoSala validarTipoSala(TipoSala tipoSala) {
        if (tipoSala == null) throw new IllegalArgumentException("O tipo da sala nao pode ser nulo");
        return tipoSala;
    }

    private static StatusSala validarStatusSala(StatusSala status) {
        return status == null ? StatusSala.NORMAL : status;
    }

    // Construtor vazio necessario para o Spring Data JPA
    protected Sala() {}

    public Sala(Integer numero, String nome, Integer numeroAssentos, TipoSala tipoSala, StatusSala statusSala) {
        this.numero = validarNumero(numero);
        this.nome = validarNome(nome, this.numero);
        this.numeroAssentos = validarNumeroAssentos(numeroAssentos);
        this.tipoSala = validarTipoSala(tipoSala);
        this.statusSala = validarStatusSala(statusSala);
    }

    public void alterarNumero(Integer novoNumero) {
        this.numero = validarNumero(novoNumero);
    }

    public void alterarNome(String novoNome) {
        this.nome = validarNome(novoNome, this.numero);
    }

    public void alterarNumeroAssentos(Integer novoNumeroAssentos) {
        this.numeroAssentos = validarNumeroAssentos(novoNumeroAssentos);
    }

    public void alterarStatusSala(StatusSala novoStatusSala) {
        this.statusSala = validarStatusSala(novoStatusSala);
    }

    public void alterarTipoSala(TipoSala novoTipoSala) {
        this.tipoSala = validarTipoSala(novoTipoSala);
    }

    public Long getId() {
        return id;
    }

    public Integer getNumero() {
        return numero;
    }

    public String getNome() {
        return (nome == null || nome.isBlank()) ? "Sala " + numero : nome;
    }

    public Integer getNumeroAssentos() {
        return numeroAssentos;
    }

    public TipoSala getTipoSala() {
        return tipoSala;
    }

    public StatusSala getStatusSala() {
        return statusSala;
    }
}