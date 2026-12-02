package gestaoclinica.app;

import java.rmi.Remote;
import gestaoclinica.modelo.Consulta;
import gestaoclinica.modelo.Medico;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public interface InterfaceMed extends InterfaceGPC {

    public String adicionarConsulta(String numeroSaude, String idMedico, LocalDateTime dataHora, String descricao) throws RemoteException;
    public Map<String, Consulta> listarConsultasMedico(String idMedico) throws RemoteException;


}
