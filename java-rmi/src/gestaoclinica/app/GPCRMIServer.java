package gestaoclinica.app;

import gestaoclinica.gestores.GestorGPC;
import gestaoclinica.app.InterfaceManager;
import gestaoclinica.app.InterfaceMed;
import gestaoclinica.app.InterfaceEnf;
import gestaoclinica.app.InterfaceFarm;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.net.MalformedURLException;
import java.rmi.registry.LocateRegistry;

public class GPCRMIServer {
    public static void main(String[] args) {
        try {
            LocateRegistry.createRegistry(50001);
            System.out.println("RMI Registry iniciado na porta 50001.");


            // Faz o lookup do servidor GLM
            InterfaceGLMAcess gestorGLM = (InterfaceGLMAcess) Naming.lookup("rmi://localhost:50002/GLMAccess");
            System.out.println("Interface GLM associada ao GestorGPC com sucesso.");

            // Cria a instância do GestorGPC
            GestorGPC gestorGPC = new GestorGPC();
            gestorGPC.setGLMInterface(gestorGLM); // Associar o gestor GLM ao gestor GPC
            System.out.println("GestorGPC associado ao GestorGLM.");

            // Registar a interface do GPC no RMI registry
            Naming.rebind("rmi://localhost:50001/GPC", gestorGPC);
            System.out.println("Gestor GPC registado com sucesso no RMI Registry!");

            // Registar as interfaces de Medico, Enfermeiro, Farmaceutico e Manager
            InterfaceManager mng = gestorGPC;
            InterfaceMed med = gestorGPC;
            InterfaceEnf enf = gestorGPC;
            InterfaceFarm farm = gestorGPC;

            // Registar as interfaces no RMI Registry
            Naming.rebind("rmi://localhost:50001/MNG", mng);
            System.out.println("Interface Manager registada como 'MNG'.");

            Naming.rebind("rmi://localhost:50001/MED", med);
            System.out.println("Interface Med registada como 'MED'.");

            Naming.rebind("rmi://localhost:50001/ENF", enf);
            System.out.println("Interface Enf registada como 'ENF'.");

            Naming.rebind("rmi://localhost:50001/FARM", farm);
            System.out.println("Interface Farm registada como 'FARM'.");

        } catch (RemoteException | MalformedURLException e) {
            e.printStackTrace();
            System.out.println("Erro ao iniciar o servidor GPC.");
        } catch (NotBoundException e) {
            throw new RuntimeException(e);
        }
    }
}
