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
 
public class TelaCadastroDegustacao extends JPanel {
 
	private static final long serialVersionUID = 1L;
 
	// Campos da Cerveja
	private JTextField txtNomeCerveja;
	private JTextField txtEstilo;
	private JSpinner spnTeorAlcoolico;
	private JSpinner spnIbu;
	private JTextField txtPaisOrigem;
	private JTextField txtFabricante;
	private JTextField txtCaminhoImagem;
 
	// Campos da Degustação
	private JFormattedTextField txtData;
	private JTextField txtLocal;
	private JSpinner spnNota;
	private JTextArea txtComentarios;
 
	// Botões de ação
	private JButton btnSalvar;
	private JButton btnLimpar;
	private JButton btnVoltar;
 
	private TelaPrincipal principal;
	private Usuario usuarioLogado;
 
	public TelaCadastroDegustacao(TelaPrincipal principal) {
		this(principal, null);
	}
 
	/**
	 * @wbp.parser.constructor
	 */
	public TelaCadastroDegustacao(TelaPrincipal principal, Usuario usuarioLogado) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;
		inicializarComponentes();
	}
 
	private void inicializarComponentes() {
		setLayout(new MigLayout("wrap 1, fillx, insets 15", "[grow, fill]", "[]10[]10[grow]15[]"));
 
		// Título Principal
		JLabel lblTitulo = new JLabel("Registrar Nova Degustação");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblTitulo, "alignx center");
 
		// ==========================================
		// SEÇÃO 1: DADOS DA CERVEJA
		// ==========================================
		JPanel pnlCerveja = new JPanel(new MigLayout("wrap 4, fillx, insets 10", "[right][grow, fill]15[right][grow, fill]"));
		pnlCerveja.setBorder(BorderFactory.createTitledBorder("Dados da Cerveja"));
 
		// Linha 1: Nome e Estilo
		pnlCerveja.add(new JLabel("Nome:*"));
		txtNomeCerveja = new JTextField();
		pnlCerveja.add(txtNomeCerveja);
 
		pnlCerveja.add(new JLabel("Estilo:*"));
		txtEstilo = new JTextField();
		pnlCerveja.add(txtEstilo);
 
		// Linha 2: Fabricante e País
		pnlCerveja.add(new JLabel("Fabricante:"));
		txtFabricante = new JTextField();
		pnlCerveja.add(txtFabricante);
 
		pnlCerveja.add(new JLabel("País de Origem:"));
		txtPaisOrigem = new JTextField();
		pnlCerveja.add(txtPaisOrigem);
 
		// Linha 3: Teor Alcoólico e IBU
		pnlCerveja.add(new JLabel("Teor Alcoólico (%):"));
		spnTeorAlcoolico = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 100.0, 0.1));
		pnlCerveja.add(spnTeorAlcoolico);
 
		pnlCerveja.add(new JLabel("IBU:"));
		spnIbu = new JSpinner(new SpinnerNumberModel(20, 0, 1000, 1));
		pnlCerveja.add(spnIbu);
 
		// Linha 4: Imagem
		pnlCerveja.add(new JLabel("Imagem:"));
		txtCaminhoImagem = new JTextField();
		txtCaminhoImagem.setEditable(false);
		pnlCerveja.add(txtCaminhoImagem, "span 2, growx");
		JButton btnImagem = new JButton("Escolher...");
		btnImagem.addActionListener(e -> escolherImagem());
		pnlCerveja.add(btnImagem);
 
		add(pnlCerveja, "growx");
 
		// ==========================================
		// SEÇÃO 2: DADOS DA DEGUSTAÇÃO
		// ==========================================
		JPanel pnlDegustacao = new JPanel(new MigLayout("wrap 4, fillx, insets 10", "[right][grow, fill]15[right][grow, fill]", "[][][grow]"));
		pnlDegustacao.setBorder(BorderFactory.createTitledBorder("Avaliação e Degustação"));
 
		// Linha 1: Data e Nota
		pnlDegustacao.add(new JLabel("Data (dd/MM/aaaa):*"));
		try {
			MaskFormatter maskData = new MaskFormatter("##/##/####");
			maskData.setPlaceholderCharacter('_');
			txtData = new JFormattedTextField(maskData);
		} catch (ParseException e) {
			txtData = new JFormattedTextField();
		}
		txtData.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		pnlDegustacao.add(txtData);
 
		pnlDegustacao.add(new JLabel("Nota (0 a 10):*"));
		spnNota = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 10.0, 0.5));
		pnlDegustacao.add(spnNota);
 
		// Linha 2: Local
		pnlDegustacao.add(new JLabel("Local:*"));
		txtLocal = new JTextField();
		pnlDegustacao.add(txtLocal, "span 3, growx");
 
		// Linha 3: Comentários
		pnlDegustacao.add(new JLabel("Comentários:"), "top");
		txtComentarios = new JTextArea(4, 20);
		txtComentarios.setLineWrap(true);
		txtComentarios.setWrapStyleWord(true);
		JScrollPane scrollComentarios = new JScrollPane(txtComentarios);
		pnlDegustacao.add(scrollComentarios, "span 3, grow");
 
		add(pnlDegustacao, "grow");
 
		// ==========================================
		// BOTÕES DE AÇÃO
		// ==========================================
		JPanel pnlBotoes = new JPanel(new MigLayout("insets 0", "[][grow][][]", "[]"));
		btnVoltar = new JButton("Voltar");
		btnLimpar = new JButton("Limpar Campos");
		btnSalvar = new JButton("Salvar Cerveja e Degustação");
 
		pnlBotoes.add(btnVoltar, "cell 0 0");
		pnlBotoes.add(btnLimpar, "cell 2 0");
		pnlBotoes.add(btnSalvar, "cell 3 0");
		add(pnlBotoes, "growx");
 
		configurarEventos();
	}
 
	private void configurarEventos() {
		btnVoltar.addActionListener(e -> principal.mostrar(new padrao()));
		btnLimpar.addActionListener(e -> limparCampos());
		btnSalvar.addActionListener(e -> salvarTudo());
	}
 
	private void escolherImagem() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setDialogTitle("Selecione a imagem da cerveja");
		fileChooser.setFileFilter(new FileNameExtensionFilter("Imagens (JPG, PNG, JPEG)", "jpg", "png", "jpeg"));
 
		int resultado = fileChooser.showOpenDialog(this);
		if (resultado == JFileChooser.APPROVE_OPTION) {
			File arquivoSelecionado = fileChooser.getSelectedFile();
			txtCaminhoImagem.setText(arquivoSelecionado.getAbsolutePath());
		}
	}
 
	private void salvarTudo() {
		try {
			// 1. Validação dos campos da Cerveja
			String nomeCerveja = txtNomeCerveja.getText().trim().toUpperCase();
			String estilo = txtEstilo.getText().trim().toUpperCase();
 
			if (nomeCerveja.isEmpty() || estilo.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Informe pelo menos o Nome e o Estilo da cerveja.", "Aviso", JOptionPane.WARNING_MESSAGE);
				txtNomeCerveja.requestFocus();
				return;
			}
 
			// 2. Validação dos campos da Degustação
			String local = txtLocal.getText().trim().toUpperCase();
			if (local.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Informe o local da degustação.", "Aviso", JOptionPane.WARNING_MESSAGE);
				txtLocal.requestFocus();
				return;
			}
 
			if (usuarioLogado == null) {
				JOptionPane.showMessageDialog(this, "Nenhum usuário logado. Faça login antes de registrar uma degustação.", "Aviso", JOptionPane.WARNING_MESSAGE);
				return;
			}
 
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			LocalDate dataDegustacao = LocalDate.parse(txtData.getText(), formatter);
 
			// 3. Montando o objeto Cerveja
			Cerveja novaCerveja = new Cerveja();
			novaCerveja.setNome(nomeCerveja);
			novaCerveja.setEstilo(estilo);
			novaCerveja.setFabricante(txtFabricante.getText().trim().toUpperCase());
			novaCerveja.setPais_origem(txtPaisOrigem.getText().trim().toUpperCase());
			novaCerveja.setTeor_alcoolico(((Number) spnTeorAlcoolico.getValue()).doubleValue());
			novaCerveja.setIbu(((Number) spnIbu.getValue()).intValue());
			novaCerveja.setCaminho_imagem(txtCaminhoImagem.getText().trim());
 
			// 4. Montando o objeto Degustação associado à Cerveja criada
			double nota = ((Number) spnNota.getValue()).doubleValue();
			String comentarios = txtComentarios.getText().trim();
 
			Degustacao novaDegustacao = new Degustacao(
				usuarioLogado,
				novaCerveja,
				dataDegustacao,
				local,
				nota,
				comentarios
			);
 
			// 5. Salvando no banco: primeiro a cerveja, depois a degustação.
			// Se já existir uma cerveja com esse nome, ela é reaproveitada (sem duplicar).
			boolean cervejaNova = new CervejaDAO().obterOuCadastrar(novaCerveja);
			new DegustacaoDAO().adicionar(novaDegustacao);
 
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
		} catch (IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Validação", JOptionPane.ERROR_MESSAGE);
		}
	}
 
	private void limparCampos() {
		// Limpa Cerveja
		txtNomeCerveja.setText("");
		txtEstilo.setText("");
		txtFabricante.setText("");
		txtPaisOrigem.setText("");
		spnTeorAlcoolico.setValue(5.0);
		spnIbu.setValue(20);
		txtCaminhoImagem.setText("");
 
		// Limpa Degustação
		txtData.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		txtLocal.setText("");
		spnNota.setValue(5.0);
		txtComentarios.setText("");
	}
}