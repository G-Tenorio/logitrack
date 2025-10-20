package entities.screens;

import entities.Docas;
import entities.Motoristas;
import entities.Caminhoes;
import entities.Movimentacoes;
import entities.StatusMovimentacao;
import entities.Usuarios;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.hibernate.Session;
import org.hibernate.Transaction;
import persistencia.HibernateUtil;
import java.io.File;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

public class Principal extends javax.swing.JFrame {

    private Usuarios usuarioLogado;
    private List<Movimentacoes> filaDeEspera;
    private List<Movimentacoes> listaMovimentacoesDocas;
    private Movimentacoes movimentacaoDocaSelecionada;
    private Map<Long, Movimentacoes> movimentacoesNasDocas;

    public Principal() {
        initComponents();
    }

    public Principal(Usuarios usuario) {
        initComponents();
        this.usuarioLogado = usuario;
        this.setTitle("Painel de Controle Logístico - Bem-vindo(a), " + this.usuarioLogado.getNome());
        this.setLocationRelativeTo(null);

        tabelaFila.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                if (tabelaFila.getSelectedRow() != -1) {
                    tabelaDoca.clearSelection();
                }
                atualizarBotoes();
            }
        });

        tabelaDoca.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int linha = tabelaDoca.getSelectedRow();
                if (linha != -1) {
                    tabelaFila.clearSelection();
                    movimentacaoDocaSelecionada = listaMovimentacoesDocas.get(linha);
                } else {
                    movimentacaoDocaSelecionada = null;
                }
                atualizarBotoes();
            }
        });
        inicializarPainel();
    }

    private void inicializarPainel() {
        movimentacoesNasDocas = new HashMap<>();
        filaDeEspera = new ArrayList<>();
        listaMovimentacoesDocas = new ArrayList<>();
        atualizarTela();
    }

    private void atualizarTela() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();

            filaDeEspera = (List<Movimentacoes>) session.createQuery("FROM Movimentacoes WHERE status = :status ORDER BY dataHoraEntrada ASC")
                    .setParameter("status", StatusMovimentacao.AGUARDANDO_NA_FILA).list();

            listaMovimentacoesDocas = (List<Movimentacoes>) session.createQuery("FROM Movimentacoes WHERE status IN (:statuses) ORDER BY dataHoraChamadaDoca ASC")
                    .setParameterList("statuses", new StatusMovimentacao[]{
                StatusMovimentacao.CHAMADO_PARA_DOCA,
                StatusMovimentacao.EM_OPERACAO,
                StatusMovimentacao.OPERACAO_FINALIZADA
            }).list();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro fatal ao carregar dados do pátio: " + e.getMessage());
            return;
        } finally {
            if (session != null) {
                session.close();
            }
        }

        movimentacoesNasDocas.clear();
        for (Movimentacoes mov : listaMovimentacoesDocas) {
            if (mov.getDoca() != null) {
                movimentacoesNasDocas.put(mov.getDoca().getDocaId(), mov);
            }
        }

        montarTabelaFila();
        montarTabelaDocas();
        montarComboBoxDocas();
        atualizarBotoes();
    }

    private void montarTabelaFila() {
        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelo.addColumn("Placa");
        modelo.addColumn("Motorista");
        modelo.addColumn("Hora Chegada");

        if (filaDeEspera != null) {
            for (Movimentacoes mov : filaDeEspera) {
                modelo.addRow(new Object[]{
                    mov.getCaminhao().getPlaca(),
                    mov.getMotorista().getNome(),
                    mov.getDataHoraEntrada().format(DateTimeFormatter.ofPattern("dd/MM HH:mm:ss"))
                });
            }
        }
        tabelaFila.setModel(modelo);
    }

    private void montarTabelaDocas() {
        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modelo.addColumn("Doca");
        modelo.addColumn("Placa");
        modelo.addColumn("Status Atual");
        modelo.addColumn("Hora da Chamada");

        if (listaMovimentacoesDocas != null) {
            for (Movimentacoes mov : listaMovimentacoesDocas) {
                modelo.addRow(new Object[]{
                    mov.getDoca().getIdentificador(),
                    mov.getCaminhao().getPlaca(),
                    mov.getStatus(),
                    mov.getDataHoraChamadaDoca().format(DateTimeFormatter.ofPattern("dd/MM HH:mm:ss"))
                });
            }
        }
        tabelaDoca.setModel(modelo);
    }

    private void montarComboBoxDocas() {
        comboDocas.removeAllItems();
        List<Docas> docasLivres = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            docasLivres = (List<Docas>) session.createQuery("FROM Docas ORDER BY docaId ASC").list();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não foi possível carregar as docas disponíveis.", "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
        if (docasLivres != null) {
            for (Docas doca : docasLivres) {
                comboDocas.addItem(doca);
            }
        }
    }

    private void atualizarBotoes() {
        boolean caminhaoNaFilaSelecionado = tabelaFila.getSelectedRow() != -1;
        boolean docaLivreDisponivel = comboDocas.getItemCount() > 0;
        btnEntradaDocas.setEnabled(caminhaoNaFilaSelecionado && docaLivreDisponivel);

        if (movimentacaoDocaSelecionada != null) {
            btnIniciarOperacao.setEnabled(movimentacaoDocaSelecionada.getStatus() == StatusMovimentacao.CHAMADO_PARA_DOCA);
            btnFinalizarOperacao.setEnabled(movimentacaoDocaSelecionada.getStatus() == StatusMovimentacao.EM_OPERACAO);
            btnRegistrarSaida.setEnabled(movimentacaoDocaSelecionada.getStatus() == StatusMovimentacao.OPERACAO_FINALIZADA);
        } else {
            btnIniciarOperacao.setEnabled(false);
            btnFinalizarOperacao.setEnabled(false);
            btnRegistrarSaida.setEnabled(false);
        }
    }

    private void salvarMovimentacao(Movimentacoes mov) {
        Session session = null;
        Transaction transaction = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.update(mov);
            transaction.commit();
            atualizarTela();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            JOptionPane.showMessageDialog(this, "Erro ao atualizar a movimentação: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    private Movimentacoes selecionarMovimentacaoAtiva(String titulo, StatusMovimentacao statusEsperado) {
        List<Movimentacoes> movsFiltradas = movimentacoesNasDocas.values().stream()
                .filter(m -> m.getStatus() == statusEsperado)
                .collect(java.util.stream.Collectors.toList());

        if (movsFiltradas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhuma movimentação no status '" + statusEsperado + "' para esta ação.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return (Movimentacoes) JOptionPane.showInputDialog(this, "Selecione a movimentação:",
                titulo, JOptionPane.QUESTION_MESSAGE, null, movsFiltradas.toArray(), movsFiltradas.get(0));
    }

    private Caminhoes selecionarCaminhaoAtivo() {
        List<Caminhoes> todosCaminhoes = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            todosCaminhoes = (List<Caminhoes>) session.createQuery("FROM Caminhoes WHERE ativo = true ORDER BY placa ASC").list();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar caminhões cadastrados: " + e.getMessage());
        } finally {
            if (session != null) {
                session.close();
            }
        }

        if (todosCaminhoes == null || todosCaminhoes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Não há caminhões ativos cadastrados no sistema.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return (Caminhoes) JOptionPane.showInputDialog(this, "Selecione o Caminhão:",
                "Registrar Chegada", JOptionPane.PLAIN_MESSAGE, null, todosCaminhoes.toArray(), todosCaminhoes.get(0));
    }

    private Motoristas selecionarMotorista() {
        List<Motoristas> todosMotoristas = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            todosMotoristas = (List<Motoristas>) session.createQuery("FROM Motoristas ORDER BY nome ASC").list();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar motoristas cadastrados: " + e.getMessage());
        } finally {
            if (session != null) {
                session.close();
            }
        }

        if (todosMotoristas == null || todosMotoristas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Não há motoristas cadastrados no sistema.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return (Motoristas) JOptionPane.showInputDialog(this, "Selecione o Motorista:",
                "Registrar Chegada", JOptionPane.PLAIN_MESSAGE, null, todosMotoristas.toArray(), todosMotoristas.get(0));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelaFila = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tabelaDoca = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        btnEntradaDocas = new javax.swing.JButton();
        btnIniciarOperacao = new javax.swing.JButton();
        btnFinalizarOperacao = new javax.swing.JButton();
        btnRegistrarSaida = new javax.swing.JButton();
        btnRegistrarChegada = new javax.swing.JButton();
        comboDocas = new javax.swing.JComboBox();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        relatorioEntradaSaida = new javax.swing.JMenuItem();
        relatorioOperacoes = new javax.swing.JMenuItem();
        jMenu4 = new javax.swing.JMenu();
        jMenuItem10 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        tabelaFila.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tabelaFila);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 506, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 248, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Fila", jPanel1);

        tabelaDoca.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tabelaDoca);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 506, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 248, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Docas", jPanel3);

        btnEntradaDocas.setText("Entrar");
        btnEntradaDocas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEntradaDocasActionPerformed(evt);
            }
        });

        btnIniciarOperacao.setText("Iniciar");
        btnIniciarOperacao.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIniciarOperacaoActionPerformed(evt);
            }
        });

        btnFinalizarOperacao.setText("Finalizar");
        btnFinalizarOperacao.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFinalizarOperacaoActionPerformed(evt);
            }
        });

        btnRegistrarSaida.setText("Sair");
        btnRegistrarSaida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarSaidaActionPerformed(evt);
            }
        });

        btnRegistrarChegada.setText("Chegada");
        btnRegistrarChegada.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarChegadaActionPerformed(evt);
            }
        });

        comboDocas.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        comboDocas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboDocasActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnRegistrarChegada)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEntradaDocas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnIniciarOperacao)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnFinalizarOperacao)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRegistrarSaida))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(comboDocas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnEntradaDocas)
                        .addComponent(btnIniciarOperacao)
                        .addComponent(btnFinalizarOperacao)
                        .addComponent(btnRegistrarSaida))
                    .addComponent(btnRegistrarChegada))
                .addGap(7, 7, 7)
                .addComponent(comboDocas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        jMenu1.setText("Cadastros");

        jMenuItem1.setText("Caminhoes");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem1);

        jMenuItem4.setText("Docas");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem4);

        jMenuItem2.setText("Motoristas");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem2);

        jMenuItem3.setText("Usuarios");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem3);

        jMenuBar1.add(jMenu1);

        jMenu3.setText("Relatórios");

        relatorioEntradaSaida.setText("Relatorio de Movimentação");
        relatorioEntradaSaida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                relatorioEntradaSaidaActionPerformed(evt);
            }
        });
        jMenu3.add(relatorioEntradaSaida);

        relatorioOperacoes.setText("Relatorio Operações");
        relatorioOperacoes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                relatorioOperacoesActionPerformed(evt);
            }
        });
        jMenu3.add(relatorioOperacoes);

        jMenuBar1.add(jMenu3);

        jMenu4.setText("Ajuda");

        jMenuItem10.setText("Sair");
        jMenuItem10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem10ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem10);

        jMenuBar1.add(jMenu4);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane1)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenuItem10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem10ActionPerformed
        System.exit(1);
    }//GEN-LAST:event_jMenuItem10ActionPerformed

    private void relatorioEntradaSaidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_relatorioEntradaSaidaActionPerformed
        Session session = null;
        try {
            String caminhoRelatorio = "src/relatorios/RelatorioEntradaSaida.jasper";
            File relatorioFile = new File(caminhoRelatorio);
            if (!relatorioFile.exists()) {
                throw new Exception("Arquivo do relatório não foi encontrado no caminho:\n" + caminhoRelatorio);
            }

            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(relatorioFile);

            Map<String, Object> parametros = new HashMap<>();
            session = HibernateUtil.getSessionFactory().openSession();

            session.doWork(conexao -> {
                try {
                    JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, conexao);
                    if (jasperPrint.getPages().isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Nenhum dado encontrado para gerar o relatório.", "Relatório Vazio", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JasperViewer viewer = new JasperViewer(jasperPrint, false);
                        viewer.setTitle("Relatório de Entradas e Saídas");
                        viewer.setVisible(true);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Ocorreu um erro ao preencher o relatório.", e);
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Falha ao gerar o relatório:\n" + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }//GEN-LAST:event_relatorioEntradaSaidaActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        MotoristasTela tela = new MotoristasTela(this, false);
        tela.setLocationRelativeTo(null);
        tela.setVisible(true);
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        CaminhoesTela tela = new CaminhoesTela();
        tela.setLocationRelativeTo(null);
        tela.setVisible(true);
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        UsuariosTela tela = new UsuariosTela(this, false);
        tela.setLocationRelativeTo(null);
        tela.setVisible(true);
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        DocasTela tela = new DocasTela(this, false);
        tela.setLocationRelativeTo(null);
        tela.setVisible(true);
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void btnEntradaDocasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEntradaDocasActionPerformed
        int linhaSelecionada = tabelaFila.getSelectedRow();
        if (linhaSelecionada == -1 || filaDeEspera == null || linhaSelecionada >= filaDeEspera.size()) {
            JOptionPane.showMessageDialog(this, "Selecione um caminhão válido na tabela da fila.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (comboDocas.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma doca livre está disponível ou selecionada.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Movimentacoes movSelecionada = filaDeEspera.get(linhaSelecionada);
        Docas docaSelecionada = (Docas) comboDocas.getSelectedItem();

        movSelecionada.setDoca(docaSelecionada);
        movSelecionada.setStatus(StatusMovimentacao.CHAMADO_PARA_DOCA);
        movSelecionada.setDataHoraChamadaDoca(java.time.LocalDateTime.now());
        docaSelecionada.setStatus("OCUPADA");

        Session session = null;
        Transaction transaction = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.update(movSelecionada);
            session.update(docaSelecionada);
            transaction.commit();
            atualizarTela();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            JOptionPane.showMessageDialog(this, "Erro ao chamar para a doca: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }//GEN-LAST:event_btnEntradaDocasActionPerformed

    private void btnRegistrarChegadaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarChegadaActionPerformed
        Caminhoes caminhaoSelecionado = selecionarCaminhaoAtivo();
        if (caminhaoSelecionado == null) {
            return;
        }

        Motoristas motoristaSelecionado = selecionarMotorista();
        if (motoristaSelecionado == null) {
            return;
        }

        Movimentacoes novaMov = new Movimentacoes();
        novaMov.setCaminhao(caminhaoSelecionado);
        novaMov.setMotorista(motoristaSelecionado);
        novaMov.setStatus(StatusMovimentacao.AGUARDANDO_NA_FILA);
        novaMov.setDataHoraEntrada(java.time.LocalDateTime.now());

        Session session = null;
        Transaction transaction = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.save(novaMov);
            transaction.commit();
            JOptionPane.showMessageDialog(this, "Chegada do caminhão " + caminhaoSelecionado.getPlaca() + " registrada com sucesso!");

            atualizarTela();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            JOptionPane.showMessageDialog(this, "Erro ao registrar a chegada: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }//GEN-LAST:event_btnRegistrarChegadaActionPerformed

    private void comboDocasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboDocasActionPerformed

    }//GEN-LAST:event_comboDocasActionPerformed

    private void btnIniciarOperacaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIniciarOperacaoActionPerformed
        if (movimentacaoDocaSelecionada == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma operação selecionada na tabela de docas.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        movimentacaoDocaSelecionada.setStatus(StatusMovimentacao.EM_OPERACAO);
        movimentacaoDocaSelecionada.setDataHoraInicioOperacao(java.time.LocalDateTime.now());
        salvarMovimentacao(movimentacaoDocaSelecionada);
    }//GEN-LAST:event_btnIniciarOperacaoActionPerformed

    private void btnFinalizarOperacaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarOperacaoActionPerformed
        if (movimentacaoDocaSelecionada == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma operação selecionada na tabela de docas.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        movimentacaoDocaSelecionada.setStatus(StatusMovimentacao.OPERACAO_FINALIZADA);
        movimentacaoDocaSelecionada.setDataHoraFimOperacao(java.time.LocalDateTime.now());
        salvarMovimentacao(movimentacaoDocaSelecionada);
    }//GEN-LAST:event_btnFinalizarOperacaoActionPerformed

    private void btnRegistrarSaidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarSaidaActionPerformed
        if (movimentacaoDocaSelecionada == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma operação selecionada na tabela de docas.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        movimentacaoDocaSelecionada.setStatus(StatusMovimentacao.SAIDA_REGISTRADA);
        movimentacaoDocaSelecionada.setDataHoraSaida(java.time.LocalDateTime.now());
        Docas docaParaLiberar = movimentacaoDocaSelecionada.getDoca();
        docaParaLiberar.setStatus("LIVRE");

        Session session = null;
        Transaction transaction = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.update(movimentacaoDocaSelecionada);
            session.update(docaParaLiberar);
            transaction.commit();
            JOptionPane.showMessageDialog(this, "Saída do caminhão registrada e doca liberada!");
            atualizarTela();

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            JOptionPane.showMessageDialog(this, "Erro ao registrar a saída: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }//GEN-LAST:event_btnRegistrarSaidaActionPerformed

    private void relatorioOperacoesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_relatorioOperacoesActionPerformed
        Session session = null;
        try {
            String caminhoRelatorio = "src/relatorios/RelatorioOperações.jasper";
            File relatorioFile = new File(caminhoRelatorio);
            if (!relatorioFile.exists()) {
                throw new Exception("Arquivo do relatório não foi encontrado no caminho:\n" + caminhoRelatorio);
            }

            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(relatorioFile);

            Map<String, Object> parametros = new HashMap<>();
            session = HibernateUtil.getSessionFactory().openSession();
            session.doWork(conexao -> {
                try {
                    JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, conexao);
                    if (jasperPrint.getPages().isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Nenhum dado encontrado para gerar o relatório.", "Relatório Vazio", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JasperViewer viewer = new JasperViewer(jasperPrint, false);
                        viewer.setTitle("Relatório de Operações");
                        viewer.setVisible(true);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Ocorreu um erro ao preencher o relatório.", e);
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Falha ao gerar o relatório:\n" + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }//GEN-LAST:event_relatorioOperacoesActionPerformed
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Principal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEntradaDocas;
    private javax.swing.JButton btnFinalizarOperacao;
    private javax.swing.JButton btnIniciarOperacao;
    private javax.swing.JButton btnRegistrarChegada;
    private javax.swing.JButton btnRegistrarSaida;
    private javax.swing.JComboBox comboDocas;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem10;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JMenuItem relatorioEntradaSaida;
    private javax.swing.JMenuItem relatorioOperacoes;
    private javax.swing.JTable tabelaDoca;
    private javax.swing.JTable tabelaFila;
    // End of variables declaration//GEN-END:variables

    private Movimentacoes selecionarMovimentacaoAtiva(String titulo, String statusEsperado) {
        List<Movimentacoes> movsFiltradas = movimentacoesNasDocas.values().stream()
                .filter(m -> m.getStatus().toString().equals(statusEsperado))
                .collect(java.util.stream.Collectors.toList());

        if (movsFiltradas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhuma movimentação no status '" + statusEsperado + "' para esta ação.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return (Movimentacoes) JOptionPane.showInputDialog(this,
                "Selecione a movimentação:",
                titulo,
                JOptionPane.QUESTION_MESSAGE,
                null,
                movsFiltradas.toArray(),
                movsFiltradas.get(0));
    }
}
