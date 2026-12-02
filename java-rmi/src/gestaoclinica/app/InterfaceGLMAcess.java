package gestaoclinica.app;

import gestaoclinica.modelo.Medicamento;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface InterfaceGLMAcess extends Remote {
    Medicamento verificarMedicamento(String codMedicamento) throws RemoteException;
    void registarConsumoMedicamento(String codigoMedicamento, int quantidade) throws RemoteException;
}
