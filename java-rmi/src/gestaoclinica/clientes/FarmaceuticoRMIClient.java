package gestaoclinica.clientes;

// vai usar InterfaceFarm

import gestaoclinica.modelo.Fornecedor;
import gestaoclinica.modelo.Medicamento;
import gestaoclinica.app.InterfaceFarm;
import gestaoclinica.app.InterfaceGLM;
import gestaoclinica.app.InterfaceGLMAcess;

import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class FarmaceuticoRMIClient {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            InterfaceFarm farm = (InterfaceFarm) Naming.lookup("rmi://localhost:50001/FARM");
            InterfaceGLM glm = (InterfaceGLM) Naming.lookup("rmi://localhost:50002/GLM");

            System.out.println("Ligado ao servidor Farmacêutico.");

            // Registar fornecedores
            System.out.println("A registar fornecedores...");
            registarFornecedores(glm);
            esperarEnter(scanner, "Fornecedores registados. Pressione Enter para adicionar medicamentos.");

            // Adicionar medicamentos
            System.out.println("A adicionar medicamentos...");
            adicionarMedicamentos(glm);
            esperarEnter(scanner, "Medicamentos adicionados. Pressione Enter para dispensar medicamentos.");

            //Dispnsar medicamentos
            System.out.println("A dispensar medicamentos...");
            dispensarMedicamentos(farm, glm, scanner);
            System.out.println("Medicamentos dispensados com sucesso. Pressione enter para registar aquisições");


            // Registar aquisições
            System.out.println("A registar aquisições...");
            registarAquisicoes(glm);
            esperarEnter(scanner, "Aquisições registadas. Pressione Enter para consultar o stock de medicamentos.");

            // Consultar stock de medicamentos
            System.out.println("A consultar stock de medicamentos...");
            consultarStock(glm, scanner);
            esperarEnter(scanner, "Consulta de stock concluída. Pressione Enter para verificar um medicamento.");

            // Verificar medicamento
            System.out.println("A verificar medicamento...");
            verificarMedicamento(glm, scanner);
            esperarEnter(scanner, "Verificação do medicamento concluída. Pressione Enter para consultar o fornecedor.");

            // Consultar fornecedor
            System.out.println("A consultar fornecedor...");
            consultarFornecedor(glm);
            esperarEnter(scanner, "Consulta do fornecedor concluída. Pressione Enter para alterar o contacto de um fornecedor.");

            // Alterar contacto de fornecedor
            System.out.println("A alterar contacto do fornecedor...");
            alterarContacto(glm);
            esperarEnter(scanner, "Alteração de contacto concluída. Pressione Enter para listar fornecedores por tipo.");

            // Listar fornecedores por tipo
            System.out.println("A listar fornecedores por tipo...");
            listarFornecedoresPorTipo(glm);
            esperarEnter(scanner, "Listagem concluída. Pressione Enter para listar fornecedores por localidade.");

            // Listar fornecedores por localidade
            System.out.println("A listar fornecedores por localidade...");
            listarFornecedoresPorLocalidade(glm);
            esperarEnter(scanner, "Listagem concluída. Pressione Enter para listar artigos fornecidos.");

            // Listar artigos fornecidos por um fornecedor
            System.out.println("A listar artigos fornecidos por todos os fornecedores...");
            listarArtigosFornecedores(glm);
            esperarEnter(scanner, "Listagem de artigos concluída. Pressione Enter para listar todos os fornecedores.");

            // Listar todos os fornecedores
            System.out.println("A listar todos os fornecedores...");
            listarTodosFornecedores(glm);

            System.out.println("A operação foi concluída.");

        } catch (NotBoundException | MalformedURLException | RemoteException e) {
            e.printStackTrace();
        }
    }

    private static void registarFornecedores(InterfaceGLM glm) throws RemoteException {
        glm.registarFornecedor("F001", "912345678", "medicamentos", "Lisboa", "MED001", 5.50, "MED002", 8.20);
        glm.registarFornecedor("F002", "913456789", "artigos", "Porto", "MED007", 2.50, "MED008", 5.20);
        glm.registarFornecedor("F003", "914567890", "medicamentos", "Coimbra", "MED003", 4.50, "MED004", 6.20);
        glm.registarFornecedor("F004", "915678901", "artigos", "Braga", "MED009", 3.50, "MED010", 4.70);
        glm.registarFornecedor("F005", "916789012", "medicamentos", "Faro", "MED005", 4.80, "MED006", 7.60, "MED001", 4.50);
        glm.registarFornecedor("F006", "917890123", "artigos", "Lisboa", "MED009", 3.20, "MED010", 5.90);
        System.out.println("Fornecedores registados com sucesso.");
    }

    private static void adicionarMedicamentos(InterfaceGLM glm) throws RemoteException {
        Medicamento med1 = glm.adicionaMedicamento("MED001", "Paracetamol", "F001", 100, 20);
        Medicamento med2 = glm.adicionaMedicamento("MED002", "Ibuprofeno", "F001", 150, 30);
        Medicamento med3 = glm.adicionaMedicamento("MED003", "Amoxicilina", "F003", 200, 40);
        Medicamento med4 = glm.adicionaMedicamento("MED004", "Aspirina", "F003", 120, 25);
        Medicamento med5 = glm.adicionaMedicamento("MED005", "Omeprazol", "F005", 180, 35);
        Medicamento med6 = glm.adicionaMedicamento("MED006", "Cetirizina", "F005", 140, 28);
        Medicamento med7 = glm.adicionaMedicamento("MED007", "Gaze", "F002", 250, 50);
        Medicamento med8 = glm.adicionaMedicamento("MED008", "Máscaras Cirúrgicas", "F004", 1000, 200);
        Medicamento med9 = glm.adicionaMedicamento("MED009", "Luvas descartáveis", "F006", 500, 100);
        Medicamento med10 = glm.adicionaMedicamento("MED010", "Seringas 10ml", "F006", 300, 50);
        System.out.println("Medicamentos registados com sucesso.");
    }


    private static void dispensarMedicamentos(InterfaceFarm farm, InterfaceGLM glm, Scanner scanner) throws RemoteException {
        System.out.print("ID da receita: ");
        String idReceita = scanner.nextLine();

        System.out.print("ID do farmacêutico: ");
        String idFarmaceutico = scanner.nextLine();

        // Usando a data e hora atuais para a dispensação
        LocalDateTime dataHoraDispensa = LocalDateTime.now();

        // Chama o método dispensarMedicamento com a data e hora
        farm.dispensaMedicamento(idReceita, idFarmaceutico, dataHoraDispensa);

        System.out.println("Medicamentos dispensados com sucesso.");

        // Agora, obtenha os alertas de estoque baixo diretamente do GLM
        List<String> alertas = glm.alertarStockBaixo();  // Aqui chamamos o método do GLM
        if (!alertas.isEmpty()) {
            System.out.println("Alertas de Stock Baixo:");
            for (String alerta : alertas) {
                System.out.println(alerta);  // Exibe cada alerta de estoque baixo
            }
        } else {
            System.out.println("Nenhum alerta de stock baixo.");
        }
    }



    private static void registarAquisicoes(InterfaceGLM glm) throws RemoteException {
        glm.registaAquisicao("MED001", 50, "F001");
        glm.registaAquisicao("MED002", 100, "F001");
        glm.registaAquisicao("MED003", 120, "F003");
        glm.registaAquisicao("MED004", 80, "F003");
        glm.registaAquisicao("MED005", 150, "F005");
        glm.registaAquisicao("MED006", 100, "F005");
        glm.registaAquisicao("MED007", 300, "F002");
        glm.registaAquisicao("MED009", 500, "F004");
        glm.registaAquisicao("MED009", 200, "F006");
        glm.registaAquisicao("MED010", 180, "F006");
        System.out.println("Aquisições registadas com sucesso.");
    }

    private static void consultarStock(InterfaceGLM glm, Scanner scanner) throws RemoteException {
        System.out.print("Código do medicamento: ");
        String codigo = scanner.nextLine();

        int stock = glm.obterStockMedicamento(codigo);
        System.out.println("Stock atual do medicamento " + codigo + ": " + stock);
    }

    private static void verificarMedicamento(InterfaceGLM glm, Scanner scanner) throws RemoteException {
        System.out.print("Código do medicamento a verificar:");
        String codigo = scanner.nextLine();

        Medicamento med = glm.verificarMedicamento(codigo);
        System.out.println("Medicamento encontrado: " + med.getCodigo() + " - " + med.getDescricao());
    }

