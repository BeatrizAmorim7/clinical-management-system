package gestaoclinica.modelo;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Enfermeiro extends Agente implements Serializable {
    private Map<String, Consulta> consultasEfetuadas;

    public Enfermeiro(String idAgente, String nome) {
        super(idAgente, nome);
        this.consultasEfetuadas = new HashMap<>();
    }

    public Map<String, Consulta> getConsultasEfetuadas() {
        return consultasEfetuadas;
    }

    public void setConsultasEfetuadas(Map<String, Consulta> consultasEfetuadas) {
        this.consultasEfetuadas = consultasEfetuadas;
    }

    @Override
    public String toString() {
        return super.toString() + " => Tipo de Agente: Enfermeiro";
    }
}
