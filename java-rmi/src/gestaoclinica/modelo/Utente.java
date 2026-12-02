package gestaoclinica.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Utente implements Serializable {
    private String numeroSaude;
    private String nome;
    private LocalDate dataNascimento;
    private String morada;
    private String telemovel;

    private Map<String, Receita> receitas;
    private Map<String, Consulta> consultas; // Mapa de consultas (idConsulta -> Consulta)


    public Utente(String numeroSaude, String nome, LocalDate dataNascimento, String telemovel, String morada) {

        this.numeroSaude = numeroSaude;
        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.telemovel = telemovel;
        this.morada = morada;

        this.receitas = new HashMap<>();
        this.consultas = new HashMap<>();

    }

    public String getNumeroSaude() {return numeroSaude;}

    public void setNumeroSaude(String numeroSaude) {this.numeroSaude = numeroSaude;}

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getMorada() {
        return morada;
    }

    public void setMorada(String morada) {
        this.morada = morada;
    }

    public String getTelemovel() {
        return telemovel;
    }

    public void setTelemovel(String telemovel) {
        this.telemovel = telemovel;
    }

    public Map<String, Receita> getReceitas() {
        return receitas;
    }

    public Map<String, Consulta> getConsultas() {
        return consultas;
    }

    @Override
    public String toString() {
        return "Utente{" +
                ", numeroSaude='" + numeroSaude + '\'' +
                ", nome='" + nome + '\'' +
                ", dataNascimento=" + dataNascimento +
                ", morada='" + morada + '\'' +
                ", telemovel='" + telemovel + '\'' +
                ", receitas=" + receitas.keySet() +
                ", consultas=" + consultas.keySet() +
                '}';

    }

}

