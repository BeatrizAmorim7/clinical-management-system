package gestaoclinica.app;

import gestaoclinica.modelo.*;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;


public interface InterfaceGPC extends Remote {

    public Enfermeiro getEnfermeiro(String id) throws RemoteException;
    public Medico getMedico (String id) throws RemoteException;
    public Utente getUtente (String id) throws RemoteException;
    public Receita getReceita (String id) throws RemoteException;

    public Map<String, Consulta> verAtosClinicos(String idUtente) throws RemoteException;
    public Map<String, Consulta> listarConsultas() throws RemoteException;



    //estatisticas
    public Map<String, Medico> listarMedicosEspecialidade(String especialidade) throws RemoteException;
    public Map<String, Integer> consultasPorEspecialidade() throws RemoteException;
    public Map<String, Integer> consultasPorMedico() throws RemoteException;
    public Map<String, Integer> consultasPorFaixaEtaria() throws RemoteException;
    public Map<String, Integer> medicamentosMaisPrescritos() throws RemoteException;
    public Map<String, Double> taxaReceitasPorPaciente() throws RemoteException;

}
