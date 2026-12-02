package gestaoclinica.clientes;

import gestaoclinica.modelo.Enfermeiro;
import gestaoclinica.modelo.Farmaceutico;
import gestaoclinica.modelo.Medico;
import gestaoclinica.modelo.Utente;
import gestaoclinica.app.InterfaceManager;

import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Scanner;

public class AdminRMIClient {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            InterfaceManager mng = (InterfaceManager) Naming.lookup("rmi://localhost:50001/MNG");
            System.out.println("Conectado ao servidor Admin.");

            // Regista utentes
            System.out.println("A registar utentes...");
            registarUtentes(mng);
            esperarEnter(scanner, "Utentes registados. Pressione Enter para continuar com o registo de médicos."); // Espera por Enter para continuar

            // Regista médicos
            System.out.println("A registar médicos...");
            registarMedicos(mng);
            esperarEnter(scanner, "Médicos registados. Pressione Enter para continuar com o registo de enfermeiros.");

            // Regista enfermeiros
            System.out.println("A registar enfermeiros...");
            registarEnfermeiros(mng);
            esperarEnter(scanner, "Enfermeiros registados. Pressione Enter para continuar com o registo de farmacêuticos.");

            // Regista farmacêuticos
            System.out.println("A registar farmacêuticos...");
            registarFarmaceuticos(mng);
            esperarEnter(scanner, "Farmacêuticos registados. Pressione Enter para listar todos os utentes.");

            // Listar todos os utentes
            System.out.println("A listar todos os utentes...");
            listarUtentes(mng);
            esperarEnter(scanner, "Utentes listados. Pressione Enter para listar todos os médicos.");

            // Listar todos os médicos
            System.out.println("A listar todos os médicos...");
            listarMedicos(mng);
            esperarEnter(scanner, "Médicos listados. Pressione Enter para listar todos os enfermeiros.");

            // Listar todos os enfermeiros
            System.out.println("A listar todos os enfermeiros...");
            listarEnfermeiros(mng);
            esperarEnter(scanner, "Enfermeiros listados. Pressione Enter para listar todos os farmacêuticos.");

            // Listar todos os farmacêuticos
            System.out.println("A listar todos os farmacêuticos...");
            listarFarmaceuticos(mng);
            esperarEnter(scanner, "Farmacêuticos listados. Pressione Enter para ver as consultas por especialidade.");

            // Consultas por especialidade
            System.out.println("Consultas por Especialidade:");
            Map<String, Integer> consultasEspecialidade = mng.consultasPorEspecialidade();
            for (Map.Entry<String, Integer> entry : consultasEspecialidade.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue());
            }
            esperarEnter(scanner, "Consultas por especialidade listadas. Pressione Enter para ver consultas por médico.");

            // Consultas por Médico
            System.out.println("\nConsultas por Médico:");
            Map<String, Integer> consultasMedico = mng.consultasPorMedico();
            for (Map.Entry<String, Integer> entry : consultasMedico.entrySet()) {
                System.out.println("ID Médico: " + entry.getKey() + ", Consultas: " + entry.getValue());
            }
            esperarEnter(scanner, "Consultas por médico listadas. Pressione Enter para ver consultas por faixa etária.");

            // Consultas por Faixa Etária
            System.out.println("\nConsultas por Faixa Etária:");
            Map<String, Integer> consultasFaixaEtaria = mng.consultasPorFaixaEtaria();
            for (Map.Entry<String, Integer> entry : consultasFaixaEtaria.entrySet()) {
                System.out.println("Faixa Etária: " + entry.getKey() + ", Consultas: " + entry.getValue());
            }
            esperarEnter(scanner, "Consultas por faixa etária listadas. Pressione Enter para ver os medicamentos mais prescritos.");

            // Medicamentos Mais Prescritos
            System.out.println("\nMedicamentos Mais Prescritos:");
            Map<String, Integer> medicamentosPrescritos = mng.medicamentosMaisPrescritos();
            for (Map.Entry<String, Integer> entry : medicamentosPrescritos.entrySet()) {
                System.out.println("Medicamento: " + entry.getKey() + ", Quantidade Prescrita: " + entry.getValue());
            }
            esperarEnter(scanner, "Medicamentos mais prescritos listados. Pressione Enter para ver a taxa de receitas por paciente.");

            // Taxa de Receitas por Paciente
            System.out.println("\nTaxa de Receitas por Paciente:");
            Map<String, Double> receitasPaciente = mng.taxaReceitasPorPaciente();
            for (Map.Entry<String, Double> entry : receitasPaciente.entrySet()) {
                System.out.println("ID Paciente: " + entry.getKey() + ", Taxa de Receitas: " + entry.getValue());
            }
            esperarEnter(scanner, "Taxa de receitas por paciente listada. Pressione Enter para concluir.");

            System.out.println("A operação foi concluída.");

        } catch (NotBoundException | MalformedURLException | RemoteException e) {
            e.printStackTrace();
        }
    }

    private static void registarUtentes(InterfaceManager mng) throws RemoteException {
        mng.registarUtente("U001", "Ana Silva", LocalDate.of(1990, 5, 14), "912345678", "Rua das Flores, 123");
        mng.registarUtente("U002", "João Pereira", LocalDate.of(1985, 8, 22), "919876543", "Avenida Central, 456");
        System.out.println("Utentes registados.");
    }

    private static void registarMedicos(InterfaceManager mng) throws RemoteException {
        mng.inserirMedico("M001", "Inês Monteiro", "Pediatria");
        System.out.println("Médicos registados.");
    }

    private static void registarEnfermeiros(InterfaceManager mng) throws RemoteException {
        mng.inserirEnfermeiro("E001", "Joana Marques");
        System.out.println("Enfermeiros registados.");
    }

    private static void registarFarmaceuticos(InterfaceManager mng) throws RemoteException {
        mng.inserirFarmaceutico("FARM001", "Ana Martins");
        System.out.println("Farmacêuticos registados.");
    }

    private static void listarUtentes(InterfaceManager mng) throws RemoteException {
        Map<String, Utente> utentes = mng.listarUtentes();
        for (Map.Entry<String, Utente> entry : utentes.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue().getNome());
        }
    }

    private static void listarMedicos(InterfaceManager mng) throws RemoteException {
        Map<String, Medico> medicos = mng.listarMedicos();
        for (Map.Entry<String, Medico> entry : medicos.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue().getNome());
        }
    }

    private static void listarEnfermeiros(InterfaceManager mng) throws RemoteException {
        Map<String, Enfermeiro> enfermeiros = mng.listarEnfermeiros();
        for (Map.Entry<String, Enfermeiro> entry : enfermeiros.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue().getNome());
        }
    }

    private static void listarFarmaceuticos(InterfaceManager mng) throws RemoteException {
        Map<String, Farmaceutico> farmaceuticos = mng.listarFarmaceuticos();
        for (Map.Entry<String, Farmaceutico> entry : farmaceuticos.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue().getNome());
        }
    }

    private static void esperarEnter(Scanner scanner, String mensagem) {
        System.out.println("\n" + mensagem);
        System.out.println("Pressione Enter para continuar...");
        scanner.nextLine();
    }
}
