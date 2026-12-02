package gestaoclinica.clientes;

import gestaoclinica.app.InterfaceEnf;

import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;

// Vai usar InterfaceEnf
public class EnfermeiroRMIClient {
    public static void main(String[] args) {
        try {

            InterfaceEnf enf = null;
            enf = (InterfaceEnf) Naming.lookup("rmi://localhost:50001/ENF");


        } catch (NotBoundException e) {
            throw new RuntimeException(e);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }

    }

}
