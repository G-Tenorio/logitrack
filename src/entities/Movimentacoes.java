package entities;

import entities.StatusMovimentacao;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacoes")
public class Movimentacoes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long movimentacaoId;

    @ManyToOne
    @JoinColumn(name = "caminhaoId")
    private Caminhoes caminhao;

    @ManyToOne
    @JoinColumn(name = "motoristaId")
    private Motoristas motorista;

    @ManyToOne
    @JoinColumn(name = "docaId")
    private Docas doca;

    @ManyToOne
    @JoinColumn(name = "usuarioId")
    private Usuarios usuarioEntrada;

    @Enumerated(EnumType.STRING)
    @Column
    private StatusMovimentacao status;

    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime dataHoraEntrada;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime dataHoraChamadaDoca;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime dataHoraInicioOperacao;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime dataHoraFimOperacao;
    @Column(columnDefinition = "TIMESTAMP")
    private LocalDateTime dataHoraSaida;

    public Long getMovimentacaoId() {
        return movimentacaoId;
    }

    public void setMovimentacaoId(Long movimentacaoId) {
        this.movimentacaoId = movimentacaoId;
    }

    public Caminhoes getCaminhao() {
        return caminhao;
    }

    public void setCaminhao(Caminhoes caminhao) {
        this.caminhao = caminhao;
    }

    public Motoristas getMotorista() {
        return motorista;
    }

    public void setMotorista(Motoristas motorista) {
        this.motorista = motorista;
    }

    public Docas getDoca() {
        return doca;
    }

    public void setDoca(Docas doca) {
        this.doca = doca;
    }

    public Usuarios getUsuarioEntrada() {
        return usuarioEntrada;
    }

    public void setUsuarioEntrada(Usuarios usuarioEntrada) {
        this.usuarioEntrada = usuarioEntrada;
    }

    public StatusMovimentacao getStatus() {
        return status;
    }

    public void setStatus(StatusMovimentacao status) {
        this.status = status;
    }

    public LocalDateTime getDataHoraEntrada() {
        return dataHoraEntrada;
    }

    public void setDataHoraEntrada(LocalDateTime dataHoraEntrada) {
        this.dataHoraEntrada = dataHoraEntrada;
    }

    public LocalDateTime getDataHoraChamadaDoca() {
        return dataHoraChamadaDoca;
    }

    public void setDataHoraChamadaDoca(LocalDateTime dataHoraChamadaDoca) {
        this.dataHoraChamadaDoca = dataHoraChamadaDoca;
    }

    public LocalDateTime getDataHoraInicioOperacao() {
        return dataHoraInicioOperacao;
    }

    public void setDataHoraInicioOperacao(LocalDateTime dataHoraInicioOperacao) {
        this.dataHoraInicioOperacao = dataHoraInicioOperacao;
    }

    public LocalDateTime getDataHoraFimOperacao() {
        return dataHoraFimOperacao;
    }

    public void setDataHoraFimOperacao(LocalDateTime dataHoraFimOperacao) {
        this.dataHoraFimOperacao = dataHoraFimOperacao;
    }

    public LocalDateTime getDataHoraSaida() {
        return dataHoraSaida;
    }

    public void setDataHoraSaida(LocalDateTime dataHoraSaida) {
        this.dataHoraSaida = dataHoraSaida;
    }

    @Override
    public String toString() {
        if (doca != null) {
            return "Doca: " + doca.getIdentificador() + " | Placa: " + caminhao.getPlaca();
        }
        return "Placa: " + caminhao.getPlaca();
    }
}
