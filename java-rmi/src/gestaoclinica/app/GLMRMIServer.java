package gestaoclinica.app;

import gestaoclinica.gestores.GestorGLM;

import java.net.MalformedURLException;
import java.rmi.Naming;
// import java.rmi.RMISecurityManager;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;

public class GLMRMIServer {
    public static void main(String[] args) {

        try {
            LocateRegistry.createRegistry(50002);
            System.out.println("RMI Registry iniciado na porta 50002.");


            InterfaceGLM glm = new GestorGLM();
            InterfaceGLMAcess glmAccess = (InterfaceGLMAcess) glm; // Casting se necessário

            Naming.rebind("rmi://localhost:50002/GLM", glm);
            System.out.println("Interface GLM registada como 'GLM'.");

            Naming.rebind("rmi://localhost:50002/GLMAccess", glmAccess);
            System.out.println("Interface GLMAcess registada como 'GLMAccess'.");



        } catch (RemoteException e) {
            throw new RuntimeException(e);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
    }
}
