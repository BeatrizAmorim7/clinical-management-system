package gestaoclinica.app;

import gestaoclinica.modelo.*;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public interface InterfaceManager extends InterfaceGPC {

    public Utente registarUtente(String numeroSaude, String nome, LocalDate dataNascimento, String telemovel, String morada) throws RemoteException;
    public Farmaceutico inserirFarmaceutico(String idAgente, String nome) throws RemoteException;
    public Medico inserirMedico(String idAgente, String nome, String especialidade) throws RemoteException;
    public Enfermeiro inserirEnfermeiro(String idAgente, String nome) throws RemoteException;
    public void alteraTelemovel(String id, String telemovel) throws RemoteException;
    public void alteraMorada(String id, String morada) throws RemoteException;
    Map<String, Medico> listarMedicos() throws RemoteException;
    Map<String, Enfermeiro> listarEnfermeiros() throws RemoteException;
    Map<String, Farmaceutico> listarFarmaceuticos() throws RemoteException;
    Map<String, Utente> listarUtentes() throws RemoteException;
    public Map<String, Consulta> verAtosClinicos(String idUtente) throws RemoteException;
    public Map<String, Consulta> listarConsultas() throws RemoteException;


}






