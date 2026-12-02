package gestaoclinica.gestores;

import gestaoclinica.app.InterfaceGLMAcess;
import gestaoclinica.modelo.*;
import gestaoclinica.app.*;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

// Colocar todos métodos de Gestão de Processo Clínico aqui:
public class GestorGPC extends UnicastRemoteObject implements InterfaceGPC, InterfaceEnf, InterfaceMed, InterfaceManager, InterfaceFarm {
    private InterfaceGLMAcess gestorGLMA;
    // a interface GLMAccess vai ter só os métodos que o GPC pode aceder. Tudo o que for de logistica especificamnete, fica para a interface farmaceutico!!
    private Map<String, Utente> mapaUtentes;
    private Map<String, Receita> receitasGlobal;
    private Map<String, Consulta> consultasGlobal; // Mapa global de consultas (idConsulta -> Consulta)
    private Map<String, Medico> mapaMedicos;
    private Map<String, Enfermeiro> mapaEnfermeiros;
    private Map<String, Farmaceutico> mapaFarmaceuticos;
    private Map<String, Dispensa> mapaDispensas;



    public GestorGPC() throws RemoteException {
        super(); // UnicastRemoteObject
        // Mapas globais:
        // HashMap nao há ids repetidos (nao ha keys repetidas).
        this.mapaUtentes = new HashMap<>();
        this.receitasGlobal = new HashMap<>();
        this.consultasGlobal = new HashMap<>();
        this.mapaMedicos = new HashMap<>();
        this.mapaEnfermeiros = new HashMap<>();
        this.mapaFarmaceuticos = new HashMap<>();
        this.mapaDispensas = new HashMap<>();
    }

    public void setGLMInterface(InterfaceGLMAcess gestorGLMA) throws RemoteException {
        this.gestorGLMA = gestorGLMA;
    }
    
//INSERIR AGENTES E UTENTES ----------------------------------------------------------------------------------------------


    //Inserir médico
    public Medico inserirMedico(String idAgente, String nome, String especialidade) {
        Medico medico = new Medico(idAgente, nome, especialidade);
        mapaMedicos.put(medico.getIdAgente(), medico);
        return medico;
    }


    //Inserir enfermeiro
    public Enfermeiro inserirEnfermeiro(String idAgente, String nome) {
        Enfermeiro enfermeiro = new Enfermeiro(idAgente,nome);
        mapaEnfermeiros.put(enfermeiro.getIdAgente(), enfermeiro);
        return enfermeiro;
    }


    // Inserir farmaceutico
    public Farmaceutico inserirFarmaceutico(String idAgente, String nome) {
        Farmaceutico farm = new Farmaceutico(idAgente, nome);
        mapaFarmaceuticos.put(farm.getIdAgente(), farm);
        return farm;
    }


    // Inserir utente
    public Utente registarUtente(String numeroSaude, String nome, LocalDate dataNascimento, String telemovel, String morada) throws RemoteException {
        Utente utente = new Utente(numeroSaude, nome, dataNascimento, telemovel, morada);
        if (mapaUtentes.containsKey(utente.getNumeroSaude())) {
            System.out.println("Erro: Utente já registado com o ID " + utente.getNumeroSaude());
            throw new RemoteException("Utente já registado com este ID.");
        }
        mapaUtentes.put(utente.getNumeroSaude(), utente);
        System.out.println("Utente registrado: " + utente.getNumeroSaude() + " - " + utente.getNome());
        return utente;
    }



//CONSULTAS POR ID ----------------------------------------------------------------------------------------------
    
    public Enfermeiro getEnfermeiro(String id) {
        return mapaEnfermeiros.get(id);
    }

    public Medico getMedico(String id) {
        return mapaMedicos.get(id);
    }

    public Utente getUtente(String id) {
        return mapaUtentes.get(id);
    }

    public Receita getReceita(String id) {
        return receitasGlobal.get(id);
    }

    public Consulta getConsulta(String id) {
        return consultasGlobal.get(id);

    }


// ADICIONAR CONSULTA ----------------------------------------------------------------------------------------------


