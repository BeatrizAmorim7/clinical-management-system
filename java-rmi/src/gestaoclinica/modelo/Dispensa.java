package gestaoclinica.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Dispensa implements Serializable {
    private String idDispensa; // Identificador único da dispensa
    private String idReceita; // Associada a uma receita
    private String idFarmaceutico; // Quem realizou a dispensa
    private LocalDateTime dataHora; // Quando ocorreu
    private Map<String, Integer> medicamentosDispensados; // {codigoMedicamento: quantidade}

    public Dispensa(String idReceita, String idFarmaceutico, LocalDateTime dataHora, Map<String, Integer> medicamentosDispensados) {
        this.idDispensa = java.util.UUID.randomUUID().toString(); // Gera um ID único
        this.idReceita = idReceita;
        this.idFarmaceutico = idFarmaceutico;
        this.dataHora = dataHora;
        this.medicamentosDispensados = new HashMap<>(medicamentosDispensados); // Cópia defensiva
    }

    // Getters e Setters
    public String getIdDispensa() {
        return idDispensa;
    }

    public String getIdReceita() {
        return idReceita;
    }

    public String getIdFarmaceutico() {
        return idFarmaceutico;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public Map<String, Integer> getMedicamentosDispensados() {
        return medicamentosDispensados;
    }


    public void setIdDispensa(String idDispensa) {
        this.idDispensa = idDispensa;
    }

    public void setIdFarmaceutico(String idFarmaceutico) {
        this.idFarmaceutico = idFarmaceutico;
    }

    public void setIdReceita(String idReceita) {
        this.idReceita = idReceita;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public void setMedicamentosDispensados(Map<String, Integer> medicamentosDispensados) {
        this.medicamentosDispensados = medicamentosDispensados;
    }

    @Override
    public String toString() {
        return "Dispensa{" +
                "idDispensa='" + idDispensa + '\'' +
                ", idReceita='" + idReceita + '\'' +
                ", idFarmaceutico='" + idFarmaceutico + '\'' +
                ", dataHora=" + dataHora +
                ", medicamentosDispensados=" + medicamentosDispensados +
                '}';
    }
}
