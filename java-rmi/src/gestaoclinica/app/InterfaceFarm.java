package gestaoclinica.app;

import java.rmi.RemoteException;
import java.time.LocalDateTime;

public interface InterfaceFarm extends InterfaceGPC {
    public void dispensaMedicamento(String idReceita, String idFarmaceutico, LocalDateTime dataHora) throws RemoteException;
}
