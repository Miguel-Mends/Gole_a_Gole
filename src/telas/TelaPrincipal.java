
package telas;

import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import model.Usuario;

// Janela principal: menu em cima e, embaixo, o painel da tela escolhida.
public class TelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    // Usuário que fez login
    private Usuario usuarioLogado;

    public TelaPrincipal(Usuario usuarioLogado) {

        this.usuarioLogado = usuarioLogado;

        // ===== Janela =====
        String titulo = "Gole a Gole";

        if (usuarioLogado != null && usuarioLogado.getNome() != null) {
            titulo += " - " + usuarioLogado.getNome();
        }

        setTitle(titulo);
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(Toolkit.getDefaultToolkit().getImage("img/icone.png"));

        // ===== Menu =====

        JMenuBar menuBar = new JMenuBar();

        // Degustação
        JMenu menuDegustacao = new JMenu("Degustação");

        JMenuItem itemCadastrar = new JMenuItem("Avaliar nova degustação");
        JMenuItem itemExclusao = new JMenuItem("Excluir avaliação");
        JMenuItem itemDetalhes = new JMenuItem("Detalhes da degustação");
        JMenuItem itemSair = new JMenuItem("Sair");

        menuDegustacao.add(itemCadastrar);
        menuDegustacao.add(itemExclusao);
        menuDegustacao.add(itemDetalhes);
        menuDegustacao.addSeparator();
        menuDegustacao.add(itemSair);

        // Cervejas
        JMenu menuCervejas = new JMenu("Cervejas");

        JMenuItem itemGaleria = new JMenuItem("Galeria de Cervejas");
        JMenuItem ItemEstatisticas = new JMenuItem("Estatisticas");

        menuCervejas.add(itemGaleria);
        menuCervejas.add(ItemEstatisticas);

        // Histórico
        JMenu menuHistorico = new JMenu("Histórico");

        JMenuItem itemHistorico = new JMenuItem("Histórico de degustação");

        menuHistorico.add(itemHistorico);

        // Adicionando menus à barra
        menuBar.add(menuDegustacao);
        menuBar.add(menuCervejas);
        menuBar.add(menuHistorico);

        setJMenuBar(menuBar);

        // ===== Ações: trocas de telas=====
        itemCadastrar.addActionListener(e -> mostrar(new TelaCadastroDegustacao(this, this.usuarioLogado)));
        itemExclusao.addActionListener(e -> mostrar(new TelaExclusaoDegustacao(this, this.usuarioLogado)));
        itemDetalhes.addActionListener(e -> mostrar(new TelaDetalhesDegustacao(this, this.usuarioLogado)));
        itemGaleria.addActionListener(e -> mostrar(new TelaGaleria(this)));
        itemHistorico.addActionListener(e -> mostrar(new TelaHistorico(this, this.usuarioLogado)));
        ItemEstatisticas.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Estatisticas clicado");
            try {

                TelaEstatisticas tela = new TelaEstatisticas(this, this.usuarioLogado);

                mostrar(tela);

                JOptionPane.showMessageDialog(this, "Tela de Estatísticas aberta!");

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Erro: " + ex.getMessage()
                );

                ex.printStackTrace();
            }
        });
        itemSair.addActionListener(e -> System.exit(0));
        // Tela inicial
        mostrar(new padrao());

    }

    // Troca o painel exibido na janela
    public void mostrar(JPanel painel) {

        setContentPane(painel);
        revalidate();
        repaint();

    }

}
