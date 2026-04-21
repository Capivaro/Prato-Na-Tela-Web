package com.pratonatela.database;

import com.pratonatela.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Data {
    private static final String URL = "jdbc:mysql://localhost:3306/prato_na_tela?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 
    private static volatile boolean inicializado = false;

    /**
     * Inicializa o banco de dados (cria tabelas e dados iniciais).
     * Deve ser chamado uma vez antes de qualquer operação.
     */
    public static synchronized void init() {
    if (inicializado) return;
    if ("true".equals(System.getProperty("test.mode"))) {
        System.out.println("Test mode: database initialization skipped");
        inicializado = true;
        return;
    }
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            criarTabelas(conn);
            inserirDadosIniciais(conn);
        }
        inicializado = true;
        System.out.println("Database initialized successfully.");
    } catch (Exception e) {
        System.err.println("Database initialization failed: " + e.getMessage());
        e.printStackTrace();
        throw new RuntimeException("Erro ao inicializar banco", e);
    }
}

    private static void criarTabelas(Connection conn) throws SQLException {
        String sqlGostos = "CREATE TABLE IF NOT EXISTS gostos (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(100) NOT NULL UNIQUE, " +
                "especificacoes TEXT, nota DECIMAL(3,1), ativo BOOLEAN DEFAULT TRUE)";
        String sqlTipos = "CREATE TABLE IF NOT EXISTS tipos (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(100) NOT NULL UNIQUE, " +
                "descricao TEXT, nota DECIMAL(3,1), ativo BOOLEAN DEFAULT TRUE)";
        String sqlIngredientes = "CREATE TABLE IF NOT EXISTS ingredientes (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(100) NOT NULL UNIQUE, " +
                "gosto_id INT, desconto DECIMAL(5,2) DEFAULT 0, descricao TEXT, " +
                "preco_medio DECIMAL(10,2) DEFAULT 0, nota DECIMAL(3,1), ativo BOOLEAN DEFAULT TRUE, " +
                "FOREIGN KEY (gosto_id) REFERENCES gostos(id))";
        String sqlReceitas = "CREATE TABLE IF NOT EXISTS receitas (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(100) NOT NULL UNIQUE, " +
                "tipo_id INT, gosto_id INT, descricao TEXT, preco_medio DECIMAL(10,2) DEFAULT 0, " +
                "nota DECIMAL(3,1), ativo BOOLEAN DEFAULT TRUE, selecionada BOOLEAN DEFAULT FALSE, " +
                "FOREIGN KEY (tipo_id) REFERENCES tipos(id), FOREIGN KEY (gosto_id) REFERENCES gostos(id))";
        String sqlReceitaIngrediente = "CREATE TABLE IF NOT EXISTS receita_ingredientes (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, receita_id INT, ingrediente_id INT, " +
                "quantidade VARCHAR(50), observacoes TEXT, " +
                "FOREIGN KEY (receita_id) REFERENCES receitas(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (ingrediente_id) REFERENCES ingredientes(id))";
        String sqlConfig = "CREATE TABLE IF NOT EXISTS config (id INT PRIMARY KEY, saldo DECIMAL(10,2) DEFAULT 0)";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlGostos);
            stmt.execute(sqlTipos);
            stmt.execute(sqlIngredientes);
            stmt.execute(sqlReceitas);
            stmt.execute(sqlReceitaIngrediente);
            stmt.execute(sqlConfig);
        }
    }

    private static void inserirDadosIniciais(Connection conn) {
        try {
            if (!existeRegistro(conn, "gostos")) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO gostos (nome, especificacoes, nota) VALUES (?,?,?)")) {
                    ps.setString(1, "Doce"); ps.setString(2, "Sabores doces"); ps.setDouble(3, 4.5); ps.execute();
                    ps.setString(1, "Salgado"); ps.setString(2, "Sabores salgados"); ps.setDouble(3, 4.0); ps.execute();
                    ps.setString(1, "Azedo"); ps.setString(2, "Sabores cítricos"); ps.setDouble(3, 3.5); ps.execute();
                }
            }
            if (!existeRegistro(conn, "tipos")) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO tipos (nome, descricao, nota) VALUES (?,?,?)")) {
                    ps.setString(1, "Sobremesa"); ps.setString(2, "Pratos doces"); ps.setDouble(3, 4.8); ps.execute();
                    ps.setString(1, "Prato Principal"); ps.setString(2, "Refeição principal"); ps.setDouble(3, 4.5); ps.execute();
                    ps.setString(1, "Entrada"); ps.setString(2, "Antes do principal"); ps.setDouble(3, 4.2); ps.execute();
                }
            }
            if (!existeRegistro(conn, "ingredientes")) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) " +
                        "VALUES (?, (SELECT id FROM gostos WHERE nome=?), ?, ?, ?, ?)")) {
                    ps.setString(1, "Açúcar"); ps.setString(2, "Doce"); ps.setDouble(3, 0); ps.setString(4, "Açúcar refinado"); ps.setDouble(5, 5.99); ps.setDouble(6, 4.5); ps.execute();
                    ps.setString(1, "Sal"); ps.setString(2, "Salgado"); ps.setDouble(3, 0); ps.setString(4, "Sal refinado"); ps.setDouble(5, 2.50); ps.setDouble(6, 4.0); ps.execute();
                    ps.setString(1, "Limão"); ps.setString(2, "Azedo"); ps.setDouble(3, 0); ps.setString(4, "Limão tahiti"); ps.setDouble(5, 3.99); ps.setDouble(6, 4.2); ps.execute();
                }
            }
            if (!existeRegistro(conn, "receitas")) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO receitas (nome, tipo_id, gosto_id, descricao, preco_medio, nota) " +
                        "VALUES (?, (SELECT id FROM tipos WHERE nome=?), (SELECT id FROM gostos WHERE nome=?), ?, ?, ?)")) {
                    ps.setString(1, "Pudim de Leite"); ps.setString(2, "Sobremesa"); ps.setString(3, "Doce"); ps.setString(4, "Pudim com calda de caramelo"); ps.setDouble(5, 25.90); ps.setDouble(6, 5.0); ps.execute();
                    ps.setString(1, "Feijoada"); ps.setString(2, "Prato Principal"); ps.setString(3, "Salgado"); ps.setString(4, "Feijoada completa"); ps.setDouble(5, 45.90); ps.setDouble(6, 4.8); ps.execute();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO receita_ingredientes (receita_id, ingrediente_id, quantidade, observacoes) " +
                        "VALUES ((SELECT id FROM receitas WHERE nome='Pudim de Leite'), (SELECT id FROM ingredientes WHERE nome='Açúcar'), '1 lata', 'Leite condensado')")) {
                    ps.execute();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO receita_ingredientes (receita_id, ingrediente_id, quantidade, observacoes) " +
                        "VALUES ((SELECT id FROM receitas WHERE nome='Feijoada'), (SELECT id FROM ingredientes WHERE nome='Sal'), '2 colheres', 'Sal a gosto')")) {
                    ps.execute();
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO config (id, saldo) VALUES (1, 0) ON DUPLICATE KEY UPDATE saldo=saldo")) {
                ps.execute();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static boolean existeRegistro(Connection conn, String tabela) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tabela)) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * Obtém uma conexão com o banco de dados. O banco deve ter sido inicializado antes.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static List<Gosto> listarGostos() throws SQLException {
        init();
        List<Gosto> list = new ArrayList<>();
        String sql = "SELECT * FROM gostos WHERE ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Gosto(rs.getLong("id"), rs.getString("nome"), rs.getString("especificacoes"),
                        rs.getObject("nota") != null ? rs.getDouble("nota") : null));
            }
        }
        return list;
    }

    public static Gosto buscarGostoPorId(Long id) throws SQLException {
        init();
        String sql = "SELECT * FROM gostos WHERE id = ? AND ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Gosto(rs.getLong("id"), rs.getString("nome"), rs.getString("especificacoes"),
                            rs.getObject("nota") != null ? rs.getDouble("nota") : null);
                }
            }
        }
        return null;
    }

    public static Gosto criarGosto(Gosto gosto) throws SQLException {
        init();
        String sql = "INSERT INTO gostos (nome, especificacoes, nota) VALUES (?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, gosto.getNome());
            ps.setString(2, gosto.getEspecificacoes());
            if (gosto.getNota() != null) ps.setDouble(3, gosto.getNota()); else ps.setNull(3, Types.DECIMAL);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) gosto.setId(rs.getLong(1));
            }
        }
        return gosto;
    }

    public static void atualizarGosto(Long id, Gosto dados) throws SQLException {
        init();
        String sql = "UPDATE gostos SET nome = ?, especificacoes = ?, nota = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dados.getNome());
            ps.setString(2, dados.getEspecificacoes());
            if (dados.getNota() != null) ps.setDouble(3, dados.getNota()); else ps.setNull(3, Types.DECIMAL);
            ps.setLong(4, id);
            ps.executeUpdate();
        }
    }

    public static void excluirGosto(Long id) throws SQLException {
        init();
        String sql = "UPDATE gostos SET ativo = FALSE WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public static boolean isGostoEmUso(Long id) throws SQLException {
        init();
        String sql = "SELECT COUNT(*) FROM ingredientes WHERE gosto_id = ? AND ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public static List<Tipo> listarTipos() throws SQLException {
        init();
        List<Tipo> list = new ArrayList<>();
        String sql = "SELECT * FROM tipos WHERE ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Tipo(rs.getLong("id"), rs.getString("nome"), rs.getString("descricao"),
                        rs.getObject("nota") != null ? rs.getDouble("nota") : null));
            }
        }
        return list;
    }

    public static Tipo buscarTipoPorId(Long id) throws SQLException {
        init();
        String sql = "SELECT * FROM tipos WHERE id = ? AND ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Tipo(rs.getLong("id"), rs.getString("nome"), rs.getString("descricao"),
                            rs.getObject("nota") != null ? rs.getDouble("nota") : null);
                }
            }
        }
        return null;
    }

    public static Tipo criarTipo(Tipo tipo) throws SQLException {
        init();
        String sql = "INSERT INTO tipos (nome, descricao, nota) VALUES (?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tipo.getNome());
            ps.setString(2, tipo.getDescricao());
            if (tipo.getNota() != null) ps.setDouble(3, tipo.getNota()); else ps.setNull(3, Types.DECIMAL);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) tipo.setId(rs.getLong(1));
            }
        }
        return tipo;
    }

    public static void atualizarTipo(Long id, Tipo dados) throws SQLException {
        init();
        String sql = "UPDATE tipos SET nome = ?, descricao = ?, nota = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dados.getNome());
            ps.setString(2, dados.getDescricao());
            if (dados.getNota() != null) ps.setDouble(3, dados.getNota()); else ps.setNull(3, Types.DECIMAL);
            ps.setLong(4, id);
            ps.executeUpdate();
        }
    }

    public static void excluirTipo(Long id) throws SQLException {
        init();
        String sql = "UPDATE tipos SET ativo = FALSE WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public static boolean isTipoEmUso(Long id) throws SQLException {
        init();
        String sql = "SELECT COUNT(*) FROM receitas WHERE tipo_id = ? AND ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public static List<Ingrediente> listarIngredientes() throws SQLException {
        init();
        List<Ingrediente> list = new ArrayList<>();
        String sql = "SELECT i.*, g.nome as gosto_nome FROM ingredientes i LEFT JOIN gostos g ON i.gosto_id = g.id WHERE i.ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Ingrediente ing = new Ingrediente();
                ing.setId(rs.getLong("id"));
                ing.setNome(rs.getString("nome"));
                ing.setDesconto(rs.getDouble("desconto"));
                ing.setDescricao(rs.getString("descricao"));
                ing.setPrecoMedio(rs.getDouble("preco_medio"));
                ing.setNota(rs.getObject("nota") != null ? rs.getDouble("nota") : null);
                Gosto g = new Gosto();
                g.setId(rs.getLong("gosto_id"));
                g.setNome(rs.getString("gosto_nome"));
                ing.setGosto(g);
                list.add(ing);
            }
        }
        return list;
    }

    public static Ingrediente buscarIngredientePorId(Long id) throws SQLException {
        init();
        String sql = "SELECT i.*, g.nome as gosto_nome FROM ingredientes i LEFT JOIN gostos g ON i.gosto_id = g.id WHERE i.id = ? AND i.ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ingrediente ing = new Ingrediente();
                    ing.setId(rs.getLong("id"));
                    ing.setNome(rs.getString("nome"));
                    ing.setDesconto(rs.getDouble("desconto"));
                    ing.setDescricao(rs.getString("descricao"));
                    ing.setPrecoMedio(rs.getDouble("preco_medio"));
                    ing.setNota(rs.getObject("nota") != null ? rs.getDouble("nota") : null);
                    Gosto g = new Gosto();
                    g.setId(rs.getLong("gosto_id"));
                    g.setNome(rs.getString("gosto_nome"));
                    ing.setGosto(g);
                    return ing;
                }
            }
        }
        return null;
    }

    public static Ingrediente criarIngrediente(Ingrediente ing) throws SQLException {
        init();
        String sql = "INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ing.getNome());
            ps.setLong(2, ing.getGosto().getId());
            ps.setDouble(3, ing.getDesconto() != null ? ing.getDesconto() : 0);
            ps.setString(4, ing.getDescricao());
            ps.setDouble(5, ing.getPrecoMedio());
            if (ing.getNota() != null) ps.setDouble(6, ing.getNota()); else ps.setNull(6, Types.DECIMAL);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) ing.setId(rs.getLong(1));
            }
        }
        return ing;
    }

    public static void atualizarIngrediente(Long id, Ingrediente dados) throws SQLException {
        init();
        String sql = "UPDATE ingredientes SET nome = ?, gosto_id = ?, desconto = ?, descricao = ?, preco_medio = ?, nota = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dados.getNome());
            ps.setLong(2, dados.getGosto().getId());
            ps.setDouble(3, dados.getDesconto() != null ? dados.getDesconto() : 0);
            ps.setString(4, dados.getDescricao());
            ps.setDouble(5, dados.getPrecoMedio());
            if (dados.getNota() != null) ps.setDouble(6, dados.getNota()); else ps.setNull(6, Types.DECIMAL);
            ps.setLong(7, id);
            ps.executeUpdate();
        }
    }

    public static void excluirIngrediente(Long id) throws SQLException {
        init();
        String sql = "UPDATE ingredientes SET ativo = FALSE WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public static boolean isIngredienteEmUso(Long id) throws SQLException {
        init();
        String sql = "SELECT COUNT(*) FROM receita_ingredientes WHERE ingrediente_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public static List<Receita> listarReceitas() throws SQLException {
        init();
        return filtrarReceitas(null, null, null, null);
    }

    public static Receita buscarReceitaPorId(Long id) throws SQLException {
        init();
        String sql = "SELECT r.*, t.nome as tipo_nome, g.nome as gosto_nome FROM receitas r " +
                "LEFT JOIN tipos t ON r.tipo_id = t.id LEFT JOIN gostos g ON r.gosto_id = g.id " +
                "WHERE r.id = ? AND r.ativo = TRUE";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Receita r = new Receita();
                    r.setId(rs.getLong("id"));
                    r.setNome(rs.getString("nome"));
                    r.setDescricao(rs.getString("descricao"));
                    r.setPrecoMedio(rs.getDouble("preco_medio"));
                    r.setNota(rs.getObject("nota") != null ? rs.getDouble("nota") : null);
                    r.setSelecionada(rs.getBoolean("selecionada"));
                    Tipo t = new Tipo(); t.setId(rs.getLong("tipo_id")); t.setNome(rs.getString("tipo_nome"));
                    Gosto g = new Gosto(); g.setId(rs.getLong("gosto_id")); g.setNome(rs.getString("gosto_nome"));
                    r.setTipo(t); r.setGosto(g);
                    r.setIngredientes(carregarIngredientesReceita(r.getId()));
                    return r;
                }
            }
        }
        return null;
    }

    private static List<ReceitaIngrediente> carregarIngredientesReceita(Long receitaId) throws SQLException {
        List<ReceitaIngrediente> list = new ArrayList<>();
        String sql = "SELECT ri.*, i.nome as ing_nome FROM receita_ingredientes ri " +
                "JOIN ingredientes i ON ri.ingrediente_id = i.id WHERE ri.receita_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, receitaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReceitaIngrediente ri = new ReceitaIngrediente();
                    ri.setId(rs.getLong("id"));
                    ri.setQuantidade(rs.getString("quantidade"));
                    ri.setObservacoes(rs.getString("observacoes"));
                    Ingrediente i = new Ingrediente();
                    i.setId(rs.getLong("ingrediente_id"));
                    i.setNome(rs.getString("ing_nome"));
                    ri.setIngrediente(i);
                    list.add(ri);
                }
            }
        }
        return list;
    }

    public static List<Receita> filtrarReceitas(Long tipoId, Long gostoId, Double notaMin, Double precoMax) throws SQLException {
        init();
        List<Receita> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, t.nome as tipo_nome, g.nome as gosto_nome FROM receitas r " +
                "LEFT JOIN tipos t ON r.tipo_id = t.id LEFT JOIN gostos g ON r.gosto_id = g.id WHERE r.ativo = TRUE");
        List<Object> params = new ArrayList<>();
        if (tipoId != null) { sql.append(" AND r.tipo_id = ?"); params.add(tipoId); }
        if (gostoId != null) { sql.append(" AND r.gosto_id = ?"); params.add(gostoId); }
        if (notaMin != null) { sql.append(" AND r.nota >= ?"); params.add(notaMin); }
        if (precoMax != null) { sql.append(" AND r.preco_medio <= ?"); params.add(precoMax); }
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i+1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Receita r = new Receita();
                    r.setId(rs.getLong("id"));
                    r.setNome(rs.getString("nome"));
                    r.setDescricao(rs.getString("descricao"));
                    r.setPrecoMedio(rs.getDouble("preco_medio"));
                    r.setNota(rs.getObject("nota") != null ? rs.getDouble("nota") : null);
                    r.setSelecionada(rs.getBoolean("selecionada"));
                    Tipo t = new Tipo(); t.setId(rs.getLong("tipo_id")); t.setNome(rs.getString("tipo_nome"));
                    Gosto g = new Gosto(); g.setId(rs.getLong("gosto_id")); g.setNome(rs.getString("gosto_nome"));
                    r.setTipo(t); r.setGosto(g);
                    r.setIngredientes(carregarIngredientesReceita(r.getId()));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public static Receita criarReceita(Receita receita, List<ReceitaIngrediente> ingredientes) throws SQLException {
        init();
        Connection conn = null;
        PreparedStatement psReceita = null;
        PreparedStatement psIng = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            if (receita.getTipo() == null || buscarTipoPorId(receita.getTipo().getId()) == null) {
                throw new SQLException("Tipo inválido: " + (receita.getTipo() != null ? receita.getTipo().getId() : "null"));
            }
            if (receita.getGosto() == null || buscarGostoPorId(receita.getGosto().getId()) == null) {
                throw new SQLException("Gosto inválido: " + (receita.getGosto() != null ? receita.getGosto().getId() : "null"));
            }

            String sqlReceita = "INSERT INTO receitas (nome, tipo_id, gosto_id, descricao, preco_medio, nota, selecionada) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
            psReceita = conn.prepareStatement(sqlReceita, Statement.RETURN_GENERATED_KEYS);
            psReceita.setString(1, receita.getNome());
            psReceita.setLong(2, receita.getTipo().getId());
            psReceita.setLong(3, receita.getGosto().getId());
            psReceita.setString(4, receita.getDescricao());
            psReceita.setDouble(5, receita.getPrecoMedio());
            if (receita.getNota() != null) psReceita.setDouble(6, receita.getNota()); else psReceita.setNull(6, Types.DECIMAL);
            psReceita.setBoolean(7, receita.getSelecionada() != null ? receita.getSelecionada() : false);
            psReceita.executeUpdate();

            rs = psReceita.getGeneratedKeys();
            if (rs.next()) {
                receita.setId(rs.getLong(1));
            } else {
                throw new SQLException("Falha ao obter ID da receita");
            }

            if (ingredientes != null && !ingredientes.isEmpty()) {
                String sqlIng = "INSERT INTO receita_ingredientes (receita_id, ingrediente_id, quantidade, observacoes) VALUES (?, ?, ?, ?)";
                psIng = conn.prepareStatement(sqlIng);
                for (ReceitaIngrediente ri : ingredientes) {
                    if (ri.getIngrediente() == null || buscarIngredientePorId(ri.getIngrediente().getId()) == null) {
                        throw new SQLException("Ingrediente inválido: " + (ri.getIngrediente() != null ? ri.getIngrediente().getId() : "null"));
                    }
                    psIng.setLong(1, receita.getId());
                    psIng.setLong(2, ri.getIngrediente().getId());
                    psIng.setString(3, ri.getQuantidade());
                    psIng.setString(4, ri.getObservacoes());
                    psIng.executeUpdate();
                }
            }

            conn.commit();
            return receita;

        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            throw e;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (psReceita != null) try { psReceita.close(); } catch (SQLException e) {}
            if (psIng != null) try { psIng.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }

    public static void atualizarReceita(Long id, Receita dados, List<ReceitaIngrediente> ingredientes) throws SQLException {
        init();
        Connection conn = null;
        PreparedStatement psUpdate = null;
        PreparedStatement psDel = null;
        PreparedStatement psIng = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            String sql = "UPDATE receitas SET nome = ?, tipo_id = ?, gosto_id = ?, descricao = ?, preco_medio = ?, nota = ?, selecionada = ? WHERE id = ?";
            psUpdate = conn.prepareStatement(sql);
            psUpdate.setString(1, dados.getNome());
            psUpdate.setLong(2, dados.getTipo().getId());
            psUpdate.setLong(3, dados.getGosto().getId());
            psUpdate.setString(4, dados.getDescricao());
            psUpdate.setDouble(5, dados.getPrecoMedio());
            if (dados.getNota() != null) psUpdate.setDouble(6, dados.getNota()); else psUpdate.setNull(6, Types.DECIMAL);
            psUpdate.setBoolean(7, dados.getSelecionada() != null ? dados.getSelecionada() : false);
            psUpdate.setLong(8, id);
            psUpdate.executeUpdate();

            psDel = conn.prepareStatement("DELETE FROM receita_ingredientes WHERE receita_id = ?");
            psDel.setLong(1, id);
            psDel.executeUpdate();

            if (ingredientes != null && !ingredientes.isEmpty()) {
                String sqlIng = "INSERT INTO receita_ingredientes (receita_id, ingrediente_id, quantidade, observacoes) VALUES (?, ?, ?, ?)";
                psIng = conn.prepareStatement(sqlIng);
                for (ReceitaIngrediente ri : ingredientes) {
                    if (ri.getIngrediente() == null || buscarIngredientePorId(ri.getIngrediente().getId()) == null) {
                        throw new SQLException("Ingrediente inválido: " + (ri.getIngrediente() != null ? ri.getIngrediente().getId() : "null"));
                    }
                    psIng.setLong(1, id);
                    psIng.setLong(2, ri.getIngrediente().getId());
                    psIng.setString(3, ri.getQuantidade());
                    psIng.setString(4, ri.getObservacoes());
                    psIng.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            throw e;
        } finally {
            if (psUpdate != null) try { psUpdate.close(); } catch (SQLException e) {}
            if (psDel != null) try { psDel.close(); } catch (SQLException e) {}
            if (psIng != null) try { psIng.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }

    public static void excluirReceita(Long id) throws SQLException {
        init();
        String sql = "UPDATE receitas SET ativo = FALSE WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public static void selecionarReceita(Long id, boolean selecionada) throws SQLException {
        init();
        String sql = "UPDATE receitas SET selecionada = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, selecionada);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public static double getSaldo() throws SQLException {
        init();
        String sql = "SELECT saldo FROM config WHERE id = 1";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble("saldo") : 0.0;
        }
    }

    public static void setSaldo(double saldo) throws SQLException {
        init();
        String sql = "UPDATE config SET saldo = ? WHERE id = 1";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, saldo);
            ps.executeUpdate();
        }
    }
}