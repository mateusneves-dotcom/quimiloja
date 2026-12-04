package conectaBD;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ListarVendasView {

    private static final String URL = "jdbc:postgresql://localhost:5432/quimiloja";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";

    public static void consultarVendas() {
        String sql = "SELECT id_venda, data_venda, cliente, produtos, valor_total FROM vw_lista_vendas";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("=== LISTA DE VENDAS ===");

            while (rs.next()) {
                int idVenda = rs.getInt("id_venda");
                Date dataVenda = rs.getDate("data_venda");
                String cliente = rs.getString("cliente");
                String produtos = rs.getString("produtos");
                BigDecimal valorTotal = rs.getBigDecimal("valor_total");

                System.out.printf("ID: %d | Data: %s | Cliente: %s | Produtos: %s | Total: R$ %.2f%n",
                        idVenda, dataVenda, cliente, produtos, valorTotal);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao consultar a view vw_lista_vendas:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        consultarVendas();
    }
}