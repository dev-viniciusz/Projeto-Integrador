package servico;

import java.util.List;
import modelo.ItemCotacao;

public class ComparadorCotacoes {

    public double calcularTotalCotacao(List<ItemCotacao> itens) {
        double total = 0;
        for (ItemCotacao item : itens) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int identificarMenorPreco(List<Double> totais) {
        if (totais == null || totais.isEmpty()) return -1;
        int indiceMenor = 0;
        for (int i = 1; i < totais.size(); i++) {
            if (totais.get(i) < totais.get(indiceMenor)) {
                indiceMenor = i;
            }
        }
        return indiceMenor;
    }
}