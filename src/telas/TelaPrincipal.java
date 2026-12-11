package telas;

import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

import model.Usuario;

// Janela principal: menu em cima e, embaixo, o painel da tela escolhida.
// Só abre depois do login (a TelaLogin passa o usuário).
public class TelaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	// Usuário que fez login
	private Usuario usuarioLogado;

	public TelaPrincipal(Usuario usuarioLogado) {
		this.usuarioLogado = usuarioLogado;

		// ===== Janela =====
		// O if evita erro no modo Design do WindowBuilder (lá o usuário é null)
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
		JMenuItem itemEstatisticas = new JMenuItem("Estatísticas"); // ainda sem tela
		menuCervejas.add(itemGaleria);
		menuCervejas.add(itemEstatisticas);

		// Histórico
		JMenu menuHistorico = new JMenu("Histórico");
		JMenuItem itemHistorico = new JMenuItem("Histórico de degustação");
		menuHistorico.add(itemHistorico);

		menuBar.add(menuDegustacao);
		menuBar.add(menuCervejas);
		menuBar.add(menuHistorico);
		setJMenuBar(menuBar);

		// ===== Ações: cada item troca o painel da janela =====
		itemCadastrar.addActionListener(e -> mostrar(new TelaCadastroDegustacao(this, this.usuarioLogado)));
		itemExclusao.addActionListener(e -> mostrar(new TelaExclusaoDegustacao(this, this.usuarioLogado)));
		itemDetalhes.addActionListener(e -> mostrar(new TelaDetalhesDegustacao(this, this.usuarioLogado)));
		itemGaleria.addActionListener(e -> mostrar(new TelaGaleria(this)));
		itemHistorico.addActionListener(e -> mostrar(new TelaHistorico(this, this.usuarioLogado)));
		itemSair.addActionListener(e -> System.exit(0));

		// Tela inicial
		mostrar(new padrao());
	}

	// Troca o painel exibido na janela (as telas usam isto no botão Voltar)
	public void mostrar(JPanel painel) {
		setContentPane(painel);
		revalidate();
		repaint();
	}
}