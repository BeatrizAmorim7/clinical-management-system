package gestaoclinica.app;

import gestaoclinica.modelo.Fornecedor;
import gestaoclinica.modelo.Medicamento;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface InterfaceGLM extends Remote {


    public Medicamento adicionaMedicamento(String codigo, String descricao, String idFornecedor, int stockInicial, int stockMin) throws RemoteException;
    public void registaAquisicao(String codigo, int quantidade, String idFornecedor) throws RemoteException;
    public Medicamento verificarMedicamento(String codMedicamento) throws RemoteException;
    public int obterStockMedicamento(String codigo) throws RemoteException;


    // métodos do fornecedor
    public Fornecedor registarFornecedor(String id, String contacto, String tipo, String localidade, Object... produtosEPecos) throws RemoteException;
    public Fornecedor consultarFornecedor(String id) throws RemoteException;
    public void alteraContacto(String id, String novoContacto) throws RemoteException;
    public List<String> fornecedoresPorTipo(String tipo) throws RemoteException;
    public List<String> fornecedoresPorLocalidade(String localidade) throws RemoteException;
    public List<String> listarArtigos(String idFornecedor) throws RemoteException;
    public List<Fornecedor> listarFornecedores() throws RemoteException;
    public List<String> alertarStockBaixo() throws RemoteException;
}
