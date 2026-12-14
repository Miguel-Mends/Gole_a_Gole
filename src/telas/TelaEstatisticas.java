
package telas;

import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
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
import model.Cerveja;
import model.Degustacao;
import model.Usuario;
import net.miginfocom.swing.MigLayout;


public class TelaEstatisticas extends JPanel {

	private static final long serialVersionUID = 1L;

	private TelaPrincipal principal;

	private Usuario usuarioLogado;

	private List<Degustacao> degustacoes = new ArrayList<>();
	
	private List<Cerveja> cervejas = new ArrayList<>();

	private JTable tabela;
	private DefaultTableModel modelo;
	private JLabel lblSelecionada;
	private DefaultTableModel modeloEstilo;
	private DefaultTableModel modeloRanking;
	private DefaultTableModel modeloMes;
	private JButton btnVoltar;

	public TelaEstatisticas(TelaPrincipal principal, Usuario usuarioLogado) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;
		initComponents();
		carregarDados();
	}

	private void initComponents() {
		setLayout(new MigLayout("wrap 1, fill, insets 15", "[grow]", "[][][grow 40, fill][][grow 60, fill][]"));

		JLabel lblTitulo = new JLabel("Estatísticas");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblTitulo, "alignx center");
		add(new JLabel("Clique em uma cerveja para ver as estatísticas dela."), "alignx center");

		modelo = criarModelo("Cerveja", "Estilo", "Degustações", "Média das notas");
		tabela = new JTable(modelo);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.getTableHeader().setReorderingAllowed(false);

		tabela.addMouseListener(new MouseAdapter() {
		    public void mouseClicked(MouseEvent e) {
		        int linha = tabela.getSelectedRow();

		        if (linha >= 0) {
		            aoSelecionarCerveja(linha);
		        }
		    }
		});
		add(new JScrollPane(tabela), "grow");

		lblSelecionada = new JLabel("Nenhuma cerveja selecionada.");
		lblSelecionada.setFont(new Font("SansSerif", Font.BOLD, 13));
		add(lblSelecionada);

		modeloEstilo = criarModelo("Item", "Qtd", "Média");
		modeloRanking = criarModelo("Pos.", "Cerveja", "Média");
		modeloMes = criarModelo("Mês", "Qtd");

		JPanel pnlEstatisticas = new JPanel(new MigLayout("insets 0", "[grow, fill][grow, fill][grow, fill]", "[][grow, fill]"));
		pnlEstatisticas.add(new JLabel("Média por estilo"), "cell 0 0");
		pnlEstatisticas.add(new JLabel("Ranking de notas"), "cell 1 0");
		pnlEstatisticas.add(new JLabel("Contagem por mês"), "cell 2 0");
		pnlEstatisticas.add(new JScrollPane(new JTable(modeloEstilo)), "cell 0 1");
		pnlEstatisticas.add(new JScrollPane(new JTable(modeloRanking)), "cell 1 1");
		pnlEstatisticas.add(new JScrollPane(new JTable(modeloMes)), "cell 2 1");
		add(pnlEstatisticas, "grow");

		btnVoltar = new JButton("Voltar");
		add(btnVoltar, "alignx left");
		btnVoltar.addActionListener(e -> this.principal.mostrar(new padrao()));
	}

	private DefaultTableModel criarModelo(String... colunas) {
		return new DefaultTableModel(colunas, 0) {
			private static final long serialVersionUID = 1L;

		};
	}
	/**
		busca as degustações do usuário e monta a tabela de cervejas.
	 */
	private void carregarDados() {
		modelo.setRowCount(0);
		cervejas.clear();

		if (usuarioLogado == null) {
			JOptionPane.showMessageDialog(this, "Nenhum usuário logado.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		try {
			// Guarda TODAS as degustações do usuário no campo
			degustacoes = new DegustacaoDAO().listarPorUsuario(usuarioLogado.getId());
			// 1º for: monta a lista de cervejas SEM repetir
			// (uma cerveja provada 2 vezes tem 2 degustações, mas entra 1 vez só)
			for (Degustacao d : degustacoes) {
				if (!jaEstaNaLista(d.getCerveja())) {
					cervejas.add(d.getCerveja());
				}
			}
			// 2º for: uma linha da tabela para cada cerveja
			// (a linha n da tabela é a posição n da lista "cervejas")
			for (Cerveja c : cervejas) {
				modelo.addRow(new Object[] {
					c.getNome(),
					c.getEstilo(),
					contarDegustacoes(c),
					String.format("%.1f", calcularMedia(c))
				});
			}

			if (degustacoes.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Você ainda não registrou nenhuma degustação.", "Estatísticas", JOptionPane.INFORMATION_MESSAGE);
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar as degustações:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}

	/**
	 * diz se essa cerveja (pelo id) já está na lista "cervejas".
	 */
	private boolean jaEstaNaLista(Cerveja c) {
		for (Cerveja existente : cervejas) {
			if (existente.getId() == c.getId()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * quantas degustações do usuário são dessa cerveja.
	 */
	private int contarDegustacoes(Cerveja c) {
		int quantidade = 0;
		for (Degustacao d : degustacoes) {
			if (d.getCerveja().getId() == c.getId()) {
				quantidade++;
			}
		}
		return quantidade;
	}

	private double calcularMedia(Cerveja c) {
		double soma = 0;
		for (Degustacao d : degustacoes) {
			if (d.getCerveja().getId() == c.getId()) {
				soma += d.getNota();
			}
		}
		return soma / contarDegustacoes(c);
	}

	private void aoSelecionarCerveja(int linha) {
		Cerveja escolhida = cervejas.get(linha);
		lblSelecionada.setText("Cerveja selecionada: " + escolhida.getNome());
		preencherMediaPorEstilo(escolhida);
		preencherContagemPorMes(escolhida);
		preencherRanking(escolhida);
	}

	private void preencherMediaPorEstilo(Cerveja escolhida) {
		modeloEstilo.setRowCount(0);
		double soma = 0;
		int quantidade = 0;
		for (Degustacao d : degustacoes) {
			if (d.getCerveja().getEstilo().equals(escolhida.getEstilo())) {
				soma += d.getNota();
				quantidade++;
			}
		}
		double mediaDoEstilo = soma / quantidade;

		modeloEstilo.addRow(new Object[] { "Estilo " + escolhida.getEstilo(), quantidade, String.format("%.1f", mediaDoEstilo) });
		modeloEstilo.addRow(new Object[] { escolhida.getNome(), contarDegustacoes(escolhida), String.format("%.1f", calcularMedia(escolhida)) });
	}

	private void preencherContagemPorMes(Cerveja escolhida) {
		modeloMes.setRowCount(0);
		List<String> meses = new ArrayList<>();      // "2026-12", "2026-11"
		List<Integer> contagens = new ArrayList<>(); // quantas degustações em cada mês

		for (Degustacao d : degustacoes) {
			if (d.getCerveja().getId() == escolhida.getId()) {
				String mes = d.getDataDegustacao().getYear() + "-" + String.format("%02d", d.getDataDegustacao().getMonthValue());

				int posicao = meses.indexOf(mes);
				if (posicao == -1) {
					meses.add(mes);
					contagens.add(1);
				} else {
					contagens.set(posicao, contagens.get(posicao) + 1);
				}
			}
		}

		for (int i = 0; i < meses.size(); i++) {
			modeloMes.addRow(new Object[] { meses.get(i), contagens.get(i) });
		}
	}

	private void preencherRanking(Cerveja escolhida) {
		modeloRanking.setRowCount(0);

		List<Cerveja> restantes = new ArrayList<>(cervejas);
		int posicao = 1;

		while (!restantes.isEmpty()) {
			// procura a de maior média entre as que sobraram
			Cerveja melhor = restantes.get(0);
			for (Cerveja c : restantes) {
				if (calcularMedia(c) > calcularMedia(melhor)) {
					melhor = c;
				}
			}
			String nome = melhor.getNome();
			if (melhor.getId() == escolhida.getId()) {
				nome = "> " + nome;
			}
			modeloRanking.addRow(new Object[] { posicao + "º", nome, String.format("%.1f", calcularMedia(melhor)) });
			restantes.remove(melhor);
			posicao++;
		}
	}
}
