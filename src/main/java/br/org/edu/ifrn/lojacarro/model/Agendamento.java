package br.org.edu.ifrn.lojacarro.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "agendamento", indexes = @Index(name = "idx_agendamento_veiculo_inicio", columnList = "veiculo_id, inicio"))
public class Agendamento {

    public static final int DURACAO_MINUTOS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    private Usuario cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "veiculo_id")
    private Veiculo veiculo;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoAgendamento situacao = SituacaoAgendamento.CONFIRMADO;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    public Agendamento() {
    }

    public Agendamento(Usuario cliente, Veiculo veiculo, LocalDateTime inicio) {
        this.cliente = cliente;
        this.veiculo = veiculo;
        this.inicio = inicio;
        this.fim = inicio.plusMinutes(DURACAO_MINUTOS);
    }

    @PrePersist
    void antesDeSalvar() {
        criadoEm = LocalDateTime.now();
    }

    public String descricao() {
        return "test drive #" + id + " do " + veiculo.nomeCompleto() + " para " + cliente.getNome() + " em " + inicio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getCliente() {
        return cliente;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public SituacaoAgendamento getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoAgendamento situacao) {
        this.situacao = situacao;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
