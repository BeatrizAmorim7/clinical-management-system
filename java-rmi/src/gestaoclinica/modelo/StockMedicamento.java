package gestaoclinica.modelo;

import java.io.Serializable;

public class StockMedicamento implements Serializable {
    private String codMedicamento;
    private int stock;
    private int stockMin;

    public StockMedicamento(String codMedicamento, int stock, int stockMin) {
        this.codMedicamento = codMedicamento;
        this.stock = stock;
        this.stockMin = stockMin;
    }

    public String getCodMedicamento() {
        return codMedicamento;
    }

    public void setCodMedicamento(String codMedicamento) {
        this.codMedicamento = codMedicamento;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMin() {
        return stockMin;
    }

    public void setStockMin(int stockMin) {
        this.stockMin = stockMin;
    }

    @Override
    public String toString() {
        return "StockMedicamento{" +
                "codMedicamento='" + codMedicamento + '\'' +
                ", stock=" + stock +
                ", stockMin=" + stockMin +
                '}';
    }
}
