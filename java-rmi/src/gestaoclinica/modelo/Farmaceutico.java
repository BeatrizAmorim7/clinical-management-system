package gestaoclinica.modelo;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Farmaceutico extends Agente implements Serializable {
    private Map<String, Dispensa> dispensasEfetuadas;

    public Farmaceutico(String idAgente, String nome) {
        super(idAgente, nome);
        this.dispensasEfetuadas = new HashMap<>();
    }

    public Map<String, Dispensa> getDispensasEfetuadas() {
        return dispensasEfetuadas;
    }

    public void setDispensasEfetuadas(Map<String, Dispensa> dispensasEfetuadas) {
        this.dispensasEfetuadas = dispensasEfetuadas;
    }

    @Override
    public String toString() {
        return super.toString() + " => Tipo de Agente: Farmaceutico";
    }
}

