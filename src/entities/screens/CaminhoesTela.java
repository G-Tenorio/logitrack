package entities.screens;

import persistencia.HibernateUtil;
import entities.Caminhoes;
import entities.LeitorTabelas;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class CaminhoesTela extends javax.swing.JFrame {

    List<Caminhoes> listaCaminhoes;
    Caminhoes cam;

    public void validaTela(String operacao) {
        if (operacao.equals("inicio")) {
            cPlaca.setEnabled(false);
            cModelo.setEnabled(false);
            cCapacidadeCarga.setEnabled(false);
            btNovo.setEnabled(true);
            btEditar.setEnabled(false);
            btExcluir.setEnabled(false);
            btSalvar.setEnabled(false);
            btCancelar.setEnabled(false);
            btSair.setEnabled(true);
            btnAtivar.setEnabled(false);
            atualizarEstadoBotoesAcao();

        } else if (operacao.equals("novo")) {
            cPlaca.setEnabled(true);
            cModelo.setEnabled(true);
            cCapacidadeCarga.setEnabled(true);
            btNovo.setEnabled(false);
            btEditar.setEnabled(false);
            btExcluir.setEnabled(false);
            btSalvar.setEnabled(true);
            btCancelar.setEnabled(true);
            btSair.setEnabled(false);
            atualizarEstadoBotoesAcao();

        } else if (operacao.equals("selecionado")) {
            cPlaca.setEnabled(false);
            cModelo.setEnabled(false);
            cCapacidadeCarga.setEnabled(false);
            btNovo.setEnabled(true);
            btEditar.setEnabled(true);
            btExcluir.setEnabled(true);
            btSalvar.setEnabled(false);
            btCancelar.setEnabled(false);
            btSair.setEnabled(true);
            btnAtivar.setEnabled(true);
            atualizarEstadoBotoesAcao();
        }
    }

    public Boolean validaCampos() {
        StringBuilder mensagemErro = new StringBuilder();

        if (cPlaca.getText().trim().isEmpty()) {
            mensagemErro.append("O campo 'Placa' é obrigatório.\n");
        }
        if (cModelo.getText().trim().isEmpty()) {
            mensagemErro.append("O campo 'Modelo' é obrigatório.\n");
        }
        if (cCapacidadeCarga.getText().trim().isEmpty()) {
            mensagemErro.append("O campo 'Capacidade de Carga' é obrigatório.\n");
        }

        if (mensagemErro.length() > 0) {
            JOptionPane.showMessageDialog(this, mensagemErro.toString(),
                    "Campos Obrigatórios", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    public void montaTabela() {
        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        modelo.addColumn("Código");
        modelo.addColumn("Placa");
        modelo.addColumn("Modelo");
        modelo.addColumn("Status");

        if (listaCaminhoes != null) {
            listaCaminhoes.clear();
        } else {
            listaCaminhoes = new java.util.ArrayList<>();
        }

        List<Caminhoes> dadosDoBanco = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            dadosDoBanco = (List<Caminhoes>) session.createQuery("FROM Caminhoes ORDER BY caminhaoId ASC").list();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar caminhões: " + e.getMessage());
        } finally {
            if (session != null) {
                session.close();
            }
        }

        if (dadosDoBanco != null) {
            listaCaminhoes.addAll(dadosDoBanco);
        }

        for (Caminhoes c : listaCaminhoes) {
            modelo.addRow(new Object[]{
                c.getCaminhaoId(),
                c.getPlaca(),
                c.getModelo(),
                c.isAtivo() ? "Ativo" : "Inativo"
            });
        }
        tabela.setModel(modelo);
    }

    private void atualizarEstadoBotoesAcao() {
        int linhaSelecionada = tabela.getSelectedRow();

        if (linhaSelecionada == -1) {
            btEditar.setEnabled(false);
            btExcluir.setEnabled(false);
            btnAtivar.setEnabled(false);
            return;
        }

        btEditar.setEnabled(true);

        Caminhoes caminhaoSelecionado = listaCaminhoes.get(linhaSelecionada);

        if (caminhaoSelecionado.isAtivo()) {
            btExcluir.setEnabled(true);
            btnAtivar.setEnabled(false);
        } else {
            btExcluir.setEnabled(false);
            btnAtivar.setEnabled(true);
        }
    }

    private void salvarAlteracaoStatus(Caminhoes caminhao, String acao) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.update(caminhao);
            transaction.commit();
            JOptionPane.showMessageDialog(this, "Caminhão " + acao + " com sucesso!");

            montaTabela();
            limparCampos();
            validaTela("inicio");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            JOptionPane.showMessageDialog(this, "Erro ao alterar status do caminhão: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btExcluir = new javax.swing.JButton();
        cPlaca = new javax.swing.JTextField();
        cModelo = new javax.swing.JTextField();
        btNovo = new javax.swing.JButton();
        btEditar = new javax.swing.JButton();
        btSair = new javax.swing.JButton();
        btSalvar = new javax.swing.JButton();
        btCancelar = new javax.swing.JButton();
        cCapacidadeCarga = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabela = new javax.swing.JTable();
        cId = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        btnAtivar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        btExcluir.setText("Excluir");
        btExcluir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btExcluirActionPerformed(evt);
            }
        });

        cPlaca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cPlacaActionPerformed(evt);
            }
        });

        btNovo.setText("Novo");
        btNovo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btNovoActionPerformed(evt);
            }
        });

        btEditar.setText("Editar");
        btEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btEditarActionPerformed(evt);
            }
        });

        btSair.setText("Sair");
        btSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btSairActionPerformed(evt);
            }
        });

        btSalvar.setText("Salvar");
        btSalvar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btSalvarActionPerformed(evt);
            }
        });

        btCancelar.setText("Cancelar");
        btCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btCancelarActionPerformed(evt);
            }
        });

        jLabel1.setText("Capacidade Carga");

        jLabel2.setText("Modelo do Caminhão");

        jLabel3.setText("Placa do Caminhão");

        tabela.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelaMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabela);

        cId.setEditable(false);

        jLabel4.setText("Código");

        btnAtivar.setText("Ativar");
        btnAtivar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAtivarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(cId, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(51, 51, 51)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(cPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cModelo))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(cCapacidadeCarga, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btNovo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btEditar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btExcluir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 359, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btSalvar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btSair, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnAtivar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btCancelar))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel3)
                                .addComponent(jLabel2)
                                .addComponent(jLabel1))
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cModelo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cCapacidadeCarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addComponent(btNovo)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btEditar)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btExcluir)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnAtivar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btSalvar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btCancelar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btSair)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btExcluirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btExcluirActionPerformed
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada == -1) {
            return;
        }

        Caminhoes caminhaoParaInativar = listaCaminhoes.get(linhaSelecionada);

        int confirma = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja INATIVAR o caminhão de placa '" + caminhaoParaInativar.getPlaca() + "'?",
                "Confirmar Inativação", JOptionPane.YES_NO_OPTION);

        if (confirma == JOptionPane.YES_OPTION) {
            caminhaoParaInativar.setAtivo(false);

            salvarAlteracaoStatus(caminhaoParaInativar, "inativado");
        }
    }//GEN-LAST:event_btExcluirActionPerformed

    private void btNovoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btNovoActionPerformed
        cam = new Caminhoes();
        limparCampos();
        validaTela("novo");
        cPlaca.requestFocus();
    }//GEN-LAST:event_btNovoActionPerformed

    private void btEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btEditarActionPerformed
        validaTela("novo");
        cPlaca.requestFocus();
    }//GEN-LAST:event_btEditarActionPerformed

    private void btSalvarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btSalvarActionPerformed
        if (validaCampos()) {
            cam.setPlaca(cPlaca.getText());
            cam.setModelo(cModelo.getText());
            cam.setCapacidadeCargaKg(Integer.parseInt(cCapacidadeCarga.getText()));

            if (cam.getCaminhaoId() == null) {
                cam.setAtivo(true);
            }

            Session session = null;
            Transaction transaction = null;
            try {
                session = HibernateUtil.getSessionFactory().openSession();
                transaction = session.beginTransaction();
                session.saveOrUpdate(cam);
                transaction.commit();
                JOptionPane.showMessageDialog(this, "Caminhão salvo com sucesso!");

                montaTabela();
                limparCampos();
                validaTela("inicio");

            } catch (Exception e) {
                if (transaction != null) {
                    transaction.rollback();
                }
                JOptionPane.showMessageDialog(this, "Erro ao salvar caminhão: " + e.getMessage());
                e.printStackTrace();
            } finally {
                if (session != null) {
                    session.close();
                }
            }
        }
    }//GEN-LAST:event_btSalvarActionPerformed

    private void btCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btCancelarActionPerformed
        limparCampos();
        validaTela("inicio");
    }//GEN-LAST:event_btCancelarActionPerformed

    private void tabelaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelaMouseClicked
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            cam = listaCaminhoes.get(linha);
            cId.setText(String.valueOf(cam.getCaminhaoId()));
            cPlaca.setText(cam.getPlaca());
            cModelo.setText(cam.getModelo());
            cCapacidadeCarga.setText(String.valueOf(cam.getCapacidadeCargaKg()));
            validaTela("selecionado");
        }
    }//GEN-LAST:event_tabelaMouseClicked

    private void btSairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btSairActionPerformed
        dispose();
    }//GEN-LAST:event_btSairActionPerformed

    private void cPlacaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cPlacaActionPerformed

    }//GEN-LAST:event_cPlacaActionPerformed

    private void btnAtivarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtivarActionPerformed
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada == -1) {
            return;
        }
        Caminhoes caminhaoParaAtivar = listaCaminhoes.get(linhaSelecionada);

        int confirma = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja ATIVAR o caminhão de placa '" + caminhaoParaAtivar.getPlaca() + "'?",
                "Confirmar Ativação", JOptionPane.YES_NO_OPTION);

        if (confirma == JOptionPane.YES_OPTION) {
            caminhaoParaAtivar.setAtivo(true);
            salvarAlteracaoStatus(caminhaoParaAtivar, "ativado");
        }
    }//GEN-LAST:event_btnAtivarActionPerformed
    public void limparCampos() {
        cPlaca.setText("");
        cModelo.setText("");
        cCapacidadeCarga.setText("");
    }

    public CaminhoesTela() {
        initComponents();
        listaCaminhoes = new java.util.ArrayList<>();
        tabela.setDefaultRenderer(Object.class, new LeitorTabelas(listaCaminhoes));
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarEstadoBotoesAcao();
            }
        });
        montaTabela();
        validaTela("inicio");
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btCancelar;
    private javax.swing.JButton btEditar;
    private javax.swing.JButton btExcluir;
    private javax.swing.JButton btNovo;
    private javax.swing.JButton btSair;
    private javax.swing.JButton btSalvar;
    private javax.swing.JButton btnAtivar;
    private javax.swing.JTextField cCapacidadeCarga;
    private javax.swing.JTextField cId;
    private javax.swing.JTextField cModelo;
    private javax.swing.JTextField cPlaca;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabela;
    // End of variables declaration//GEN-END:variables
}
