package gestaoclinica.app;

import gestaoclinica.modelo.Consulta;
import gestaoclinica.modelo.Enfermeiro;

import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.Map;

public interface InterfaceEnf extends InterfaceGPC {
    public String adicionarConsulta(String numeroSaude, String idEnfermeiro, LocalDateTime dataHora, String descricao) throws RemoteException;
}
