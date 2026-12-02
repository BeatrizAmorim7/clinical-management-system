package gestaoclinica.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

public class Receita implements Serializable {
    private String idReceita; 
    private String numeroSaude;
    private String idMedico;
    private LocalDateTime dataEmissao;
    private boolean validada;
    private List<Medicamento> listaMedicamentos;
    private Map<String, Integer> mapaQuantidades; // {codigoMedicamento: quantidade}

    public Receita(String numeroSaude, String idMedico, LocalDateTime dataEmissao) {
        this.idReceita = UUID.randomUUID().toString();
        this.idMedico = idMedico;
        this.numeroSaude = numeroSaude;
        this.dataEmissao = LocalDateTime.now();
        this.validada = false;
        this.mapaQuantidades = new HashMap<>();
        this.listaMedicamentos = new ArrayList<>();
        }


    public Receita() {
        this.idReceita = UUID.randomUUID().toString();
    }


    public String getIdReceita() {
        return idReceita;
    }

    public void setIdReceita(String idReceita) {
        this.idReceita = idReceita;
    }

    public String getNumeroSaude() {
        return numeroSaude;
    }

    public void setNumeroSaude(String numeroSaude) {
        this.numeroSaude = numeroSaude;
    }

    public String getIdMedico() {
        return idMedico;
    }

    public void setIdMedico(String idMedico) {
        this.idMedico = idMedico;
    }


    public LocalDateTime getDataEmissao() {
        return dataEmissao;
    }

    public void setDataEmissao(LocalDateTime dataEmissao) {
        this.dataEmissao = dataEmissao;
    }

    public boolean isValidada() {
        return validada;
    }

    public void setValidada(boolean validada) {
        this.validada = validada;
    }

    public String getnumeroSaude() {
        return numeroSaude;
    }

    public void setnumeroSaude(String numeroSaude) {
        this.numeroSaude = numeroSaude;
    }
    
    public Map<String, Integer> getmapaQuantidades() {
        return mapaQuantidades;
    }

    public void setmapaQuantidades(Map<String, Integer> mapaQuantidades) {
        this.mapaQuantidades = mapaQuantidades;
    }

    public List<Medicamento> getListaMedicamentos() {
        return listaMedicamentos;
    }

    public void setListaMedicamentos(List<Medicamento> listaMedicamentos) {
        this.listaMedicamentos = listaMedicamentos;
    }

    @Override
    public String toString() {
        return "Receita{" +
                "idReceita='" + idReceita + '\'' +
                ", numeroSaude='" + numeroSaude + '\'' +
                ", idMedico='" + idMedico + '\'' +
                ", dataEmissao=" + dataEmissao +
                ", validada=" + validada +
                ", listaMedicamentos=" + listaMedicamentos +
                ", mapaQuantidades=" + mapaQuantidades +
                '}';
    }
}

