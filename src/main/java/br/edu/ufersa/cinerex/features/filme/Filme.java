package br.edu.ufersa.cinerex.features.filme;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "filme")
class Filme {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Classificacao classificacao;

    @Column(nullable = false, length = 4)
    private Integer ano;

    @Column(nullable = false, length = 100)
    private String diretor;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column
    private Integer duracao;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(length = 100)
    private String genero;

    @Column(length = 100)
    private String distribuicao;

    @Column(columnDefinition = "TEXT")
    private String foto;

    // Metodos de validacao
    private static String validarNome(String nome) {
        Objects.requireNonNull(nome, "Nome nao pode ser null");
        if (nome.isBlank()) throw new IllegalArgumentException("Nome nao pode ser vazio");
        return nome;
    }

    private static Classificacao validarClassificacao(Classificacao classificacao) {
        Objects.requireNonNull(classificacao, "Classificacao nao pode ser null");
        return classificacao;
    }

    private static Integer validarAno(Integer ano) {
        if (ano <= 0) throw new IllegalArgumentException("Ano deve ser maior que zero");
        return ano;
    }

    private static String validarDiretor(String diretor) {
        Objects.requireNonNull(diretor, "Diretor nao pode ser null");
        if (diretor.isBlank()) throw new IllegalArgumentException("Diretor nao pode ser vazio");
        return diretor;
    }

    private static BigDecimal validarPreco(BigDecimal preco) {
        Objects.requireNonNull(preco, "Preco nao pode ser null");
        if (preco.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Preco deve ser maior que zero");
        return preco;
    }

    private static Integer validarDuracao(Integer duracao) {
        if (duracao != null && duracao <= 0) throw new IllegalArgumentException("Duracao deve ser maior que zero");
        return duracao;
    }

    // Construtor vazio necessario para o Spring Data JPA
    protected Filme() {}

    public Filme(String nome, Classificacao classificacao, Integer ano, String diretor, BigDecimal preco,
                 Integer duracao, String descricao, String genero, String distribuicao, String foto) {
        this.nome = validarNome(nome);
        this.classificacao = validarClassificacao(classificacao);
        this.ano = validarAno(ano);
        this.diretor = validarDiretor(diretor);
        this.preco = validarPreco(preco);
        this.duracao = validarDuracao(duracao);
        this.descricao = descricao;
        this.genero = genero;
        this.distribuicao = distribuicao;
        this.foto = foto;
    }

    public void alterarNome(String novoNome) {
        this.nome = validarNome(novoNome);
    }

    public void alterarClassificacao(Classificacao novaClassificacao) {
        this.classificacao = validarClassificacao(novaClassificacao);
    }

    public void alterarAno(Integer novoAno) {
        this.ano = validarAno(novoAno);
    }

    public void alterarDiretor(String novoDiretor) {
        this.diretor = validarDiretor(novoDiretor);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Classificacao getClassificacao() {
        return classificacao;
    }

    public Integer getAno() {
        return ano;
    }

    public String getDiretor() {
        return diretor;
    }

    public void alterarPreco(BigDecimal novoPreco) {
        this.preco = validarPreco(novoPreco);
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Integer getDuracao() {
        return duracao;
    }

    public void alterarDuracao(Integer novaDuracao) {
        this.duracao = validarDuracao(novaDuracao);
    }

    public String getDescricao() {
        return descricao;
    }

    public void alterarDescricao(String novaDescricao) {
        this.descricao = novaDescricao;
    }

    public String getGenero() {
        return genero;
    }

    public void alterarGenero(String novoGenero) {
        this.genero = novoGenero;
    }

    public String getDistribuicao() {
        return distribuicao;
    }

    public void alterarDistribuicao(String novaDistribuicao) {
        this.distribuicao = novaDistribuicao;
    }

    public String getFoto() {
        return foto;
    }

    public void alterarFoto(String novaFoto) {
        this.foto = novaFoto;
    }
}
