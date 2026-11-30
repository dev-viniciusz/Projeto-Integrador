package servico;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import modelo.Cotacao;
import modelo.Disponibilidade;
import modelo.ItemSolicitacao;
import modelo.SolicitacaoCompra;

public final class ComparadorCotacoes {

    public List<Cotacao> compararCotacoes(SolicitacaoCompra solicitacao,
                                          List<Cotacao> cotacoes) {
        return cotacoesDaSolicitacao(solicitacao, cotacoes)
                .sorted(Comparator
                        .comparing((Cotacao cotacao) -> !atendeSolicitacao(solicitacao, cotacao))
                        .thenComparing(Cotacao::calcularTotal))
                .toList();
    }

    public Optional<Cotacao> identificarMenorPreco(SolicitacaoCompra solicitacao,
                                                   List<Cotacao> cotacoes) {
        return cotacoesCompletas(solicitacao, cotacoes)
                .min(Comparator.comparing(Cotacao::calcularTotal));
    }

    public Optional<Cotacao> identificarMenorFrete(SolicitacaoCompra solicitacao,
                                                   List<Cotacao> cotacoes) {
        return cotacoesCompletas(solicitacao, cotacoes)
                .min(Comparator.comparing(Cotacao::getValorFrete));
    }

    public Optional<Cotacao> identificarMenorPrazo(SolicitacaoCompra solicitacao,
                                                   List<Cotacao> cotacoes) {
        return cotacoesCompletas(solicitacao, cotacoes)
                .min(Comparator.comparingInt(Cotacao::getPrazoEntregaDias));
    }

    public Optional<Cotacao> identificarMelhorProposta(SolicitacaoCompra solicitacao,
                                                       List<Cotacao> cotacoes) {
        return identificarMenorPreco(solicitacao, cotacoes);
    }

    private Stream<Cotacao> cotacoesDaSolicitacao(SolicitacaoCompra solicitacao,
                                                 List<Cotacao> cotacoes) {
        return cotacoes.stream()
                .filter(cotacao -> cotacao.getSolicitacaoCompra().getId() == solicitacao.getId());
    }

    private Stream<Cotacao> cotacoesCompletas(SolicitacaoCompra solicitacao,
                                              List<Cotacao> cotacoes) {
        return cotacoesDaSolicitacao(solicitacao, cotacoes)
                .filter(cotacao -> atendeSolicitacao(solicitacao, cotacao));
    }

    private boolean atendeSolicitacao(SolicitacaoCompra solicitacao, Cotacao cotacao) {
        List<ItemSolicitacao> itensSolicitados = solicitacao.getItens();

        if (itensSolicitados.isEmpty()) {
            return false;
        }

        for (ItemSolicitacao solicitado : itensSolicitados) {
            boolean itemAtendido = cotacao.getItens().stream()
                    .anyMatch(ofertado ->
                            ofertado.getProduto().getId() == solicitado.getProduto().getId()
                            && ofertado.getDisponibilidade() == Disponibilidade.DISPONIVEL
                            && ofertado.getQuantidade() >= solicitado.calcularQuantidade());

            if (!itemAtendido) {
                return false;
            }
        }

        return true;
    }
}