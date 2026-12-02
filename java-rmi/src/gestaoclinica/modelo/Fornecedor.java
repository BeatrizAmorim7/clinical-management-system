package gestaoclinica.modelo;

import java.io.Serializable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Fornecedor implements Serializable {

    private String idFornecedor;
    private String contacto;
    private String tipo; // medicamentos ou artigos médicos
    private String localidade;

    // map dos medicamentos que fornece e a que preço {codigoMedicamento : preço}
    private Map<String, Double> medFornecidos;

    public Fornecedor(String idFornecedor, String contacto, String tipo, String localidade) {
        this.idFornecedor = idFornecedor;
        this.contacto = contacto;
        this.tipo = tipo;
        this.localidade = localidade;
        this.medFornecidos = new HashMap<>();
    }

    public String getIdFornecedor() {
        return idFornecedor;
    }

    public void setIdFornecedor(String idFornecedor) {
        this.idFornecedor = idFornecedor;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public String getLocalidade() {
        return localidade;
    }

    public void setLocalidade(String localidade) {
        this.localidade = localidade;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Map<String, Double> getMedFornecidos() {
        return medFornecidos;
    }

    public void setMedFornecidos(Map<String, Double> medFornecidos) {
        this.medFornecidos = medFornecidos;
    }

    @Override
    public String toString() {
        return "Fornecedor{" +
                "idFornecedor='" + idFornecedor + '\'' +
                ", contacto='" + contacto + '\'' +
                ", tipo='" + tipo + '\'' +
                ", localidade='" + localidade + '\'' +
                ", medFornecidos=" + medFornecidos +
                '}';
    }
}
