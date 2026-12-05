package dao;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Cerveja;
 
public class CervejaDAO {
 
    private Connection conexao;
 
    public CervejaDAO() {
        this.conexao = Conexao.getConexao();
    }
 
    // CADASTRAR
    public void adicionar(Cerveja cerveja) throws SQLException {
        String sql = "INSERT INTO cerveja (nome, estilo, teor_alcoolico, ibu, pais_origem, fabricante, caminho_imagem) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
 
        // RETURN_GENERATED_KEYS pede ao banco o id gerado pelo AUTO_INCREMENT
        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, cerveja.getNome());
            stmt.setString(2, cerveja.getEstilo());
            stmt.setDouble(3, cerveja.getTeor_alcoolico());
            stmt.setInt(4, (int) cerveja.getIbu());
            stmt.setString(5, cerveja.getPais_origem());
            stmt.setString(6, cerveja.getFabricante());
            stmt.setString(7, cerveja.getCaminho_imagem());
            stmt.executeUpdate();
 
            // Guarda o id gerado no próprio objeto, para a degustação poder usar
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    cerveja.setId(rs.getInt(1));
                }
            }
        }
    }
 
    // ATUALIZAR
    public void atualizar(Cerveja cerveja) throws SQLException {
        String sql = "UPDATE cerveja SET nome = ?, estilo = ?, teor_alcoolico = ?, ibu = ?, "
                   + "pais_origem = ?, fabricante = ?, caminho_imagem = ? WHERE id = ?";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, cerveja.getNome());
            stmt.setString(2, cerveja.getEstilo());
            stmt.setDouble(3, cerveja.getTeor_alcoolico());
            stmt.setInt(4, (int) cerveja.getIbu());
            stmt.setString(5, cerveja.getPais_origem());
            stmt.setString(6, cerveja.getFabricante());
            stmt.setString(7, cerveja.getCaminho_imagem());
            stmt.setInt(8, cerveja.getId());
            stmt.executeUpdate();
        }
    }
 
    // EXCLUIR
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM cerveja WHERE id = ?";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
 
    // LISTAR TODAS AS CERVEJAS
    public List<Cerveja> listarTodas() throws SQLException {
        List<Cerveja> lista = new ArrayList<>();
        String sql = "SELECT id, nome, estilo, teor_alcoolico, ibu, pais_origem, fabricante, caminho_imagem "
                   + "FROM cerveja ORDER BY nome ASC";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(montarCerveja(rs));
            }
        }
        return lista;
    }
 
    // BUSCAR POR ID
    public Cerveja buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, estilo, teor_alcoolico, ibu, pais_origem, fabricante, caminho_imagem "
                   + "FROM cerveja WHERE id = ?";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarCerveja(rs);
                }
            }
        }
        return null;
    }
 
    // BUSCAR POR NOME (ignora maiúsculas/minúsculas e espaços nas pontas)
    public Cerveja buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT id, nome, estilo, teor_alcoolico, ibu, pais_origem, fabricante, caminho_imagem "
                   + "FROM cerveja WHERE UPPER(nome) = UPPER(?) LIMIT 1";
 
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, nome.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarCerveja(rs);
                }
            }
        }
        return null;
    }
 
    // OBTER OU CADASTRAR: evita cerveja duplicada.
    // Se já existe uma cerveja com o mesmo nome, só copia o id dela para o objeto.
    // Se não existe, cadastra (o adicionar já preenche o id gerado).
    // Retorna true se cadastrou uma cerveja nova, false se reaproveitou uma existente.
    public boolean obterOuCadastrar(Cerveja cerveja) throws SQLException {
        Cerveja existente = buscarPorNome(cerveja.getNome());
 
        if (existente != null) {
            cerveja.setId(existente.getId());
            return false;
        }
 
        adicionar(cerveja);
        return true;
    }
 
    // MÉTODO AUXILIAR PARA MAPEAR O RESULTSET NO OBJETO
    private Cerveja montarCerveja(ResultSet rs) throws SQLException {
        Cerveja cerveja = new Cerveja();
        cerveja.setId(rs.getInt("id"));
        cerveja.setNome(rs.getString("nome"));
        cerveja.setEstilo(rs.getString("estilo"));
        cerveja.setTeor_alcoolico(rs.getDouble("teor_alcoolico"));
        cerveja.setIbu(rs.getInt("ibu"));
        cerveja.setPais_origem(rs.getString("pais_origem"));
        cerveja.setFabricante(rs.getString("fabricante"));
        cerveja.setCaminho_imagem(rs.getString("caminho_imagem"));
        return cerveja;
    }
}