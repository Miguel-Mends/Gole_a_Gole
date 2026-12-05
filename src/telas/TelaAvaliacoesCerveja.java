package telas;

import java.awt.Font;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import dao.DegustacaoDAO;
import model.Cerveja;
import model.Degustacao;
import model.Usuario;
import net.miginfocom.swing.MigLayout;

/**
 * Tela (JPanel) com todas as avaliações que o usuário fez de UMA cerveja:
 * data, local, nota e comentário de cada degustação.
 * Abre a partir da TelaDetalhesDegustacao.
 */
public class TelaAvaliacoesCerveja extends JPanel {

	private static final long serialVersionUID = 1L;

	private TelaPrincipal principal;
	private Usuario usuarioLogado;
	private Cerveja cerveja; // cerveja cujas avaliações são mostradas

	private JTable tabela;
	private DefaultTableModel modelo;
	private JLabel lblMedia;
	private JTextArea txtComentarioCompleto;
	private JButton btnVoltar;

	// Degustações na MESMA ordem das linhas da tabela
	private List<Degustacao> avaliacoes = new ArrayList<>();

	private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	/**
	 * Construtor: recebe a janela principal, o usuário logado e a cerveja escolhida.
	 */
	public TelaAvaliacoesCerveja(TelaPrincipal principal, Usuario usuarioLogado, Cerveja cerveja) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;
		this.cerveja = cerveja;
		inicializarComponentes();
		carregarDados();
	}

	/**
	 * Cria e organiza os componentes visuais.
	 */
	private void inicializarComponentes() {
		// Linhas: [nome] [dados da cerveja] [média] [tabela que cresce]
		//         [rótulo do comentário] [área do comentário] [botões]
		setLayout(new MigLayout("wrap 1, fill, insets 15", "[grow, fill]", "[][][][grow, fill][][80!][]"));

		// ----- Nome da cerveja -----
		JLabel lblNome = new JLabel(cerveja.getNome());
		lblNome.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblNome, "alignx center");

		// ----- Dados da cerveja (campos vazios são ignorados) -----
		StringBuilder info = new StringBuilder();
		adicionarInfo(info, cerveja.getEstilo());
		adicionarInfo(info, cerveja.getFabricante());
		adicionarInfo(info, cerveja.getPais_origem());
		adicionarInfo(info, cerveja.getTeor_alcoolico() + "% de álcool");
		adicionarInfo(info, "IBU " + (int) cerveja.getIbu());
		add(new JLabel(info.toString()), "alignx center");

		// ----- Média das notas (preenchida em carregarDados) -----
		lblMedia = new JLabel(" ");
		lblMedia.setFont(new Font("SansSerif", Font.BOLD, 12));
		add(lblMedia, "alignx center");

		// ----- Tabela (não editável) -----
		modelo = new DefaultTableModel(
				new Object[] { "Data", "Local", "Nota", "Comentário" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabela = new JTable(modelo);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.getTableHeader().setReorderingAllowed(false);
		tabela.getColumnModel().getColumn(0).setPreferredWidth(80);
		tabela.getColumnModel().getColumn(2).setPreferredWidth(50);
		tabela.getColumnModel().getColumn(3).setPreferredWidth(250);

		// Ao selecionar uma linha, mostra o comentário inteiro na área de baixo
		tabela.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				mostrarComentarioSelecionado();
			}
		});

		add(new JScrollPane(tabela), "grow");

		// ----- Comentário completo da linha selecionada -----
		add(new JLabel("Comentário completo:"));
		txtComentarioCompleto = new JTextArea();
		txtComentarioCompleto.setEditable(false);   // só leitura
		txtComentarioCompleto.setLineWrap(true);    // quebra de linha automática
		txtComentarioCompleto.setWrapStyleWord(true);
		add(new JScrollPane(txtComentarioCompleto), "grow");

		// ----- Botão Voltar -----
		JPanel pnlBotoes = new JPanel(new MigLayout("insets 0", "[grow]", "[]"));
		btnVoltar = new JButton("Voltar");
		pnlBotoes.add(btnVoltar, "cell 0 0");
		add(pnlBotoes, "growx");

		// Volta para a lista de cervejas
		btnVoltar.addActionListener(e -> this.principal.mostrar(new TelaDetalhesDegustacao(this.principal, this.usuarioLogado)));
	}

	/**
	 * Junta um texto na linha de informações, separando por " • ".
	 * Ignora textos vazios.
	 */
	private void adicionarInfo(StringBuilder sb, String texto) {
		if (texto == null || texto.trim().isEmpty()) {
			return;
		}
		if (sb.length() > 0) {
			sb.append("  •  ");
		}
		sb.append(texto.trim());
	}

	/**
	 * Busca no banco as degustações do usuário para esta cerveja
	 * e preenche a tabela e a média das notas.
	 */
	private void carregarDados() {
		modelo.setRowCount(0);
		avaliacoes.clear();

		if (usuarioLogado == null) {
			JOptionPane.showMessageDialog(this, "Nenhum usuário logado.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		try {
			avaliacoes = new DegustacaoDAO().listarPorUsuarioECerveja(usuarioLogado.getId(), cerveja.getId());

			double soma = 0;
			for (Degustacao d : avaliacoes) {
				soma += d.getNota();
				modelo.addRow(new Object[] {
						d.getDataDegustacao().format(formatoData),
						d.getLocalDegustacao(),
						d.getNota(),
						d.getComentarios()
				});
			}

			// Média das notas e quantidade de avaliações
			if (!avaliacoes.isEmpty()) {
				lblMedia.setText(String.format("Média das notas: %.1f  (%d avaliação(ões))",
						soma / avaliacoes.size(), avaliacoes.size()));
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar as avaliações:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}

	/**
	 * Mostra, na área de baixo, o comentário completo da linha selecionada.
	 */
	private void mostrarComentarioSelecionado() {
		int linha = tabela.getSelectedRow();
		if (linha == -1) {
			txtComentarioCompleto.setText("");
			return;
		}

		String comentario = avaliacoes.get(linha).getComentarios();
		txtComentarioCompleto.setText(comentario == null ? "" : comentario);
		txtComentarioCompleto.setCaretPosition(0); // começa a mostrar do início do texto
	}
}