    public String adicionarConsulta(String numeroSaude, String idAgente, LocalDateTime dataHora, String descricao) throws RemoteException {
        Medico medico = mapaMedicos.get(idAgente); // Tenta procurar o médico diretamente
        if (medico == null) { // Se não for médico, tenta procurar como enfermeiro
            Enfermeiro enfermeiro = mapaEnfermeiros.get(idAgente);
            if (enfermeiro == null) {
                throw new RemoteException("Agente não encontrado: " + idAgente);
            }
            Consulta consulta = new Consulta(numeroSaude,idAgente,dataHora,descricao);
            consultasGlobal.put(consulta.getIdConsulta(), consulta);
            mapaEnfermeiros.get(idAgente).getConsultasEfetuadas().put(consulta.getIdConsulta(), consulta);
            mapaUtentes.get(numeroSaude).getConsultas().put(consulta.getIdConsulta(), consulta);
        }
        Consulta consulta = new Consulta(numeroSaude,idAgente,dataHora,descricao);
        consultasGlobal.put(consulta.getIdConsulta(), consulta);
        mapaMedicos.get(idAgente).getConsultasEfetuadas().put(consulta.getIdConsulta(), consulta);
        mapaUtentes.get(numeroSaude).getConsultas().put(consulta.getIdConsulta(), consulta);

        Receita receita = new Receita(numeroSaude, idAgente, dataHora);
        boolean temMedicamento = false; // Flag para verificar se há medicamentos na receita
        System.out.println(receita.getIdReceita());

        String[] medicamentosInfo = descricao.split(","); // Exemplo de formato: "med1:2, med2:1" -> ["med1:2" , "med2:1"]

        for (String info : medicamentosInfo) {
            String[] codigo_quant = info.split(":"); // "med1:2" -> [med1, 2]

            if (codigo_quant.length == 2) {
                String codMedicamento = codigo_quant[0].trim(); // trim tira os espaços
                int quantidade = Integer.parseInt(codigo_quant[1].trim()); // converter string de numeros em numeros inteiros

                Medicamento medicamento = gestorGLMA.verificarMedicamento(codMedicamento); // verifica se existe pelo menos um medicamento
                if (medicamento == null) {
                    throw new RemoteException("Medicamento não encontrado: " + codMedicamento);
                } else {
                    receita.getListaMedicamentos().add(medicamento); // Lista de objetos Medicamento
                    receita.getmapaQuantidades().put(codMedicamento, quantidade);
                    temMedicamento = true; // Marca que há pelo menos um medicamento na receita
                }
            } else {
                // Se não tiver ":" nao é medicamento, é informaçao adicioanl
                System.out.println("(não é um medicamento): " + info);
            }
        }

        // Verifica se há medicamentos na receita antes de guardar
        if (temMedicamento) {
            receitasGlobal.put(receita.getIdReceita(), receita);
            mapaMedicos.get(idAgente).getReceitasEmitidas().put(receita.getIdReceita(), receita);
            mapaUtentes.get(numeroSaude).getReceitas().put(receita.getIdReceita(), receita);
            return receita.getIdReceita();
        } else {
            // Apenas uma consulta normal, sem receita
            System.out.println("Consulta adicionada sem emissão de receita.");
            return null;
        }


    }



    // DISPENSA DE MEDICAMENTO ---------------------------------------------------------------------------------------------
    public synchronized void dispensaMedicamento(String idReceita, String idFarmaceutico, LocalDateTime dataHora) throws RemoteException {
        Farmaceutico farmaceutico = mapaFarmaceuticos.get(idFarmaceutico);
        if (farmaceutico == null) {
            throw new RemoteException("farmaceutico não encontrado.");
        }

        Receita receita = receitasGlobal.get(idReceita);
        if (receita == null) {
            throw new RemoteException("Receita não encontrada.");
        }

        // Verifica se a receita já foi validada
        if (receita.isValidada()) {
            throw new RemoteException("Esta receita já foi validada.");
        }
        Map<String, Integer> medicamentosDispensados = new HashMap<>();
        Map<String, Integer> medicamentosNaoDispensados = new HashMap<>();


        for (Map.Entry<String, Integer> entry : receita.getmapaQuantidades().entrySet()){
            // a cada key:value
            String codigoMedicamento = entry.getKey();
            int quantidade = entry.getValue();

            // Verifica se o medicamento existe no sistema
            Medicamento medicamento = gestorGLMA.verificarMedicamento(codigoMedicamento);
            if (medicamento == null) {
                medicamentosNaoDispensados.put(codigoMedicamento, quantidade);
                continue;
            }
            gestorGLMA.registarConsumoMedicamento(codigoMedicamento, quantidade);
            medicamentosDispensados.put(codigoMedicamento, quantidade);
        }

        if (medicamentosNaoDispensados.isEmpty()) {
            receita.setValidada(true); // Marca a receita como validada
            System.out.println("Todos os medicamentos foram dispensados e a receita foi validada!");
        } else {
            // Atualiza a receita com os medicamentos que não foram dispensados
            receita.getmapaQuantidades().clear();
            receita.getmapaQuantidades().putAll(medicamentosNaoDispensados);
            System.out.println("Nem todos os medicamentos foram dispensados. Receita atualizada com os medicamentos restantes.");
        }

        Dispensa dispensa = new Dispensa(idReceita,idFarmaceutico,dataHora,medicamentosDispensados);
        mapaDispensas.put(dispensa.getIdDispensa(), dispensa);
        farmaceutico.getDispensasEfetuadas().put(dispensa.getIdDispensa(), dispensa);
    }





// VER RECEITAS POR IDUTENTE -------------------------------------------------------------------------------------------

