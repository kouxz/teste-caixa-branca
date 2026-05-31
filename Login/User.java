import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Classe responsável pela autenticação básica de usuário.
 * Melhorias aplicadas:
 * - Uso de `PreparedStatement` para evitar SQL Injection.
 * - Fechamento correto de recursos (try-with-resources).
 * - Tratamento de exceções com logging mínimo.
 * - Correção do driver JDBC e da forma de obter a conexão.
 * - Encapsulamento dos campos e getters públicos.
 */
public class User {

    // Campos encapsulados
    private String nome = "";
    private boolean authenticated = false;

    /**
     * Estabelece conexão com o banco de dados.
     * OBS: Evite deixar credenciais hard-coded em produção; prefira
     * variáveis de ambiente ou arquivos de configuração seguros.
     */
    public Connection conectarBD() {
        try {
            // Driver moderno do MySQL (Connector/J)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver não encontrado: " + e.getMessage());
            return null;
        }

        // Recomenda-se carregar `DB_USER` e `DB_PASS` de variáveis de ambiente
        String url = "jdbc:mysql://127.0.0.1:3306/test?useSSL=false&serverTimezone=UTC";
        String user = System.getenv().getOrDefault("DB_USER", "lopes");
        String pass = System.getenv().getOrDefault("DB_PASS", "123");

        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (SQLException e) {
            System.err.println("Falha ao conectar ao banco: " + e.getMessage());
            return null;
        }
    }

    /**
     * Verifica se existe um usuário com o `login` e `senha` fornecidos.
     * Usa consulta parametrizada para evitar injeção de SQL.
     * Retorna `true` se autenticado; caso contrário `false`.
     */
    public boolean verificarUsuario(String login, String senha) {
        // Consulta parametrizada (LIMIT 1 para performance)
        String sql = "SELECT nome FROM usuarios WHERE login = ? AND senha = ? LIMIT 1";

        // Reinicia estado local
        this.authenticated = false;
        this.nome = "";

        // Tenta obter conexão; se falhar, retorna falso
        try (Connection conn = conectarBD()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, login);
                pst.setString(2, senha);

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        this.authenticated = true;
                        this.nome = rs.getString("nome");
                    }
                }
            }
        } catch (SQLException e) {
            // Log simples; em produção, use logger apropriado
            System.err.println("Erro ao verificar usuário: " + e.getMessage());
            this.authenticated = false;
        }

        return this.authenticated;
    }

    // Getters para uso externo
    public String getNome() {
        return nome;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

} // fim da class