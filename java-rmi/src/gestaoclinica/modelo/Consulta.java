package gestaoclinica.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Consulta implements Serializable {

    private String idConsulta; 
    private String numeroSaude;
    private String idProfissional;
    private LocalDateTime dataHora;
    private String descricao;

    public Consulta(String numeroSaude, String idProfissional, LocalDateTime dataHora, String descricao) {
        this.idConsulta = UUID.randomUUID().toString();
        this.numeroSaude = numeroSaude;
        this.idProfissional = idProfissional;
        this.dataHora = dataHora;
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getIdProfissional() {
        return idProfissional;
    }

    public void setIdProfissional(String idProfissional) {
        this.idProfissional = idProfissional;
    }

    public String getUtente() {
        return numeroSaude;
    }

    public void setUtente(Utente utente) {
        this.numeroSaude = numeroSaude;
    }

    public String getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(String idConsulta) {
        this.idConsulta = idConsulta;
    }

    @Override
    public String toString() {
        return "Consulta{" +
                "idConsulta='" + idConsulta + '\'' +
                ", numeroSaude=" + numeroSaude +
                ", idProfissional='" + idProfissional + '\'' +
                ", dataHora=" + dataHora +
                ", descricao='" + descricao + '\'' +
                '}';
    }
}
