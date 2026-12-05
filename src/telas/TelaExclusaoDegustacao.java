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

/**
 * Tela (JPanel) que lista as degustações do usuário logado
 * e permite excluir a degustação selecionada na tabela.
 */
public class TelaExclusaoDegustacao extends JPanel {

	private static final long serialVersionUID = 1L;

	// Janela principal: usada para voltar à tela inicial (principal.mostrar(...))
	private TelaPrincipal principal;

	// Usuário que fez login: só as degustações dele aparecem na tabela
	private Usuario usuarioLogado;

	// Componentes da tela
	private JTable tabela;               // tabela que mostra as degustações
	private DefaultTableModel modelo;    // dados da tabela (linhas e colunas)
	private JButton btnVoltar;           // volta para a tela inicial
	private JButton btnExcluir;          // exclui a degustação selecionada

	// Guarda as degustações na MESMA ordem das linhas da tabela.
	// Serve para descobrir o id da degustação escolhida (o id não aparece na tabela).
	private List<Degustacao> degustacoes = new ArrayList<>();

	// Formato da data exibida na tabela (ex.: 05/12/2026)
	private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	/**
	 * Construtor: recebe a janela principal e o usuário logado,
	 * monta os componentes e já carrega os dados do banco.
	 * @wbp.parser.constructor
	 */
	public TelaExclusaoDegustacao(TelaPrincipal principal, Usuario usuarioLogado) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;
		inicializarComponentes(); // desenha a tela
		carregarDados();          // preenche a tabela com as degustações do usuário
	}

	/**
	 * Cria e organiza todos os componentes visuais da tela.
	 */
	private void inicializarComponentes() {
		// Layout MigLayout: 1 coluna ("wrap 1"), ocupando todo o espaço ("fill").
		// Linhas: [título] [tabela, que cresce] [botões]
		setLayout(new MigLayout("wrap 1, fill, insets 15", "[grow, fill]", "[][grow, fill][]"));

		// ----- Título -----
		JLabel lblTitulo = new JLabel("Excluir Degustação");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblTitulo, "alignx center");

		// ----- Tabela -----
		// Cria o modelo com os nomes das colunas e 0 linhas no início.
		// O isCellEditable retorna false para a tabela não ser editável (só leitura).
		modelo = new DefaultTableModel(
				new Object[] { "Data", "Cerveja", "Estilo", "Local", "Nota" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabela = new JTable(modelo);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // só uma linha por vez
		tabela.getTableHeader().setReorderingAllowed(false);          // não deixa arrastar colunas
		tabela.getColumnModel().getColumn(0).setPreferredWidth(80);   // largura da coluna Data
		tabela.getColumnModel().getColumn(4).setPreferredWidth(50);   // largura da coluna Nota

		// JScrollPane adiciona a barra de rolagem quando há muitas linhas
		add(new JScrollPane(tabela), "grow");

		// ----- Botões -----
		// Painel com 3 colunas: [Voltar] [espaço que cresce] [Excluir]
		JPanel pnlBotoes = new JPanel(new MigLayout("insets 0", "[][grow][]", "[]"));
		btnVoltar = new JButton("Voltar");
		btnExcluir = new JButton("Excluir selecionada");
		pnlBotoes.add(btnVoltar, "cell 0 0");   // canto esquerdo
		pnlBotoes.add(btnExcluir, "cell 2 0");  // canto direito
		add(pnlBotoes, "growx");

		// ----- Ações dos botões -----
		// Voltar: troca o painel da janela principal pela tela inicial
		btnVoltar.addActionListener(e -> this.principal.mostrar(new padrao()));
		// Excluir: chama o método que confirma e apaga do banco
		btnExcluir.addActionListener(e -> excluirSelecionada());
	}

	/**
	 * Busca no banco as degustações do usuário logado e preenche a tabela.
	 * Também é chamado depois de uma exclusão, para atualizar a lista.
	 */
	private void carregarDados() {
		modelo.setRowCount(0); // limpa a tabela
		degustacoes.clear();   // limpa a lista de apoio

		// Sem usuário logado não há o que listar
		if (usuarioLogado == null) {
			JOptionPane.showMessageDialog(this, "Nenhum usuário logado.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		try {
			// Pega no banco todas as degustações desse usuário (mais recentes primeiro)
			degustacoes = new DegustacaoDAO().listarPorUsuario(usuarioLogado.getId());

			// Cada degustação vira uma linha da tabela (na mesma ordem da lista)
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
			// Erro de banco: avisa o usuário e imprime detalhes no console
			JOptionPane.showMessageDialog(this, "Erro ao carregar as degustações:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}

	/**
	 * Exclui a degustação selecionada na tabela, depois de pedir confirmação.
	 */
	private void excluirSelecionada() {
		// getSelectedRow() devolve -1 quando nenhuma linha está selecionada
		int linha = tabela.getSelectedRow();
		if (linha == -1) {
			JOptionPane.showMessageDialog(this, "Selecione uma degustação na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		// A posição da linha na tabela é a mesma posição na lista,
		// então pegamos o objeto completo (com o id) pela lista.
		Degustacao selecionada = degustacoes.get(linha);

		// Pergunta se o usuário tem certeza (Sim / Não)
		int opcao = JOptionPane.showConfirmDialog(this,
				"Excluir a degustação de \"" + selecionada.getCerveja().getNome() + "\" ("
						+ selecionada.getDataDegustacao().format(formatoData) + ")?\nEssa ação não pode ser desfeita.",
				"Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		// Se não clicou em "Sim", cancela e não apaga nada
		if (opcao != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			// Apaga do banco usando o id da degustação (DELETE ... WHERE id = ?)
			new DegustacaoDAO().excluir(selecionada.getId());
			JOptionPane.showMessageDialog(this, "Degustação excluída com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			carregarDados(); // recarrega a tabela sem a linha excluída
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao excluir:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}
	}
}