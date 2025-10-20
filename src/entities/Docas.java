package entities;

import javax.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "docas")
public class Docas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long docaId;

    @Column
    private String identificador;

    @Column
    private String status;

    @Column(nullable = false)
    @ColumnDefault("true")
    private boolean ativo;

    public Long getDocaId() {
        return docaId;
    }

    public void setDocaId(Long docaId) {
        this.docaId = docaId;
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override

    public String toString() {
        return this.identificador;
    }
}