//AQUI QUEREM COMO ESTÁ OU INSERIMOS NO SCANNER?
    private static void consultarFornecedor(InterfaceGLM glm) throws RemoteException {
        Fornecedor fornecedorConsultado = glm.consultarFornecedor("F001");
        System.out.println("Fornecedor encontrado: " + fornecedorConsultado.getIdFornecedor());
    }

//AQUI QUEREM COMO ESTÁ OU INSERIMOS NO SCANNER?
    private static void alterarContacto(InterfaceGLM glm) throws RemoteException {
        glm.alteraContacto("F001", "938765432");
        System.out.println("Contacto alterado com sucesso.");
    }

////AQUI QUEREM COMO ESTÁ OU INSERIMOS NO SCANNER?
    private static void listarFornecedoresPorTipo(InterfaceGLM glm) throws RemoteException {
        List<String> fornecedoresPorTipo = glm.fornecedoresPorTipo("medicamentos");
        for (String id : fornecedoresPorTipo) {
            System.out.println("Fornecedor ID: " + id);
        }
    }

//AQUI QUEREM COMO ESTÁ OU INSERIMOS NO SCANNER?
    private static void listarFornecedoresPorLocalidade(InterfaceGLM glm) throws RemoteException {
        List<String> fornecedoresPorLocalidade = glm.fornecedoresPorLocalidade("Lisboa");
        for (String id : fornecedoresPorLocalidade) {
            System.out.println("Fornecedor ID: " + id);
        }
    }

    private static void listarArtigosFornecedores(InterfaceGLM glm) throws RemoteException {
        String[] artigosfornecedores = {"F001", "F002", "F003", "F004", "F005", "F006"};
        for (String fornecedor : artigosfornecedores) {
            System.out.println("\nFornecedor: " + fornecedor);
            List<String> artigos = glm.listarArtigos(fornecedor);
            if (artigos.isEmpty()) {
                System.out.println("Nenhum artigo fornecido.");
            } else {
                for (String artigo : artigos) {
                    System.out.println("Artigo fornecido: " + artigo);
                }
            }
        }
    }

    private static void listarTodosFornecedores(InterfaceGLM glm) throws RemoteException {
        List<Fornecedor> fornecedores = glm.listarFornecedores();
        for (Fornecedor f : fornecedores) {
            System.out.println("Fornecedor: " + f.getIdFornecedor() + " - Localidade: " + f.getLocalidade());
        }
    }

    private static void esperarEnter(Scanner scanner, String mensagem) {
        System.out.println("\n" + mensagem);
        System.out.println("Pressione Enter para continuar...");
        scanner.nextLine(); // Espera pelo Enter do usuário
    }
}
