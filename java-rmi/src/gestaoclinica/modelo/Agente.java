package gestaoclinica.modelo;

import java.io.Serializable;
import java.util.UUID;

public class Agente implements Serializable {

    private String idAgente;
    private String nome;

    public Agente(String idAgente, String nome) {
        this.idAgente = idAgente;
        this.nome = nome;
    }

    public String getIdAgente() {
        return idAgente;
    }

    public void setIdAgente(String idAgente) {
        this.idAgente = idAgente;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return "Agente {" +
                "ID = '" + idAgente + '\'' +
                ", Nome = '" + nome + '\'' +
                '}';
    }
}
