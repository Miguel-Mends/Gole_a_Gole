package telas;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import net.miginfocom.swing.MigLayout;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import dao.UsuarioDAO;
import model.Usuario;

public class TelaLogin extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JLabel lblTitulo;
	private JLabel lblSubtitulo;
	private JLabel lblEmail;
	private JLabel lblSenha;
	private JTextField txtEmail;
	private JPasswordField txtSenha;
	private JButton btnEntrar;
	private JButton btnCadastrarse;
	private JLabel lblNoPossuiLogin;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaLogin frame = new TelaLogin();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public void acaoTelaCadastro() {
		setContentPane(new TelaCadastro(this));
		revalidate();
		repaint();
	}

	public void acaoTelaLogin() {
		txtEmail.setText("");
		txtSenha.setText("");
		setContentPane(this.contentPane);
		revalidate();
		repaint();
	}

	public void acaoEntrar() {
		String email = txtEmail.getText();
		String senha = new String(txtSenha.getPassword());

		try {
			UsuarioDAO dao = new UsuarioDAO();
			Usuario usuario = dao.autenticar(email, senha);

			if (usuario == null) {
				JOptionPane.showMessageDialog(this, "Email ou senha incorretos.");
				txtSenha.setText("");
			} else {
				new TelaPrincipal(usuario).setVisible(true);
				dispose();
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Erro ao entrar: " + ex.getMessage());
		}
	}

	public TelaLogin() {

		initComponents();
	}

	private void initComponents() {
		setTitle("Gole a Gole");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		setLocationRelativeTo(null);
		this.contentPane = new JPanel();
		this.contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(this.contentPane);
		this.contentPane.setLayout(new MigLayout("", "[][][grow][][grow]", "[][][][][][][][][][]"));

		this.lblTitulo = new JLabel("Gole a gole");
		this.lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
		this.contentPane.add(this.lblTitulo, "cell 0 1 5 1,alignx center");

		this.lblSubtitulo = new JLabel("Insira suas credenciais para prosseguir");
		this.lblSubtitulo.setFont(new Font("Tahoma", Font.PLAIN, 12));
		this.contentPane.add(this.lblSubtitulo, "cell 0 2 5 1,alignx center");

		this.lblEmail = new JLabel("Email:");
		this.lblEmail.setFont(new Font("Tahoma", Font.PLAIN, 12));
		this.contentPane.add(this.lblEmail, "cell 0 4,alignx trailing");

		this.txtEmail = new JTextField();
		this.txtEmail.setColumns(10);
		this.contentPane.add(this.txtEmail, "cell 1 4 2 1,growx");

		this.lblSenha = new JLabel("Senha:");
		this.lblSenha.setFont(new Font("Tahoma", Font.PLAIN, 12));
		this.contentPane.add(this.lblSenha, "cell 0 5,alignx trailing");

		this.txtSenha = new JPasswordField();
		this.txtSenha.setColumns(10);
		this.contentPane.add(this.txtSenha, "cell 1 5 2 1,growx");

		this.btnEntrar = new JButton("Entrar");
		this.btnEntrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				acaoEntrar();
			}
		});
		this.contentPane.add(this.btnEntrar, "cell 1 6 2 1,growx");
		getRootPane().setDefaultButton(this.btnEntrar);

		this.lblNoPossuiLogin = new JLabel("Não possui login ainda?");
		this.lblNoPossuiLogin.setFont(new Font("Tahoma", Font.PLAIN, 12));
		this.contentPane.add(this.lblNoPossuiLogin, "cell 0 8");

		this.btnCadastrarse = new JButton("Cadastrar-se");
		this.btnCadastrarse.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				acaoTelaCadastro();
			}
		});
		this.contentPane.add(this.btnCadastrarse, "cell 1 8 2 1,growx");
	}

}