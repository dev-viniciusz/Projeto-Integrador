package servico;

import java.util.List;
import modelo.Cotacao;

public class ComparadorCotacoes {

    // Identifica a cotação com o menor valor total (produtos + frete - descontos)
    public Cotacao identificarMenorPreco(List<Cotacao> cotacoes) {
        if (cotacoes == null || cotacoes.isEmpty()) {
            return null;
        }

        Cotacao menor = cotacoes.get(0);
        for (Cotacao c : cotacoes) {
            if (c.calcularTotal() < menor.calcularTotal()) {
                menor = c;
            }
        }
        return menor;
    }

    // Identifica a cotação com o menor valor de frete
    public Cotacao identificarMenorFrete(List<Cotacao> cotacoes) {
        if (cotacoes == null || cotacoes.isEmpty()) {
            return null;
        }

        Cotacao menorFrete = cotacoes.get(0);
        for (Cotacao c : cotacoes) {
            if (c.getValorFrete() < menorFrete.getValorFrete()) {
                menorFrete = c;
            }
        }
        return menorFrete;
    }

    // Identifica a cotação com o menor prazo de entrega em dias
    public Cotacao identificarMenorPrazo(List<Cotacao> cotacoes) {
        if (cotacoes == null || cotacoes.isEmpty()) {
            return null;
        }

        Cotacao menorPrazo = cotacoes.get(0);
        for (Cotacao c : cotacoes) {
            if (c.getPrazoEntregaDias() < menorPrazo.getPrazoEntregaDias()) {
                menorPrazo = c;
            }
        }
        return menorPrazo;
    }

    // Identifica a proposta recomendada (menor custo total)
    public Cotacao identificarMelhorProposta(List<Cotacao> cotacoes) {
        return identificarMenorPreco(cotacoes);
    }
}