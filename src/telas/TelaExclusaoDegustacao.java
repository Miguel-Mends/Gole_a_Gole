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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import dao.DegustacaoDAO;
import model.Degustacao;
import model.Usuario;
import net.miginfocom.swing.MigLayout;

// Lista as degustações do usuário e exclui a que for selecionada.
public class TelaExclusaoDegustacao extends JPanel {

	private static final long serialVersionUID = 1L;

	private TelaPrincipal principal;
	private Usuario usuarioLogado;

	private JTable tabela;
	private DefaultTableModel modelo;
	private JButton btnVoltar;
	private JButton btnExcluir;

	// Degustações na mesma ordem das linhas da tabela (o id não aparece na tabela)
	private List<Degustacao> degustacoes = new ArrayList<>();

	private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public TelaExclusaoDegustacao(TelaPrincipal principal, Usuario usuarioLogado) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;
		inicializarComponentes();
		carregarDados();
	}

	private void inicializarComponentes() {
		setLayout(new MigLayout("wrap 1, fill, insets 15", "[grow, fill]", "[][grow, fill][]"));

		// Título
		JLabel lblTitulo = new JLabel("Excluir Degustação");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblTitulo, "alignx center");

		// Tabela (somente leitura)
		modelo = new DefaultTableModel(
				new Object[] { "Data", "Cerveja", "Estilo", "Local", "Nota" }, 0) {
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
		tabela.getColumnModel().getColumn(4).setPreferredWidth(50);

		add(new JScrollPane(tabela), "grow");

		// Botões
		JPanel pnlBotoes = new JPanel(new MigLayout("insets 0", "[][grow][]", "[]"));
		btnVoltar = new JButton("Voltar");
		btnExcluir = new JButton("Excluir selecionada");
		pnlBotoes.add(btnVoltar, "cell 0 0");
		pnlBotoes.add(btnExcluir, "cell 2 0");
		add(pnlBotoes, "growx");

		btnVoltar.addActionListener(e -> this.principal.mostrar(new padrao()));
		btnExcluir.addActionListener(e -> excluirSelecionada());
	}

	// Busca as degustações do usuário e preenche a tabela (também usado depois de excluir)
	private void carregarDados() {
		modelo.setRowCount(0);
		degustacoes.clear();

		try {
			degustacoes = new DegustacaoDAO().listarPorUsuario(usuarioLogado.getId());

			for (Degustacao d : degustacoes) {
				modelo.addRow(new Object[] {
						d.getDataDegustacao().format(formatoData),
						d.getCerveja().getNome(),
						d.getCerveja().getEstilo(),
						d.getLocalDegustacao(),
						d.getNota()
				});
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar as degustações:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}

	// Pede confirmação e exclui a degustação selecionada
	private void excluirSelecionada() {
		int linha = tabela.getSelectedRow();
		if (linha == -1) {
			JOptionPane.showMessageDialog(this, "Selecione uma degustação na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		Degustacao selecionada = degustacoes.get(linha);

		int opcao = JOptionPane.showConfirmDialog(this,
				"Excluir a degustação de \"" + selecionada.getCerveja().getNome() + "\" ("
						+ selecionada.getDataDegustacao().format(formatoData) + ")?\nEssa ação não pode ser desfeita.",
				"Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (opcao != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			new DegustacaoDAO().excluir(selecionada.getId());
			JOptionPane.showMessageDialog(this, "Degustação excluída com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			carregarDados();
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao excluir:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}
}