package entities;

import javax.persistence.*;
import java.util.List;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "motoristas")
public class Motoristas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long motoristaId;

    @Column
    private String nome;

    @Column
    private String cpf;

    @Column
    private String cnh;

    @Column(nullable = false)
    @ColumnDefault("true")
    private boolean ativo;

    @OneToMany(mappedBy = "motorista")
    private List<Movimentacoes> movimentacoes;

    public Long getMotoristaId() {
        return motoristaId;
    }

    public void setMotoristaId(Long motoristaId) {
        this.motoristaId = motoristaId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getCnh() {
        return cnh;
    }

    public void setCnh(String cnh) {
        this.cnh = cnh;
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
        return this.getNome();
    }
}
