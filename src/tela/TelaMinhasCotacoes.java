/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package tela;

import java.awt.Color;
import java.awt.Component;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.Fornecedor;
import modelo.Produto;
import modelo.SolicitacaoCompra;
import repositorio.FornecedorRepositorio;
import repositorio.ProdutoRepositorio;
import repositorio.SolicitacaoCompraRepositorio;
import servico.ComparadorCotacoes;

/**
 *
 * @author Nathan
 */
public class TelaMinhasCotacoes extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaMinhasCotacoes.class.getName());

    private final SolicitacaoCompraRepositorio solicitacaoRepo = new SolicitacaoCompraRepositorio();
    private final ProdutoRepositorio produtoRepo = new ProdutoRepositorio();
    private final FornecedorRepositorio fornecedorRepo = new FornecedorRepositorio();
    private final ComparadorCotacoes comparador = new ComparadorCotacoes();
    private List<SolicitacaoCompra> todasSolicitacoes = new ArrayList<>();
    private List<Produto> todosProdutos = new ArrayList<>();
    private List<Fornecedor> todosFornecedores = new ArrayList<>();

    private int linhaMelhorPreco = -1;
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    /**
     * Creates new form TelaMinhasCotacoes
     */
    public TelaMinhasCotacoes() {
        getContentPane().setBackground(new java.awt.Color(248, 248, 245));
        initComponents();
        setLocationRelativeTo(null);

        carregarDados();
        carregarComboSolicitacoes();
        configurarEstiloTabela();
    }

    private void carregarDados() {
        todasSolicitacoes = solicitacaoRepo.carregarTodas();
        todosProdutos = produtoRepo.carregarTodos();
        todosFornecedores = fornecedorRepo.carregarTodos();
    }

    private void carregarComboSolicitacoes() {
        cmbSolicitacoes.removeAllItems();
        if (todasSolicitacoes.isEmpty()) {
            cmbSolicitacoes.addItem("Nenhuma solicitação encontrada");
            return;
        }

        List<Produto> produtos = produtoRepo.carregarTodos();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (SolicitacaoCompra s : todasSolicitacoes) {
            String nomeProduto = produtos.stream()
                    .filter(p -> p.getId() == s.getProdutoId())
                    .map(Produto::getNome)
                    .findFirst()
                    .orElse("Produto ID: " + s.getProdutoId());

            String dataStr = (s.getDataCriacao() != null) ? s.getDataCriacao().format(fmt) : "--/--/----";

            cmbSolicitacoes.addItem("#" + s.getId() + " - " + nomeProduto + " (Qtd: " + s.getQuantidade() + ") - Data: " + dataStr);
        }
    }

    private void carregarTabelaCotacoes() {
        DefaultTableModel model = (DefaultTableModel) tblCotacoes.getModel();
        model.setRowCount(0);
        linhaMelhorPreco = -1;

        if (cmbSolicitacoes.getSelectedIndex() < 0 || todasSolicitacoes.isEmpty()) {
            return;
        }

        SolicitacaoCompra solicitacaoSelecionada = todasSolicitacoes.get(cmbSolicitacoes.getSelectedIndex());

        List<ComparadorCotacoes.LinhaCotacao> cotacoes = comparador.gerarCotacoesParaSolicitacao(solicitacaoSelecionada);
        List<Double> totais = new ArrayList<>();

        for (ComparadorCotacoes.LinhaCotacao c : cotacoes) {
            totais.add(c.total);
            model.addRow(new Object[]{
                c.fornecedorNome,
                c.telefone,
                c.email,
                c.endereco,
                MOEDA.format(c.precoUnitario),
                c.quantidade,
                MOEDA.format(c.subtotal),
                MOEDA.format(c.frete),
                MOEDA.format(c.total),
                "-"
            });
        }

        if (!totais.isEmpty()) {
            linhaMelhorPreco = comparador.identificarMenorPreco(totais);
            for (int i = 0; i < model.getRowCount(); i++) {
                model.setValueAt(i == linhaMelhorPreco ? "★ MELHOR OPÇÃO" : "-", i, 9);
            }
        }
    }

    private void configurarEstiloTabela() {
        tblCotacoes.getTableHeader().setResizingAllowed(false);
        tblCotacoes.getTableHeader().setReorderingAllowed(false);

        tblCotacoes.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (row == linhaMelhorPreco) {
                    c.setBackground(new Color(220, 245, 230)); // destaque verde para a oferta com menor valor total
                    c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                } else {
                    c.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                    c.setFont(c.getFont().deriveFont(java.awt.Font.PLAIN));
                }
                return c;
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cmbSolicitacoes = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCotacoes = new javax.swing.JTable();
        btnVoltar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(11, 46, 37));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(248, 248, 245));
        jLabel1.setText("MINHAS COTAÇÕES");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(463, 463, 463)
                .addComponent(jLabel1)
                .addContainerGap(498, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(jLabel1)
                .addContainerGap(55, Short.MAX_VALUE))
        );

        cmbSolicitacoes.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbSolicitacoes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbSolicitacoes.addActionListener(this::cmbSolicitacoesActionPerformed);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Selecionar Solicitação:");

        tblCotacoes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Fornecedor", "Telefone", "Email", "Endereço", "Preço Unitário", "Quantidade", "Subtotal", "Frete", "Valor Total", "Destaque"
            }
        ));
        tblCotacoes.setEnabled(false);
        jScrollPane1.setViewportView(tblCotacoes);
        if (tblCotacoes.getColumnModel().getColumnCount() > 0) {
            tblCotacoes.getColumnModel().getColumn(0).setPreferredWidth(180);
            tblCotacoes.getColumnModel().getColumn(1).setPreferredWidth(100);
            tblCotacoes.getColumnModel().getColumn(2).setPreferredWidth(160);
            tblCotacoes.getColumnModel().getColumn(3).setPreferredWidth(220);
            tblCotacoes.getColumnModel().getColumn(4).setPreferredWidth(90);
            tblCotacoes.getColumnModel().getColumn(5).setPreferredWidth(70);
            tblCotacoes.getColumnModel().getColumn(6).setPreferredWidth(100);
            tblCotacoes.getColumnModel().getColumn(7).setPreferredWidth(50);
            tblCotacoes.getColumnModel().getColumn(8).setPreferredWidth(100);
            tblCotacoes.getColumnModel().getColumn(9).setPreferredWidth(110);
        }

        btnVoltar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnVoltar.setText("<--- Voltar ao Menu");
        btnVoltar.addActionListener(this::btnVoltarActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(15, 15, 15)
                                .addComponent(btnVoltar))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbSolicitacoes, javax.swing.GroupLayout.PREFERRED_SIZE, 525, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbSolicitacoes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 442, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnVoltar)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbSolicitacoesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSolicitacoesActionPerformed
        carregarTabelaCotacoes();
    }//GEN-LAST:event_cmbSolicitacoesActionPerformed

    private void btnVoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVoltarActionPerformed
        new TelaMenuCliente().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnVoltarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TelaMinhasCotacoes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnVoltar;
    private javax.swing.JComboBox<String> cmbSolicitacoes;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblCotacoes;
    // End of variables declaration//GEN-END:variables
}
