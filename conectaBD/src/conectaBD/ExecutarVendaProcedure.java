package conectaBD;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ExecutarVendaProcedure {

    private static final String URL = "jdbc:postgresql://localhost:5432/quimiloja";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";

    public static int obterValorTotalVendas(Connection conn) throws SQLException {
        String sqlFuncao = "SELECT fn_valor_total_vendas() AS total";
        try (PreparedStatement pstmt = conn.prepareStatement(sqlFuncao);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== REGISTRO DE VENDA ===");

        System.out.print("CPF ou CNPJ do Cliente (apenas números): ");
        long cpfCnpj = scanner.nextLong();

        System.out.print("ID do Funcionário: ");
        long idFuncionario = scanner.nextLong();

        System.out.print("ID da Loja: ");
        int idLoja = scanner.nextInt();

        System.out.print("ID do Produto: ");
        int idProduto = scanner.nextInt();

        System.out.print("Quantidade: ");
        int quantidade = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Forma de Pagamento: ");
        String formaPagamento = scanner.nextLine();

        String sqlCall = "CALL public.registrar_venda(?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             CallableStatement cstmt = conn.prepareCall(sqlCall)) {

            int valorTotal = obterValorTotalVendas(conn);

            cstmt.setInt(1, idLoja);
            cstmt.setInt(2, idProduto);
            cstmt.setInt(3, quantidade);
            cstmt.setInt(4, valorTotal);
            cstmt.setString(5, formaPagamento);
            cstmt.setLong(6, idFuncionario);
            cstmt.setLong(7, cpfCnpj);

            cstmt.execute();

            System.out.println("Venda registrada e estoque atualizado com sucesso! Valor utilizado: " + valorTotal);

        } catch (SQLException e) {
            System.err.println("Erro ao registrar venda no banco de dados:");
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
