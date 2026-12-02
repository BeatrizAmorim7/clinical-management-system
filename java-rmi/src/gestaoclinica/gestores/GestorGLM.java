package gestaoclinica.gestores;

import gestaoclinica.modelo.Consulta;
import gestaoclinica.modelo.Fornecedor;
import gestaoclinica.modelo.Medicamento;
import gestaoclinica.modelo.StockMedicamento;
import gestaoclinica.app.InterfaceGLM;
import gestaoclinica.app.InterfaceGLMAcess;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class GestorGLM extends UnicastRemoteObject implements InterfaceGLMAcess, InterfaceGLM {
    
    // hashmap com todos os medicamentos disponíveis   
    public Map<String, Medicamento> medicamentos;
    private Map<String, Fornecedor> mapaFornecedores;
    private List <StockMedicamento> stockMedicamentos;


    public GestorGLM() throws RemoteException {
        super();
        this.medicamentos = new HashMap<>();
        this.stockMedicamentos = new ArrayList<>();
        this.mapaFornecedores = new HashMap<>();
    }

// Adicionar um novo medicamento a ambos os mapas
    public synchronized Medicamento adicionaMedicamento(String codigo, String descricao, String idFornecedor, int stockInicial, int stockMin) throws RemoteException {
        if (medicamentos.containsKey(codigo)) {
            throw new IllegalArgumentException("Medicamento já se encontra registado.");
        }

        // Verifica se o fornecedor existe
        if (!mapaFornecedores.containsKey(idFornecedor)) {
            throw new IllegalArgumentException("Fornecedor com ID " + idFornecedor + " não encontrado.");
        }

        // Verifica se já existe um StockMedicamento para o mesmo código
        for (StockMedicamento stock : stockMedicamentos) {
            if (stock.getCodMedicamento().equals(codigo)) {
                throw new IllegalArgumentException("Stock já registado para o medicamento com código: " + codigo);
            }
        }

        Medicamento novoMedicamento = new Medicamento(codigo, descricao, idFornecedor);
        StockMedicamento novoStock = new StockMedicamento(codigo, stockInicial, stockMin);

        System.out.println("Adicionando medicamento: " + codigo + " | Descrição: " + descricao + " | Fornecedor: " + idFornecedor);

        medicamentos.put(codigo, novoMedicamento);
        stockMedicamentos.add(novoStock);

        System.out.println(medicamentos.keySet());

        return novoMedicamento;
    }


// Registar novas aquisições de um medicamento já existente no inventário/mapa
    public synchronized void registaAquisicao(String codigo, int quantidade, String idFornecedor) throws RemoteException {
        Fornecedor fornecedor = mapaFornecedores.get(idFornecedor);
        if (fornecedor == null) {
            throw new IllegalArgumentException("Fornecedor com ID " + idFornecedor + " não encontrado.");
        }

        Medicamento medicamento = medicamentos.get(codigo);
        if (medicamento == null) {
            throw new IllegalArgumentException("Medicamento com código " + codigo + " não encontrado.");
        }

        // Verifica se o medicamento é fornecido pelo fornecedor
        Double precoUnitario = fornecedor.getMedFornecidos().get(codigo);
        if (precoUnitario == null) {
            throw new IllegalArgumentException("O fornecedor com ID " + idFornecedor + " não fornece o medicamento com código " + codigo + ".");
        }

        for (StockMedicamento stock : stockMedicamentos) {
            if (stock.getCodMedicamento().equals(codigo)) {
                stock.setStock(stock.getStock() + quantidade);

                // Calcula o preço total da aquisição
                double precoTotal = precoUnitario * quantidade;
                System.out.println("Aquisição registada: " + quantidade + " unidades de " + codigo +
                        " do fornecedor " + idFornecedor + " pelo preço total de " + String.format("%.2f", precoTotal));
            }
        }
    }


// Verificar se o medicamento existe no inventário

    public Medicamento verificarMedicamento(String codMedicamento) throws RemoteException {
        System.out.println("A verificar o medicamento: " + codMedicamento);
        System.out.println(medicamentos.keySet());

        if (!medicamentos.containsKey(codMedicamento)) {
            throw new RemoteException("Medicamento com código " + codMedicamento + " não encontrado.");
        }
        System.out.println(medicamentos.get(codMedicamento)); // retorna o value que é o medicamento
        return medicamentos.get(codMedicamento); // retorna o value que é o medicamento

    }


    // Metodo para obter o stock de um medicamento pelo código
    public synchronized int obterStockMedicamento(String codigo) throws RemoteException {
        // Itera sobre a lista de stocks para encontrar o medicamento
        for (StockMedicamento stock : stockMedicamentos) {
            if (stock.getCodMedicamento().equals(codigo)) {
                return stock.getStock(); // Retorna a quantidade de stock disponível
            }
        }
        throw new RemoteException("Medicamento não encontrado: " + codigo);
    }


    //alertar stock baixo
    public synchronized List<String> alertarStockBaixo() {

        List<String> medicamentosComStockBaixo = new ArrayList<>();

        for (StockMedicamento stock : stockMedicamentos) {
            // Verifica se o Stock está abaixo do mínimo
            if (stock.getStock() < stock.getStockMin()) {
                medicamentosComStockBaixo.add("Medicamento: " + stock.getCodMedicamento() +
                        " | Stock Atual: " + stock.getStock() +
                        " | Stock Mínimo: " + stock.getStockMin());
            }
        }
        return medicamentosComStockBaixo;
    }

//consumo do medicamento e se o stock ficar abaixo do mínimo lança um alerta
    public synchronized void registarConsumoMedicamento(String codigoMedicamento, int quantidade) throws RemoteException {
        // Realiza o consumo
        for (StockMedicamento stock : stockMedicamentos) {
            if (stock.getCodMedicamento().equals(codigoMedicamento)) {
                if (stock.getStock() >= quantidade) {
                    stock.setStock(stock.getStock() - quantidade);

                    // Verificar se o stock ficou abaixo do mínimo e gerar alerta
                    List<String> alertas = alertarStockBaixo();
                    if (!alertas.isEmpty()) {
                        System.out.println("Alertas de Stock Baixo:");
                        for (String alerta : alertas) {
                            System.out.println(alerta);
                        }
                    }
                    return;
                } else {
                    throw new RemoteException("Stock insuficiente para o medicamento: " + codigoMedicamento);
                }
            }
        }
        throw new RemoteException("Medicamento não encontrado: " + codigoMedicamento);
    }



// MÉTODOS DO FORNECEDOR + GESTÃO INFORMAÇÃO -------------------------------------------------------------------------------------------------------


    public Fornecedor registarFornecedor(String idFornecedor, String contacto, String tipo, String localidade, Object... produtosEPecos) {
        // Valida se já existe um fornecedor com o mesmo id
        for (Fornecedor fornecedor : mapaFornecedores.values()) {
            if (fornecedor.getIdFornecedor().equals(idFornecedor)) {
                throw new IllegalArgumentException("Já existe um fornecedor com este ID: " + idFornecedor);
            }
        }

        Fornecedor novoForn = new Fornecedor(idFornecedor, contacto, tipo, localidade);

        // para criar o mapa de produtos:precos
        // Verifica se a quantidade de parâmetros fornecida é par (código+ preço)
        if (produtosEPecos.length % 2 != 0) {
            throw new IllegalArgumentException("Os parâmetros devem ser fornecidos em pares (código, preço).");
        }

        // Adiciona os produtos e preços ao HashMap
        for (int i = 0; i < produtosEPecos.length; i += 2) {
            String codigoProduto = (String) produtosEPecos[i];  // Código do medicamento/artigo
            Double precoProduto = (Double) produtosEPecos[i + 1];  // Preço do medicamento/artigo
            novoForn.getMedFornecidos().put(codigoProduto, precoProduto);
        }

        mapaFornecedores.put(novoForn.getIdFornecedor(), novoForn);
        return novoForn;
    }


    public Fornecedor consultarFornecedor(String id) {
        Fornecedor fornecedor = mapaFornecedores.get(id);
        if (fornecedor == null) {
            throw new IllegalArgumentException("Fornecedor com ID " + id + " não encontrado.");
        }
        return fornecedor;
    }


    public void alteraContacto(String id, String novoContacto) {
        Fornecedor fornecedor = mapaFornecedores.get(id);
        if (fornecedor == null) {
            throw new IllegalArgumentException("Fornecedor com ID " + id + " não encontrado.");
        }

        // Verifica se o contacto já pertence a outro fornecedor
        for (Fornecedor f : mapaFornecedores.values()) {
            if (f.getContacto().equals(novoContacto) && !f.getIdFornecedor().equals(id)) {
                throw new IllegalArgumentException("O contacto já está associado a outro fornecedor.");
            }
        }

        fornecedor.setContacto(novoContacto);
    }


    // consultar lista fornecedores por tipo
    public List<String> fornecedoresPorTipo(String tipo) {
        List<String> res = new ArrayList<>();
        for(Fornecedor f : mapaFornecedores.values()) {
            if (f.getTipo().equals(tipo)) {
                res.add(f.getIdFornecedor());
            }
        }
        return res;
    }


    // consultar fornecedores por localidade
    public List<String> fornecedoresPorLocalidade(String localidade) {
        List<String> res = new ArrayList<>();
        for(Fornecedor f : mapaFornecedores.values()) {
            if (f.getLocalidade().equals(localidade)) {
                res.add(f.getIdFornecedor());
            }
        }
        return res;
    }


    // listar todos os artigos que um fornecedor vende
    public List<String> listarArtigos(String idFornecedor) {
        Fornecedor fornecedor = mapaFornecedores.get(idFornecedor);
        if (fornecedor == null) {
            throw new IllegalArgumentException("Fornecedor com ID " + idFornecedor + " não encontrado.");
        }

        // Retorna a lista de códigos de medicamentos fornecidos
        return new ArrayList<>(fornecedor.getMedFornecidos().keySet());
    }



    public List<Fornecedor> listarFornecedores() {
        return new ArrayList<>(mapaFornecedores.values());
    }
}
