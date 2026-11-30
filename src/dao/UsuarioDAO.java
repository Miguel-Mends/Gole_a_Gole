package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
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
		String sql = "delete from usuario where Email = ?";

		try {
			PreparedStatement stmt = this.conexao.prepareStatement(sql);
			stmt.setString(1, usuario.getEmail());
			stmt.execute();
			stmt.close();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}
}
