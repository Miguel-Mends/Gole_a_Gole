package telas;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import dao.UsuarioDAO;
import model.Usuario;
import net.miginfocom.swing.MigLayout;

// Tela de cadastro de usuário (aparece dentro da janela de login).
public class TelaCadastro extends JPanel {

	private static final long serialVersionUID = 1L;

	private TelaLogin telaLogin;

	private JLabel lblTitulo;
	private JLabel lblInsiraSuasCredenciais;
	private JLabel lblNome;
	private JLabel lblEmail;
	private JLabel lblSenha;
	private JLabel lblConfirmarSenha;
	private JTextField txtNome;
	private JTextField txtEmail;
	private JPasswordField txtSenha;
	private JPasswordField txtConfirmarSenha;
	private JButton btnCadastrar;
	private JLabel lblJPossuiLogin;
	private JButton btnLogarse;

	public TelaCadastro(TelaLogin telaLogin) {
		this.telaLogin = telaLogin;
		initComponents();
	}

	// Volta para a tela de login
	public void acaoTelaLogin() {
		if (telaLogin != null) {
			telaLogin.acaoTelaLogin();
		}
	}

	// Valida os dados e cadastra o usuário
	public void acaoCadastrar() {
		String nome = txtNome.getText();
		String email = txtEmail.getText();
		String senha = new String(txtSenha.getPassword());
		String confirmarSenha = new String(txtConfirmarSenha.getPassword());

		try {
			UsuarioDAO dao = new UsuarioDAO();
			String erro = dao.verificarCadastro(nome, email, senha, confirmarSenha);

			if (erro.isEmpty()) {
				dao.adicionar(new Usuario(0, nome.trim(), email.trim(), senha));
				JOptionPane.showMessageDialog(this, "Cadastro realizado com sucesso! Faça login para continuar.");
				acaoTelaLogin();
			} else {
				JOptionPane.showMessageDialog(this, erro);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Erro ao cadastrar: " + ex.getMessage());
		}
	}

	private void initComponents() {
		setLayout(new MigLayout("", "[][grow][]", "[][][][][][][][][][][]"));

		this.lblTitulo = new JLabel("Gole a Gole");
		this.lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
		add(this.lblTitulo, "cell 0 1 3 1,alignx center");

		this.lblInsiraSuasCredenciais = new JLabel("Insira suas credenciais para se cadastrar");
		this.lblInsiraSuasCredenciais.setFont(new Font("Tahoma", Font.PLAIN, 12));
		add(this.lblInsiraSuasCredenciais, "cell 0 2 3 1,alignx center");

		this.lblNome = new JLabel("Nome:");
		this.lblNome.setFont(new Font("Tahoma", Font.PLAIN, 12));
		add(this.lblNome, "cell 0 4,alignx trailing");

		this.txtNome = new JTextField();
		add(this.txtNome, "cell 1 4,growx");
		this.txtNome.setColumns(10);

		this.lblEmail = new JLabel("Email:");
		this.lblEmail.setFont(new Font("Tahoma", Font.PLAIN, 12));
		add(this.lblEmail, "cell 0 5,alignx trailing");

		this.txtEmail = new JTextField();
		this.txtEmail.setColumns(10);
		add(this.txtEmail, "cell 1 5,growx");

		this.lblSenha = new JLabel("Senha:");
		this.lblSenha.setFont(new Font("Tahoma", Font.PLAIN, 12));
		add(this.lblSenha, "cell 0 6,alignx trailing");

		this.txtSenha = new JPasswordField();
		this.txtSenha.setColumns(10);
		add(this.txtSenha, "cell 1 6,growx");

		this.lblConfirmarSenha = new JLabel("Confirmar senha:");
		this.lblConfirmarSenha.setFont(new Font("Tahoma", Font.PLAIN, 12));
		add(this.lblConfirmarSenha, "cell 0 7,alignx trailing");

		this.txtConfirmarSenha = new JPasswordField();
		this.txtConfirmarSenha.setColumns(10);
		add(this.txtConfirmarSenha, "cell 1 7,growx");

		this.btnCadastrar = new JButton("Cadastrar-se");
		this.btnCadastrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				acaoCadastrar();
			}
		});
		add(this.btnCadastrar, "cell 1 8,growx");

		this.lblJPossuiLogin = new JLabel("Já possui login?");
		this.lblJPossuiLogin.setFont(new Font("Tahoma", Font.PLAIN, 12));
		add(this.lblJPossuiLogin, "cell 0 10");

		this.btnLogarse = new JButton("Logar-se");
		this.btnLogarse.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				acaoTelaLogin();
			}
		});
		add(this.btnLogarse, "cell 1 10,growx");
	}
}