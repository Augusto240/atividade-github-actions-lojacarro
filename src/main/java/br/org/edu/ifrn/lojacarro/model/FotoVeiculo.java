package br.org.edu.ifrn.lojacarro.model;

import jakarta.persistence.*;

@Entity
@Table(name = "foto_veiculo")
public class FotoVeiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "veiculo_id")
    private Veiculo veiculo;

    @Column(nullable = false, unique = true, length = 60)
    private String arquivo;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(nullable = false)
    private long tamanho;

    @Column(nullable = false)
    private boolean principal;

    public FotoVeiculo() {
    }

    public FotoVeiculo(String arquivo, String tipo, long tamanho) {
        this.arquivo = arquivo;
        this.tipo = tipo;
        this.tamanho = tamanho;
    }

    public Long getId() {
        return id;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public String getArquivo() {
        return arquivo;
    }

    public String getTipo() {
        return tipo;
    }

    public long getTamanho() {
        return tamanho;
    }

    public boolean isPrincipal() {
        return principal;
    }

    public void setPrincipal(boolean principal) {
        this.principal = principal;
    }
}
