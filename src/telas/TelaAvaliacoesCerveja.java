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

// Mostra todas as avaliações do usuário para UMA cerveja (data, local, nota e comentário).
// Abre a partir da TelaDetalhesDegustacao.
public class TelaAvaliacoesCerveja extends JPanel {

	private static final long serialVersionUID = 1L;

	private TelaPrincipal principal;
	private Usuario usuarioLogado;
	private Cerveja cerveja;

	private JTable tabela;
	private DefaultTableModel modelo;
	private JLabel lblMedia;
	private JTextArea txtComentarioCompleto;
	private JButton btnVoltar;

	// Degustações na mesma ordem das linhas da tabela
	private List<Degustacao> avaliacoes = new ArrayList<>();

	private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public TelaAvaliacoesCerveja(TelaPrincipal principal, Usuario usuarioLogado, Cerveja cerveja) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;
		this.cerveja = cerveja;
		inicializarComponentes();
		carregarDados();
	}

	private void inicializarComponentes() {
		setLayout(new MigLayout("wrap 1, fill, insets 15", "[grow, fill]", "[][][][grow, fill][][80!][]"));

		// Nome da cerveja
		JLabel lblNome = new JLabel(cerveja.getNome());
		lblNome.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblNome, "alignx center");

		// Dados da cerveja (campos vazios são ignorados)
		StringBuilder info = new StringBuilder();
		adicionarInfo(info, cerveja.getEstilo());
		adicionarInfo(info, cerveja.getFabricante());
		adicionarInfo(info, cerveja.getPais_origem());
		adicionarInfo(info, cerveja.getTeor_alcoolico() + "% de álcool");
		adicionarInfo(info, "IBU " + (int) cerveja.getIbu());
		add(new JLabel(info.toString()), "alignx center");

		// Média das notas (preenchida em carregarDados)
		lblMedia = new JLabel(" ");
		lblMedia.setFont(new Font("SansSerif", Font.BOLD, 12));
		add(lblMedia, "alignx center");

		// Tabela (somente leitura)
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

		// Ao selecionar uma linha, mostra o comentário inteiro embaixo
		tabela.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				mostrarComentarioSelecionado();
			}
		});

		add(new JScrollPane(tabela), "grow");

		// Comentário completo (somente leitura)
		add(new JLabel("Comentário completo:"));
		txtComentarioCompleto = new JTextArea();
		txtComentarioCompleto.setEditable(false);
		txtComentarioCompleto.setLineWrap(true);
		txtComentarioCompleto.setWrapStyleWord(true);
		add(new JScrollPane(txtComentarioCompleto), "grow");

		// Botão Voltar (volta para a lista de cervejas)
		JPanel pnlBotoes = new JPanel(new MigLayout("insets 0", "[grow]", "[]"));
		btnVoltar = new JButton("Voltar");
		pnlBotoes.add(btnVoltar, "cell 0 0");
		add(pnlBotoes, "growx");

		btnVoltar.addActionListener(e -> this.principal.mostrar(new TelaDetalhesDegustacao(this.principal, this.usuarioLogado)));
	}

	// Junta o texto na linha de informações, separado por " • " (ignora texto vazio)
	private void adicionarInfo(StringBuilder sb, String texto) {
		if (texto == null || texto.trim().isEmpty()) {
			return;
		}
		if (sb.length() > 0) {
			sb.append("  •  ");
		}
		sb.append(texto.trim());
	}

	// Busca as avaliações desta cerveja e preenche a tabela e a média
	private void carregarDados() {
		modelo.setRowCount(0);
		avaliacoes.clear();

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

			if (!avaliacoes.isEmpty()) {
				lblMedia.setText(String.format("Média das notas: %.1f  (%d avaliação(ões))",
						soma / avaliacoes.size(), avaliacoes.size()));
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar as avaliações:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}

	// Mostra o comentário completo da linha selecionada
	private void mostrarComentarioSelecionado() {
		int linha = tabela.getSelectedRow();
		if (linha == -1) {
			txtComentarioCompleto.setText("");
			return;
		}

		String comentario = avaliacoes.get(linha).getComentarios();
		txtComentarioCompleto.setText(comentario == null ? "" : comentario);
		txtComentarioCompleto.setCaretPosition(0);
	}
}