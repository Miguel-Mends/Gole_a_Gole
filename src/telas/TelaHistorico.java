
package telas;

import java.awt.Font;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import dao.DegustacaoDAO;
import model.Degustacao;
import model.Usuario;
import net.miginfocom.swing.MigLayout;

public class TelaHistorico extends JPanel {

	private static final long serialVersionUID = 1L;

	private TelaPrincipal principal;
	private Usuario usuarioLogado;

	private JTable tabela;
	private DefaultTableModel modelo;
	private TableRowSorter<DefaultTableModel> sorter;
	private JTextField txtPesquisa;
	private JButton btnVoltar;
	private JButton btnAtualizar;
	private JButton btnFiltrar;

	private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public TelaHistorico(TelaPrincipal principal, Usuario usuarioLogado) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;

		setLayout(new MigLayout("wrap 1, fill, insets 15", "[grow, fill]", "[][][grow, fill][]"));

		JLabel lblTitulo = new JLabel("Histórico de Degustações");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblTitulo, "alignx center");

		JPanel pnlPesquisa = new JPanel(new MigLayout("insets 0", "[][grow, fill][]", "[]"));
		pnlPesquisa.add(new JLabel("Pesquisar cerveja:"));
		txtPesquisa = new JTextField();
		pnlPesquisa.add(txtPesquisa);

		btnFiltrar = new JButton("Filtrar");
		pnlPesquisa.add(btnFiltrar);

		add(pnlPesquisa, "growx");
		modelo = new DefaultTableModel(
				new Object[] { "Data", "Cerveja", "Estilo", "Local", "Nota", "Comentários" }, 0) {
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
		tabela.getColumnModel().getColumn(5).setPreferredWidth(200);

		sorter = new TableRowSorter<>(modelo);
		tabela.setRowSorter(sorter);

		add(new JScrollPane(tabela), "grow");

		JPanel pnlBotoes = new JPanel(new MigLayout("insets 0", "[][grow][]", "[]"));
		btnVoltar = new JButton("Voltar");
		btnAtualizar = new JButton("Atualizar");
		pnlBotoes.add(btnVoltar, "cell 0 0");
		pnlBotoes.add(btnAtualizar, "cell 2 0");
		add(pnlBotoes, "growx");

		btnVoltar.addActionListener(e -> this.principal.mostrar(new padrao()));
		btnAtualizar.addActionListener(e -> carregarDados());
		btnFiltrar.addActionListener(e -> filtrar());

		carregarDados();
	}

	// Mostra só as linhas cujo nome da cerveja contém o texto
	private void filtrar() {
		String texto = txtPesquisa.getText().trim();

		if (texto.isEmpty()) {
			sorter.setRowFilter(null);
		} else {
			sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto, 1));
		}
	}

	// Busca as degustações do usuário no banco e preenche a tabela
	private void carregarDados() {
		modelo.setRowCount(0);

		try {
			List<Degustacao> lista = new DegustacaoDAO().listarPorUsuario(usuarioLogado.getId());

			for (Degustacao d : lista) {
				modelo.addRow(new Object[] {
						d.getDataDegustacao().format(formatoData),
						d.getCerveja().getNome(),
						d.getCerveja().getEstilo(),
						d.getLocalDegustacao(),
						d.getNota(),
						d.getComentarios()
				});
			}

			if (lista.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Você ainda não registrou nenhuma degustação.", "Histórico", JOptionPane.INFORMATION_MESSAGE);
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar o histórico:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}
}
