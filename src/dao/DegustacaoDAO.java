package dao;
 
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Cerveja;
import model.Degustacao;
import model.Usuario;
 
public class DegustacaoDAO {
 
    private Connection conexao;
 
    public DegustacaoDAO() {
        this.conexao = Conexao.getConexao();
    }
 
    // CADASTRAR 
    public void adicionar(Degustacao degustacao) throws SQLException {
        String sql = "INSERT INTO degustacao (usuario_id, cerveja_id, data_degustacao, local_degustacao, nota, comentarios) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, degustacao.getUsuario().getId());
            stmt.setInt(2, degustacao.getCerveja().getId());
            stmt.setDate(3, Date.valueOf(degustacao.getDataDegustacao()));
            stmt.setString(4, degustacao.getLocalDegustacao());
            stmt.setDouble(5, degustacao.getNota());
            stmt.setString(6, degustacao.getComentarios());
 
            stmt.executeUpdate();
        }
    }
 
    // ATUALIZAR 
    public void atualizar(Degustacao degustacao) throws SQLException {
        String sql = "UPDATE degustacao SET usuario_id = ?, cerveja_id = ?, data_degustacao = ?, "
                   + "local_degustacao = ?, nota = ?, comentarios = ? WHERE id = ?";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, degustacao.getUsuario().getId());
            stmt.setInt(2, degustacao.getCerveja().getId());
            stmt.setDate(3, Date.valueOf(degustacao.getDataDegustacao()));
            stmt.setString(4, degustacao.getLocalDegustacao());
            stmt.setDouble(5, degustacao.getNota());
            stmt.setString(6, degustacao.getComentarios());
            stmt.setInt(7, degustacao.getId());
 
            stmt.executeUpdate();
        }
    }
 
    // EXCLUIR 
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM degustacao WHERE id = ?";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
 
    // LISTAR TODAS AS DEGUSTAÇÕES DE UM USUÁRIO
    public List<Degustacao> listarPorUsuario(int usuarioId) throws SQLException {
        List<Degustacao> lista = new ArrayList<>();
        
        String sql = "SELECT d.id AS deg_id, d.data_degustacao, d.local_degustacao, d.nota, d.comentarios, "
                   + "u.id AS usu_id, u.nome AS usu_nome, "
                   + "c.id AS cerv_id, c.nome AS cerv_nome, c.estilo, c.teor_alcoolico, c.ibu, "
                   + "c.pais_origem, c.fabricante, c.caminho_imagem "
                   + "FROM degustacao d "
                   + "INNER JOIN usuario u ON d.usuario_id = u.id "
                   + "INNER JOIN cerveja c ON d.cerveja_id = c.id "
                   + "WHERE d.usuario_id = ? "
                   + "ORDER BY d.data_degustacao DESC";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, usuarioId);
 
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarDegustacao(rs));
                }
            }
        }
        return lista;
    }
 
    // LISTAR AS DEGUSTAÇÕES DE UM USUÁRIO PARA UMA CERVEJA ESPECÍFICA
    public List<Degustacao> listarPorUsuarioECerveja(int usuarioId, int cervejaId) throws SQLException {
        List<Degustacao> lista = new ArrayList<>();
 
        String sql = "SELECT d.id AS deg_id, d.data_degustacao, d.local_degustacao, d.nota, d.comentarios, "
                   + "u.id AS usu_id, u.nome AS usu_nome, "
                   + "c.id AS cerv_id, c.nome AS cerv_nome, c.estilo, c.teor_alcoolico, c.ibu, "
                   + "c.pais_origem, c.fabricante, c.caminho_imagem "
                   + "FROM degustacao d "
                   + "INNER JOIN usuario u ON d.usuario_id = u.id "
                   + "INNER JOIN cerveja c ON d.cerveja_id = c.id "
                   + "WHERE d.usuario_id = ? AND d.cerveja_id = ? "
                   + "ORDER BY d.data_degustacao DESC";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, usuarioId);
            stmt.setInt(2, cervejaId);
 
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarDegustacao(rs));
                }
            }
        }
        return lista;
    }
 
    // BUSCAR POR ID
    public Degustacao buscarPorId(int id) throws SQLException {
        String sql = "SELECT d.id AS deg_id, d.data_degustacao, d.local_degustacao, d.nota, d.comentarios, "
                   + "u.id AS usu_id, u.nome AS usu_nome, "
                   + "c.id AS cerv_id, c.nome AS cerv_nome, c.estilo, c.teor_alcoolico, c.ibu, "
                   + "c.pais_origem, c.fabricante, c.caminho_imagem "
                   + "FROM degustacao d "
                   + "INNER JOIN usuario u ON d.usuario_id = u.id "
                   + "INNER JOIN cerveja c ON d.cerveja_id = c.id "
                   + "WHERE d.id = ?";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
 
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarDegustacao(rs);
                }
            }
        }
        return null;
    }
 
    // MÉTODO AUXILIAR PARA MAPEAR O RESULTSET NOS OBJETOS
    private Degustacao montarDegustacao(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("usu_id"));
        usuario.setNome(rs.getString("usu_nome"));
 
        Cerveja cerveja = new Cerveja();
        cerveja.setId(rs.getInt("cerv_id"));
        cerveja.setNome(rs.getString("cerv_nome"));
        cerveja.setEstilo(rs.getString("estilo"));
        cerveja.setTeor_alcoolico(rs.getDouble("teor_alcoolico"));
        cerveja.setIbu(rs.getInt("ibu"));
        cerveja.setPais_origem(rs.getString("pais_origem"));
        cerveja.setFabricante(rs.getString("fabricante"));
        cerveja.setCaminho_imagem(rs.getString("caminho_imagem"));
 
        Degustacao degustacao = new Degustacao();
        degustacao.setId(rs.getInt("deg_id"));
        degustacao.setUsuario(usuario);
        degustacao.setCerveja(cerveja);
        degustacao.setDataDegustacao(rs.getDate("data_degustacao").toLocalDate());
        degustacao.setLocalDegustacao(rs.getString("local_degustacao"));
        degustacao.setNota(rs.getDouble("nota"));
        degustacao.setComentarios(rs.getString("comentarios"));
 
        return degustacao;
    }
}
 