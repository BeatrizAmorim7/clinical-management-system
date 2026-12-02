package gestaoclinica.modelo;
import java.io.Serializable;
import java.util.Map;
import java.util.HashMap;


public class Medico extends Agente implements Serializable {
    private String especialidade;
    private Map<String, Receita> receitasEmitidas;// Mapa para armazenar as receitas emitidas
    private Map<String, Consulta> consultasEfetuadas;

    public Medico(String idAgente, String nome, String especialidade) {
        super(idAgente, nome);
        this.especialidade = especialidade;
        this.receitasEmitidas = new HashMap<>();
        this.consultasEfetuadas = new HashMap<>();
    }

    public Map<String, Receita> getReceitasEmitidas() {
        return receitasEmitidas;
    }

    public void setReceitasEmitidas(Map<String, Receita> receitasEmitidas) {
        this.receitasEmitidas = receitasEmitidas;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public Map<String, Consulta> getConsultasEfetuadas() {
        return consultasEfetuadas;
    }

    public void setConsultasEfetuadas(Map<String, Consulta> consultasEfetuadas) {
        this.consultasEfetuadas = consultasEfetuadas;
    }

    @Override
    public String toString() {
        return super.toString() + "\n" + " => Tipo de Agente: Médico" + "\n" +  "Especialidade: " + especialidade + "\n";
    }
}

