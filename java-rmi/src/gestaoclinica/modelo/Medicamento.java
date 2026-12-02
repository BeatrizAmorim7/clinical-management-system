package gestaoclinica.modelo;

import java.io.Serializable;

public class Medicamento implements Serializable {

    private String codigo;
    private String descricao;
    private String idFornecedor; // é preciso uma classe para o fornecedor também ??

    public Medicamento(String codigo, String descricao, String idFornecedor) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.idFornecedor = idFornecedor;

    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getIdFornecedor() {
        return idFornecedor;
    }

    public void setIdFornecedor(String idFornecedor) {
        this.idFornecedor = idFornecedor;
    }


    @Override
    public String toString() {
        return "Medicamento{" +
                "codigo='" + codigo + '\'' +
                ", descricao='" + descricao + '\'' +
                ", idFornecedor='" + idFornecedor + '\'' +
                '}';
    }
}
