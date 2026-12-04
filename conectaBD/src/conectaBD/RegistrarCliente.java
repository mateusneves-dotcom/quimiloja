package conectaBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class RegistrarCliente {

    private static final String URL = "jdbc:postgresql://localhost:5432/quimiloja";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== CADASTRO DE CLIENTE ===");
        System.out.print("Nome completo: ");
        String nome = scanner.nextLine();

        System.out.print("CPF ou CNPJ (apenas números): ");
        long cpfCnpj = scanner.nextLong();
        scanner.nextLine();

        System.out.print("Telefone: ");
        String telefone = scanner.nextLine();

        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        System.out.print("Endereço: ");
        String endereco = scanner.nextLine();

        Connection conn = null;
        PreparedStatement pstmtVerifica = null;
        PreparedStatement pstmtInsert = null;
        ResultSet rsVerifica = null;

        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            conn.setAutoCommit(false);

            String sqlVerifica = "SELECT cpf_cnpj FROM cliente WHERE cpf_cnpj = ?";
            pstmtVerifica = conn.prepareStatement(sqlVerifica);
            pstmtVerifica.setLong(1, cpfCnpj);
            rsVerifica = pstmtVerifica.executeQuery();

            if (rsVerifica.next()) {
                System.out.println("Erro: Já existe um cliente cadastrado com o CPF/CNPJ " + cpfCnpj + ".");
            } else {
                String sqlInsert = "INSERT INTO cliente (cpf_cnpj, nome, telefone, email, endereco) VALUES (?, ?, ?, ?, ?)";
                pstmtInsert = conn.prepareStatement(sqlInsert);
                pstmtInsert.setLong(1, cpfCnpj);
                pstmtInsert.setString(2, nome);
                pstmtInsert.setString(3, telefone);
                pstmtInsert.setString(4, email);
                pstmtInsert.setString(5, endereco);

                pstmtInsert.executeUpdate();
                conn.commit();
                System.out.println("Cliente cadastrado com sucesso!");
            }

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Erro no banco de dados. Operação desfeita.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            try {
                if (rsVerifica != null) rsVerifica.close();
                if (pstmtVerifica != null) pstmtVerifica.close();
                if (pstmtInsert != null) pstmtInsert.close();
                if (conn != null) conn.close();
                scanner.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}