    public Map<String, Receita> obterReceitasUtente(String idUtente) throws RemoteException {
        Map<String, Receita> receitasUtente = new HashMap<>();

        for (String id : mapaUtentes.keySet()) {
            if (mapaUtentes.get(id).getNumeroSaude().equals(idUtente)) {
                receitasUtente = mapaUtentes.get(id).getReceitas();
            }
        }
        return receitasUtente;
        // Retorna as receitas do utente.
        // getReceitas esta na classe Utente e retorna um MAPA de receitas (idReceita, receita)
    }

// VER TODAS AS CONSULTAS------------------------------------------------------------------

    public Map<String, Consulta> listarConsultas() {
        return consultasGlobal;
    }


    // VER MÉDICOS PELA SUA ESPECIALIDADE ---------------------------------------------------------
    public Map<String, Medico> listarMedicosEspecialidade(String especialidade) {
        Map<String, Medico> medicosEspecialidade = new HashMap<>();
        for (Map.Entry<String, Medico> entry : mapaMedicos.entrySet()) {
            Medico medico = entry.getValue();
            if (medico.getEspecialidade().equalsIgnoreCase(especialidade)) {
                medicosEspecialidade.put(entry.getKey(), medico);
            }
        }
        return medicosEspecialidade;
    }


    //VER CONSULTAS DO UTENTE ----------------------------------------------------------------------------------------------

    public Map<String, Consulta> verAtosClinicos(String idUtente) throws RemoteException {
        Utente utente = mapaUtentes.get(idUtente);
        if (utente == null) {
            throw new RemoteException("Utente não encontrado.");
        }
        return utente.getConsultas();
    }


    //VER TODAS AS CONSULTAS DO MÉDICO -----------------------------------------------------------------------------------

    public Map<String, Consulta> listarConsultasMedico(String idMedico) throws RemoteException {
        Medico medico = mapaMedicos.get(idMedico);
        if (medico == null) {
            throw new RemoteException("Médico não encontrado.");
        }
        return medico.getConsultasEfetuadas();
    }


// VER AGENDA DE CONSULTAS DE ENFERMAGEM E MÉDICOS NO DIA -------------- -------------------------------------------------

    //não sei se isto está muito bem
    public void listarAtosClinicosPorDia(LocalDate dia) throws RemoteException {

        // Lista para armazenar todas as consultas do dia
        List<Consulta> atosClinicosDoDia = new ArrayList<>();

        // Percorrer as consultas de médicos
        for (Medico medico : mapaMedicos.values()) {
            Map<String, Consulta> consultasMedico = medico.getConsultasEfetuadas();
            for (Consulta consulta : consultasMedico.values()) {
                if (consulta.getDataHora().toLocalDate().equals(dia)) {
                    atosClinicosDoDia.add(consulta);
                }
            }
        }

        // Percorrer as consultas de enfermeiros
        for (Enfermeiro enfermeiro : mapaEnfermeiros.values()) {
            Map<String, Consulta> consultasEnfermeiro = enfermeiro.getConsultasEfetuadas();
            for (Consulta consulta : consultasEnfermeiro.values()) {
                if (consulta.getDataHora().toLocalDate().equals(dia)) {
                    atosClinicosDoDia.add(consulta);
                }
            }
        }

        // Verificar se encontrou consultas para o dia
        if (!atosClinicosDoDia.isEmpty()) {
            System.out.println("Atos clínicos realizados no dia " + dia + ":");
            for (Consulta consulta : atosClinicosDoDia) {
                System.out.println(consulta);
            }
        } else {
            System.out.println("Nenhum ato clínico encontrado para o dia " + dia + ".");
        }
    }

// GESTÃO DA INFORMAÇÃO DO UTENTE --------------------------------------------------------------------------------------------------------
    // para mim o que fizemos até aqui também conta como gestão da informação do utente, isto é bem básico

