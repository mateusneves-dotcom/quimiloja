package conectaBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class DeletarVenda {

    private static final String URL = "jdbc:postgresql://localhost:5432/quimiloja";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== DELETAR VENDA ===");
        System.out.print("ID da Venda a ser excluída: ");
        int idVenda = scanner.nextInt();

        System.out.print("ID da Loja (para estorno do estoque): ");
        int idLoja = scanner.nextInt();

        Connection conn = null;

        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            conn.setAutoCommit(false);

            String sqlVerifica = "SELECT id_venda FROM venda WHERE id_venda = ?";
            try (PreparedStatement pstmtVerifica = conn.prepareStatement(sqlVerifica)) {
                pstmtVerifica.setInt(1, idVenda);
                try (ResultSet rs = pstmtVerifica.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Venda com ID " + idVenda + " não encontrada.");
                        return;
                    }
                }
            }

            String sqlBuscaItens = "SELECT id_produto, quantidade FROM item_venda WHERE id_venda = ?";
            String sqlEstornaEstoque = "UPDATE loja_estoque SET quantidade_estoque = quantidade_estoque + ? WHERE id_loja = ? AND id_produto = ?";

            try (PreparedStatement pstmtItens = conn.prepareStatement(sqlBuscaItens);
                 PreparedStatement pstmtEstoque = conn.prepareStatement(sqlEstornaEstoque)) {

                pstmtItens.setInt(1, idVenda);
                try (ResultSet rsItens = pstmtItens.executeQuery()) {
                    while (rsItens.next()) {
                        int idProduto = rsItens.getInt("id_produto");
                        int quantidade = rsItens.getInt("quantidade");

                        pstmtEstoque.setInt(1, quantidade);
                        pstmtEstoque.setInt(2, idLoja);
                        pstmtEstoque.setInt(3, idProduto);
                        pstmtEstoque.executeUpdate();
                    }
                }
            }

            String sqlDeletaItens = "DELETE FROM item_venda WHERE id_venda = ?";
            try (PreparedStatement pstmtDeletaItens = conn.prepareStatement(sqlDeletaItens)) {
                pstmtDeletaItens.setInt(1, idVenda);
                pstmtDeletaItens.executeUpdate();
            }

            String sqlDeletaVenda = "DELETE FROM venda WHERE id_venda = ?";
            try (PreparedStatement pstmtDeletaVenda = conn.prepareStatement(sqlDeletaVenda)) {
                pstmtDeletaVenda.setInt(1, idVenda);
                pstmtDeletaVenda.executeUpdate();
            }

            conn.commit();
            System.out.println("Venda ID " + idVenda + " deletada e estoque estornado com sucesso!");

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("Erro ao deletar venda. Operação desfeita (rollback).");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) conn.close();
                scanner.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}