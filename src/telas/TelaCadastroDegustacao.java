package telas;

import java.awt.Font;
import java.io.File;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.MaskFormatter;

import dao.CervejaDAO;
import dao.DegustacaoDAO;
import model.Cerveja;
import model.Degustacao;
import model.Usuario;
import net.miginfocom.swing.MigLayout;

// Cadastra uma degustação junto com os dados da cerveja.
public class TelaCadastroDegustacao extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	// Campos da cerveja
	private JTextField txtNomeCerveja;
	private JTextField txtEstilo;
	private JSpinner spnTeorAlcoolico;
	private JSpinner spnIbu;
	private JTextField txtPaisOrigem;
	private JTextField txtFabricante;
	private JTextField txtCaminhoImagem;

	// Campos da degustação
	private JFormattedTextField txtData;
	private JTextField txtLocal;
	private JSpinner spnNota;
	private JTextArea txtComentarios;

	// Botões
	private JButton btnSalvar;
	private JButton btnLimpar;
	private JButton btnVoltar;

	private TelaPrincipal principal;
	private Usuario usuarioLogado;

	public TelaCadastroDegustacao(TelaPrincipal principal, Usuario usuarioLogado) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;
		inicializarComponentes();
	}

	private void inicializarComponentes() {
		setLayout(new MigLayout("wrap 1, fillx, insets 15", "[grow, fill]", "[]10[]10[grow]15[]"));

		// Título
		JLabel lblTitulo = new JLabel("Registrar Nova Degustação");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblTitulo, "alignx center");

		// ===== Dados da cerveja =====
		JPanel pnlCerveja = new JPanel(new MigLayout("wrap 4, fillx, insets 10", "[right][grow, fill]15[right][grow, fill]"));
		pnlCerveja.setBorder(BorderFactory.createTitledBorder("Dados da Cerveja"));

		// Nome e estilo
		pnlCerveja.add(new JLabel("Nome:*"));
		txtNomeCerveja = new JTextField();
		pnlCerveja.add(txtNomeCerveja);

		pnlCerveja.add(new JLabel("Estilo:*"));
		txtEstilo = new JTextField();
		pnlCerveja.add(txtEstilo);

		// Fabricante e país
		pnlCerveja.add(new JLabel("Fabricante:"));
		txtFabricante = new JTextField();
		pnlCerveja.add(txtFabricante);

		pnlCerveja.add(new JLabel("País de Origem:"));
		txtPaisOrigem = new JTextField();
		pnlCerveja.add(txtPaisOrigem);

		// Teor alcoólico e IBU
		pnlCerveja.add(new JLabel("Teor Alcoólico (%):"));
		spnTeorAlcoolico = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 100.0, 0.1));
		pnlCerveja.add(spnTeorAlcoolico);

		pnlCerveja.add(new JLabel("IBU:"));
		spnIbu = new JSpinner(new SpinnerNumberModel(20, 0, 1000, 1));
		pnlCerveja.add(spnIbu);

		// Imagem
		pnlCerveja.add(new JLabel("Imagem:"));
		txtCaminhoImagem = new JTextField();
		txtCaminhoImagem.setEditable(false);
		pnlCerveja.add(txtCaminhoImagem, "span 2, growx");
		JButton btnImagem = new JButton("Escolher...");
		btnImagem.addActionListener(e -> escolherImagem());
		pnlCerveja.add(btnImagem);

		add(pnlCerveja, "growx");

		// ===== Dados da degustação =====
		JPanel pnlDegustacao = new JPanel(new MigLayout("wrap 4, fillx, insets 10", "[right][grow, fill]15[right][grow, fill]", "[][][grow]"));
		pnlDegustacao.setBorder(BorderFactory.createTitledBorder("Avaliação e Degustação"));

		// Data e nota
		pnlDegustacao.add(new JLabel("Data (dd/MM/aaaa):*"));
		try {
			MaskFormatter maskData = new MaskFormatter("##/##/####");
			maskData.setPlaceholderCharacter('_');
			txtData = new JFormattedTextField(maskData);
		} catch (ParseException e) {
			txtData = new JFormattedTextField();
		}
		txtData.setText(LocalDate.now().format(FORMATO_DATA));
		pnlDegustacao.add(txtData);

		pnlDegustacao.add(new JLabel("Nota (0 a 10):*"));
		spnNota = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 10.0, 0.5));
		pnlDegustacao.add(spnNota);

		// Local
		pnlDegustacao.add(new JLabel("Local:*"));
		txtLocal = new JTextField();
		pnlDegustacao.add(txtLocal, "span 3, growx");

		// Comentários
		pnlDegustacao.add(new JLabel("Comentários:"), "top");
		txtComentarios = new JTextArea(4, 20);
		txtComentarios.setLineWrap(true);
		txtComentarios.setWrapStyleWord(true);
		pnlDegustacao.add(new JScrollPane(txtComentarios), "span 3, grow");

		add(pnlDegustacao, "grow");

		// ===== Botões =====
		JPanel pnlBotoes = new JPanel(new MigLayout("insets 0", "[][grow][][]", "[]"));
		btnVoltar = new JButton("Voltar");
		btnLimpar = new JButton("Limpar Campos");
		btnSalvar = new JButton("Salvar Cerveja e Degustação");

		pnlBotoes.add(btnVoltar, "cell 0 0");
		pnlBotoes.add(btnLimpar, "cell 2 0");
		pnlBotoes.add(btnSalvar, "cell 3 0");
		add(pnlBotoes, "growx");

		btnVoltar.addActionListener(e -> this.principal.mostrar(new padrao()));
		btnLimpar.addActionListener(e -> limparCampos());
		btnSalvar.addActionListener(e -> salvarTudo());
	}

	// Abre a janela para escolher a imagem e guarda o caminho do arquivo
	private void escolherImagem() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setDialogTitle("Selecione a imagem da cerveja");
		fileChooser.setFileFilter(new FileNameExtensionFilter("Imagens (JPG, PNG, JPEG)", "jpg", "png", "jpeg"));

		if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			File arquivo = fileChooser.getSelectedFile();
			txtCaminhoImagem.setText(arquivo.getAbsolutePath());
		}
	}

	// Valida os campos e salva a cerveja e a degustação no banco
	private void salvarTudo() {
		try {
			// Campos obrigatórios
			String nomeCerveja = txtNomeCerveja.getText().trim().toUpperCase();
			String estilo = txtEstilo.getText().trim().toUpperCase();
			String local = txtLocal.getText().trim().toUpperCase();

			if (nomeCerveja.isEmpty() || estilo.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Informe pelo menos o Nome e o Estilo da cerveja.", "Aviso", JOptionPane.WARNING_MESSAGE);
				txtNomeCerveja.requestFocus();
				return;
			}

			if (local.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Informe o local da degustação.", "Aviso", JOptionPane.WARNING_MESSAGE);
				txtLocal.requestFocus();
				return;
			}

			LocalDate dataDegustacao = LocalDate.parse(txtData.getText(), FORMATO_DATA);

			// Cerveja
			Cerveja cerveja = new Cerveja();
			cerveja.setNome(nomeCerveja);
			cerveja.setEstilo(estilo);
			cerveja.setFabricante(txtFabricante.getText().trim().toUpperCase());
			cerveja.setPais_origem(txtPaisOrigem.getText().trim().toUpperCase());
			cerveja.setTeor_alcoolico(((Number) spnTeorAlcoolico.getValue()).doubleValue());
			cerveja.setIbu(((Number) spnIbu.getValue()).intValue());
			cerveja.setCaminho_imagem(txtCaminhoImagem.getText().trim());

			// Degustação
			double nota = ((Number) spnNota.getValue()).doubleValue();
			String comentarios = txtComentarios.getText().trim();

			Degustacao degustacao = new Degustacao(usuarioLogado, cerveja, dataDegustacao, local, nota, comentarios);

			// Salva primeiro a cerveja (se o nome já existir, reaproveita) e depois a degustação
			boolean cervejaNova = new CervejaDAO().obterOuCadastrar(cerveja);
			new DegustacaoDAO().adicionar(degustacao);

			String mensagem = cervejaNova
					? "Cerveja e Degustação cadastradas com sucesso!"
					: "Degustação cadastrada! Essa cerveja já existia e foi reaproveitada.";
			JOptionPane.showMessageDialog(this, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
			limparCampos();

		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao salvar no banco:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		} catch (DateTimeParseException ex) {
			JOptionPane.showMessageDialog(this, "Data inválida. Use o formato dd/MM/aaaa.", "Erro", JOptionPane.ERROR_MESSAGE);
			txtData.requestFocus();
		}
	}

	// Volta os campos para o valor inicial
	private void limparCampos() {
		txtNomeCerveja.setText("");
		txtEstilo.setText("");
		txtFabricante.setText("");
		txtPaisOrigem.setText("");
		spnTeorAlcoolico.setValue(5.0);
		spnIbu.setValue(20);
		txtCaminhoImagem.setText("");

		txtData.setText(LocalDate.now().format(FORMATO_DATA));
		txtLocal.setText("");
		spnNota.setValue(5.0);
		txtComentarios.setText("");
	}
}