    // atualizar telemovel utente
    public void alteraTelemovel(String id, String telemovel) {
        Utente utente = mapaUtentes.get(id);
        if (utente == null) {
            throw new IllegalArgumentException("Utente com ID " + id + " não encontrado.");
        }

        // Verifica se o contacto já pertence a outro utente
        for (Utente u : mapaUtentes.values()) {
            if (u.getTelemovel().equals(telemovel) && !u.getNumeroSaude().equals(id)) {
                throw new IllegalArgumentException("O contacto já está associado a outro utente.");
            }
        }
        utente.setTelemovel(telemovel);
    }

    // atualizar morda utente
    public void alteraMorada(String id, String morada) {
        // verifica se o utente com este id existe
        Utente utente = mapaUtentes.get(id);
        if (utente == null) {
            throw new IllegalArgumentException("Utente com ID " + id + " não encontrado.");
        }
        utente.setMorada(morada);
    }


// ESTATÍSTICAS -------------------------------------------------------------------------------------------------------------------------------------

    // consultas por especialidade
    public Map<String, Integer> consultasPorEspecialidade() {
        Map<String, Integer> res = new HashMap<>();

        for (Consulta consulta : consultasGlobal.values()) {

            String idMedico = consulta.getIdProfissional();
            Medico medico = mapaMedicos.get(idMedico);

            if (medico != null) {
                String especialidade = medico.getEspecialidade();

                // atualiza o contador se a especilidade já existir ou cria a especialidade se ainda não existir
                res.put(especialidade, res.getOrDefault(especialidade, 0) + 1);
            }
        }
        return res;
    }


    //consultas por médico
    public Map<String, Integer> consultasPorMedico() {
        Map<String, Integer> res = new HashMap<>();

        for (Medico medico : mapaMedicos.values()) {
            int numeroConsultas = medico.getConsultasEfetuadas().size();
            res.put(medico.getIdAgente(), numeroConsultas);
        }

        return res;
    }


    //consultas por faixa etária

    private int calcularIdade(LocalDate dataNascimento) {
        return LocalDate.now().getYear() - dataNascimento.getYear();
    }

    private String definirFaixaEtaria(int idade) {
        if (idade <= 18) return "0-18";
        if (idade <= 40) return "19-40";
        if (idade <= 60) return "41-60";
        return "61+";
    }

    public Map<String, Integer> consultasPorFaixaEtaria() {
        Map<String, Integer> res = new HashMap<>();

        for (Utente utente : mapaUtentes.values()) {
            int idade = calcularIdade(utente.getDataNascimento()); // Função para calcular a idade
            String faixaEtaria = definirFaixaEtaria(idade); // Função para definir a faixa etária

            res.put(faixaEtaria, res.getOrDefault(faixaEtaria, 0) + 1);
        }

        return res;
    }


    // medicamentos mais prescritos

    public Map<String, Integer> medicamentosMaisPrescritos() {
        Map<String, Integer> res = new HashMap<>();

        for (Receita receita : receitasGlobal.values()) {

            for (Map.Entry<String, Integer> entry : receita.getmapaQuantidades().entrySet()) {
                String codMedicamento = entry.getKey();
                int quantidade = entry.getValue();

                res.put(codMedicamento, res.getOrDefault(codMedicamento, 0) + quantidade);
            }
        }

        return res;
    }


    // taxa de receitas por paciente

    public Map<String, Double> taxaReceitasPorPaciente() {
        Map<String, Double> res = new HashMap<>();

        for (Utente utente : mapaUtentes.values()) {
            int totalReceitas = utente.getReceitas().size();

            int totalConsultas = utente.getConsultas().size();

            double taxa = totalConsultas > 0 ? (double) totalReceitas / totalConsultas : 0.0;

            res.put(utente.getNumeroSaude(), taxa);
        }


        return res; // Retorna o mapa com o ID do utente e a taxa de receitas
    }

    //métodos para conseguirmos ver se estamos mesmo a adicionar cenas no GPC

    @Override
    public Map<String, Medico> listarMedicos() throws RemoteException {
        return mapaMedicos; // Retorna o mapa de médicos corretamente
    }

    @Override
    public Map<String, Enfermeiro> listarEnfermeiros() throws RemoteException {
        return mapaEnfermeiros; // Retorna o mapa de enfermeiros corretamente
    }

    @Override
    public Map<String, Farmaceutico> listarFarmaceuticos() throws RemoteException {
        return mapaFarmaceuticos; // Retorna o mapa de farmacêuticos corretamente
    }

    public Map<String, Utente> listarUtentes() throws RemoteException{
        return mapaUtentes;
    }

}



