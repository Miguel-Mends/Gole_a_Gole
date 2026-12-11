package telas;
 
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
 
import model.Usuario;
 
/**
 * Janela principal do sistema (JFrame).
 * Tem uma barra de menu e, abaixo dela, um painel que muda conforme a opção escolhida.
 * Só abre depois do login: a TelaLogin cria esta janela passando o usuário autenticado.
 */
public class TelaPrincipal extends JFrame {
 
	private static final long serialVersionUID = 1L;
 
	// Usuário que fez login (vem da TelaLogin).
	// É repassado para as telas de histórico, cadastro e exclusão de degustação.
	private Usuario usuarioLogado;
 
	/**
	 * Construtor: monta a janela, o menu e as ações.
	 * Recebe o usuário que fez login, por isso a janela não abre sem passar pelo login.
	 * @wbp.parser.constructor
	 */
	public TelaPrincipal(Usuario usuarioLogado) {
		this.usuarioLogado = usuarioLogado;
 
		// ===== Configurações da janela =====
		// Mostra o nome do usuário no título, se ele existir
		String titulo = "Gole a Gole";
		if (usuarioLogado != null && usuarioLogado.getNome() != null) {
			titulo += " - " + usuarioLogado.getNome();
		}
		setTitle(titulo);
		setSize(700, 450);                                   // tamanho da janela
		setLocationRelativeTo(null);                         // centraliza na tela
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);      // fechar a janela encerra o programa
 
		// ===== Menu =====
		JMenuBar menuBar = new JMenuBar();
 
		// --- Menu "Degustação" ---
		JMenu menuCadastros = new JMenu("Degustação");
		JMenuItem itemCadastrar = new JMenuItem("Avaliar nova degustação");
		JMenuItem itemExclusao = new JMenuItem("Excluir avaliação");
		JMenuItem itemSair = new JMenuItem("Sair");
		menuCadastros.add(itemCadastrar);
		menuCadastros.add(itemExclusao);
 
		JMenuItem mntmNewMenuItem = new JMenuItem("Detalhes da degustação");
		menuCadastros.add(mntmNewMenuItem);
		menuCadastros.addSeparator(); // linha separando o "Sair" das outras opções
		menuCadastros.add(itemSair);
 
		// --- Menu "Cervejas" ---
		JMenu menuConsultar = new JMenu("Cervejas");
		JMenuItem itemGaleriaCerveja = new JMenuItem("Galeria de Cervejas"); // ainda sem ação
		menuConsultar.add(itemGaleriaCerveja);
 
		menuBar.add(menuCadastros);
		menuBar.add(menuConsultar);
 
		JMenuItem mntmNewMenuItem_1 = new JMenuItem("Estatisticas"); // ainda sem ação
		menuConsultar.add(mntmNewMenuItem_1);
		setJMenuBar(menuBar); // coloca a barra de menu na janela
 
		// --- Menu "Historico" ---
		JMenu mnhistorico = new JMenu("Historico");
		menuBar.add(mnhistorico);
 
		JMenuItem itemhistdegustacao = new JMenuItem("Historico de degustação");
		mnhistorico.add(itemhistdegustacao);
 
		// ===== Ações dos itens do menu =====
		// Cada item troca o painel exibido na janela pela tela correspondente
		itemhistdegustacao.addActionListener(e -> mostrar(new TelaHistorico(this, this.usuarioLogado)));
		itemCadastrar.addActionListener(e -> mostrar(new TelaCadastroDegustacao(this, this.usuarioLogado)));
		mntmNewMenuItem.addActionListener(e -> mostrar(new TelaDetalhesDegustacao(this, this.usuarioLogado)));
		itemExclusao.addActionListener(e -> mostrar(new TelaExclusaoDegustacao(this, this.usuarioLogado)));
		itemGaleriaCerveja.addActionListener(e -> mostrar(new TelaGaleria(this, this.usuarioLogado)));
		itemSair.addActionListener(e -> System.exit(0)); // encerra o programa
 
		// TODO: Galeria e Estatísticas ainda sem tela
 
		// Tela exibida ao abrir a janela
		mostrar(new padrao());
	}
 
	/**
	 * Troca o painel que aparece dentro da janela.
	 * As telas chamam este método (ex.: botão Voltar) para navegar entre si.
	 */
	public void mostrar(JPanel painel) {
		setContentPane(painel); // define o novo painel como conteúdo da janela
		revalidate();           // recalcula o layout
		repaint();              // redesenha a janela
	}
 
}
 