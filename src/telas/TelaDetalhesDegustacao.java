package telas;

import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import dao.DegustacaoDAO;
import model.Cerveja;
import model.Degustacao;
import model.Usuario;
import net.miginfocom.swing.MigLayout;

// Lista as cervejas que o usuário já avaliou (uma linha por cerveja, com a média das notas).
// Dois cliques em uma cerveja abrem a TelaAvaliacoesCerveja.
public class TelaDetalhesDegustacao extends JPanel {

	private static final long serialVersionUID = 1L;

	private TelaPrincipal principal;
	private Usuario usuarioLogado;

	private JTable tabela;
	private DefaultTableModel modelo;
	private JButton btnVoltar;
	private JButton btnVerAvaliacoes;

	// Cervejas na mesma ordem das linhas da tabela
	private List<Cerveja> cervejas = new ArrayList<>();

	public TelaDetalhesDegustacao(TelaPrincipal principal, Usuario usuarioLogado) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;
		inicializarComponentes();
		carregarDados();
	}

	private void inicializarComponentes() {
		setLayout(new MigLayout("wrap 1, fill, insets 15", "[grow, fill]", "[][][grow, fill][]"));

		// Título e dica
		JLabel lblTitulo = new JLabel("Detalhes da Degustação");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblTitulo, "alignx center");

		add(new JLabel("Dê dois cliques em uma cerveja para ver cada comentário e nota."), "alignx center");

		// Tabela (somente leitura)
		modelo = new DefaultTableModel(
				new Object[] { "Cerveja", "Estilo", "Degustações", "Média das notas" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabela = new JTable(modelo);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.getTableHeader().setReorderingAllowed(false);
		tabela.getColumnModel().getColumn(2).setPreferredWidth(90);
		tabela.getColumnModel().getColumn(3).setPreferredWidth(110);

		// Dois cliques abrem as avaliações da cerveja
		tabela.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					abrirAvaliacoes();
				}
			}
		});

		add(new JScrollPane(tabela), "grow");

		// Botões
		JPanel pnlBotoes = new JPanel(new MigLayout("insets 0", "[][grow][]", "[]"));
		btnVoltar = new JButton("Voltar");
		btnVerAvaliacoes = new JButton("Ver avaliações");
		pnlBotoes.add(btnVoltar, "cell 0 0");
		pnlBotoes.add(btnVerAvaliacoes, "cell 2 0");
		add(pnlBotoes, "growx");

		btnVoltar.addActionListener(e -> this.principal.mostrar(new padrao()));
		btnVerAvaliacoes.addActionListener(e -> abrirAvaliacoes());
	}

	// Busca as degustações do usuário e agrupa por cerveja (uma linha para cada)
	private void carregarDados() {
		modelo.setRowCount(0);
		cervejas.clear();

		try {
			List<Degustacao> lista = new DegustacaoDAO().listarPorUsuario(usuarioLogado.getId());

			// Agrupa pelo id da cerveja (LinkedHashMap mantém a ordem)
			Map<Integer, Cerveja> porCerveja = new LinkedHashMap<>();
			Map<Integer, Integer> quantidade = new HashMap<>();
			Map<Integer, Double> somaNotas = new HashMap<>();

			for (Degustacao d : lista) {
				int id = d.getCerveja().getId();
				porCerveja.putIfAbsent(id, d.getCerveja());
				quantidade.merge(id, 1, Integer::sum);
				somaNotas.merge(id, d.getNota(), Double::sum);
			}

			for (Map.Entry<Integer, Cerveja> entrada : porCerveja.entrySet()) {
				int id = entrada.getKey();
				Cerveja c = entrada.getValue();
				double media = somaNotas.get(id) / quantidade.get(id);

				cervejas.add(c);
				modelo.addRow(new Object[] {
						c.getNome(),
						c.getEstilo(),
						quantidade.get(id),
						String.format("%.1f", media)
				});
			}

			if (lista.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Você ainda não registrou nenhuma degustação.", "Detalhes", JOptionPane.INFORMATION_MESSAGE);
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar as degustações:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}

	// Abre as avaliações da cerveja selecionada
	private void abrirAvaliacoes() {
		int linha = tabela.getSelectedRow();
		if (linha == -1) {
			JOptionPane.showMessageDialog(this, "Selecione uma cerveja na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		principal.mostrar(new TelaAvaliacoesCerveja(principal, usuarioLogado, cervejas.get(linha)));
	}
}