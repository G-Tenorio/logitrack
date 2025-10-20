package entities;

import javax.persistence.*;
import java.util.List;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "caminhoes")
public class Caminhoes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caminhaoId;

    @Column
    private String placa;

    @Column
    private String modelo;

    @Column
    private int capacidadeCargaKg;
    
    @Column(nullable = false)
    @ColumnDefault("true")
    private boolean ativo;

    @OneToMany(mappedBy = "caminhao")
    private List<Movimentacoes> movimentacoes;

    public Long getCaminhaoId() {
        return caminhaoId;
    }

    public void setCaminhaoId(Long caminhaoId) {
        this.caminhaoId = caminhaoId;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getCapacidadeCargaKg() {
        return capacidadeCargaKg;
    }

    public void setCapacidadeCargaKg(int capacidadeCargaKg) {
        this.capacidadeCargaKg = capacidadeCargaKg;
    }

    public List<Movimentacoes> getMovimentacoes() {
        return movimentacoes;
    }

    public void setMovimentacoes(List<Movimentacoes> movimentacoes) {
        this.movimentacoes = movimentacoes;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return this.getPlaca();
    }

}
