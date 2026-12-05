package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Usuario;

public class UsuarioDAO {

	private Connection conexao;

	public UsuarioDAO() {
		this.conexao = Conexao.getConexao();
	}

	public void adicionar(Usuario usuario) {
		String sql = "insert into usuario (nome, email, senha) values (?,?,?)";

		try {
			PreparedStatement stmt = this.conexao.prepareStatement(sql);

			stmt.setString(1, usuario.getNome());
			stmt.setString(2, usuario.getEmail());
			stmt.setString(3, usuario.getSenha());

			stmt.execute();
			stmt.close();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	public void remover(Usuario usuario) {
		String sql = "delete from usuario where email = ?";

		try {
			PreparedStatement stmt = this.conexao.prepareStatement(sql);
			stmt.setString(1, usuario.getEmail());
			stmt.execute();
			stmt.close();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	// Retorna o usuário se email e senha conferem; senão retorna null
	public Usuario autenticar(String email, String senha) {
		String sql = "select id, nome, email, senha from usuario where email = ? and senha = ?";

		try (PreparedStatement stmt = this.conexao.prepareStatement(sql)) {
			stmt.setString(1, email.trim());
			stmt.setString(2, senha);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return new Usuario(
							rs.getInt("id"),
							rs.getString("nome"),
							rs.getString("email"),
							rs.getString("senha"));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return null;
	}

	public boolean emailExiste(String email) {
		String sql = "select 1 from usuario where email = ?";

		try (PreparedStatement stmt = this.conexao.prepareStatement(sql)) {
			stmt.setString(1, email.trim());

			try (ResultSet rs = stmt.executeQuery()) {
				return rs.next();
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	// Retorna uma mensagem de erro, ou "" se estiver tudo certo
	public String verificarCadastro(String nome, String email, String senha, String confirmarSenha) {
		if (nome == null || nome.trim().isEmpty()) {
			return "Informe o nome.";
		}
		if (email == null || email.trim().isEmpty()) {
			return "Informe o email.";
		}
		if (!email.contains("@") || !email.contains(".")) {
			return "Email inválido.";
		}
		if (senha == null || senha.length() < 4) {
			return "A senha deve ter pelo menos 4 caracteres.";
		}
		if (!senha.equals(confirmarSenha)) {
			return "As senhas não conferem.";
		}
		if (emailExiste(email)) {
			return "Este email já está cadastrado.";
		}
		return "";
	}
}