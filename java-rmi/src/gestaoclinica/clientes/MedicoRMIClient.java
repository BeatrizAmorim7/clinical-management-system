package gestaoclinica.clientes;

import gestaoclinica.modelo.Consulta;
import gestaoclinica.app.InterfaceGLM;
import gestaoclinica.app.InterfaceGLMAcess;
import gestaoclinica.app.InterfaceMed;

import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Scanner;

public class MedicoRMIClient {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            InterfaceMed med = (InterfaceMed) Naming.lookup("rmi://localhost:50001/MED");
            InterfaceGLMAcess glmAccess = (InterfaceGLMAcess) Naming.lookup("rmi://localhost:50002/GLMAccess");

            System.out.println("Ligado ao servidor Médico.");

            // Adicionar consulta
            System.out.println("A adicionar consulta...");
            adicionarConsulta(med, scanner);
            esperarEnter(scanner, "Consulta adicionada. Pressione Enter para listar as consultas do médico.");

            // Listar consultas do médico
            System.out.println("A listar consultas do médico...");
            listarConsultas(med, scanner);
            esperarEnter(scanner, "Consultas listadas.");


            System.out.println("A operação foi concluída.");

        } catch (NotBoundException | MalformedURLException | RemoteException e) {
            e.printStackTrace();
        }
    }

    private static void adicionarConsulta(InterfaceMed med, Scanner scanner) throws RemoteException {
        // Simulando a adição de uma consulta com medicamentos
        System.out.print("ID do utente: ");
        String idUtente = scanner.nextLine();

        System.out.print("ID do médico: ");
        String idMedico = scanner.nextLine();

        LocalDateTime dataHoraConsulta = LocalDateTime.now();
        System.out.println("Data e hora da consulta: " + dataHoraConsulta);

        System.out.print("Medicamentos/observações: ");
        String medicamentos = scanner.nextLine();

        String idReceita = med.adicionarConsulta(idUtente, idMedico, dataHoraConsulta, medicamentos);
        System.out.println("Consulta adicionada com sucesso! ID da receita: " + idReceita);
    }

    private static void listarConsultas(InterfaceMed med, Scanner scanner) throws RemoteException {
        System.out.print("ID do médico: ");
        String idMedico = scanner.nextLine();

        Map<String, Consulta> consultasMedico = med.listarConsultasMedico(idMedico);
        if (!consultasMedico.isEmpty()) {
            for (Map.Entry<String, Consulta> entry : consultasMedico.entrySet()) {
                System.out.println("ID da Consulta: " + entry.getKey());
                System.out.println("Detalhes: " + entry.getValue());
            }
        } else {
            System.out.println("Nenhuma consulta encontrada para o médico " + idMedico + ".");
        }
    }

    private static void esperarEnter(Scanner scanner, String mensagem) {
        System.out.println("\n" + mensagem);
        System.out.println("Pressione Enter para continuar...");
        scanner.nextLine(); // Espera pelo Enter do usuário
    }
}
