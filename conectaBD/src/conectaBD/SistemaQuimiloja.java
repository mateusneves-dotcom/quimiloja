package conectaBD;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class SistemaQuimiloja {

    private static final String URL = "jdbc:postgresql://localhost:5432/quimiloja";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n==========================================");
            System.out.println("        SISTEMA QUIMILOJA - MENU          ");
            System.out.println("==========================================");
            System.out.println("1 - Testar Conexão com o Banco");
            System.out.println("2 - Cadastrar Novo Cliente");
            System.out.println("3 - Registrar Venda (Procedure)");
            System.out.println("4 - Listar Vendas (View)");
            System.out.println("5 - Deletar Venda (com Estorno de Estoque)");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            if (scanner.hasNextInt()) {
                opcao = scanner.nextInt();
                scanner.nextLine(); // Limpa o buffer
            } else {
                System.out.println("Entrada inválida. Digite um número.");
                scanner.nextLine();
                continue;
            }

            switch (opcao) {
                case 1:
                    testarConexao();
                    break;
                case 2:
                    cadastrarCliente(scanner);
                    break;
                case 3:
                    registrarVenda(scanner);
                    break;
                case 4:
                    listarVendas();
                    break;
                case 5:
                    deletarVenda(scanner);
                    break;
                case 0:
                    System.out.println("Encerrando o sistema...");
                    break;
                default:
                    System.out.println("Opção inválida! Tente novamente.");
            }
        }

        scanner.close();
    }

    // 1. Teste de Conexão
    private static void testarConexao() {
        try (Connection conn = conectar()) {
            if (conn != null) {
                System.out.println("Conexão com o banco 'quimiloja' realizada com sucesso!");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao conectar ao banco: " + e.getMessage());
        }
    }

    // 2. Cadastro de Cliente
    private static void cadastrarCliente(Scanner scanner) {
        System.out.println("\n=== CADASTRO DE CLIENTE ===");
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
        try {
            conn = conectar();
            conn.setAutoCommit(false);

            String sqlVerifica = "SELECT cpf_cnpj FROM cliente WHERE cpf_cnpj = ?";
            try (PreparedStatement pstmtVerifica = conn.prepareStatement(sqlVerifica)) {
                pstmtVerifica.setLong(1, cpfCnpj);
                try (ResultSet rs = pstmtVerifica.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Erro: Já existe um cliente cadastrado com o CPF/CNPJ " + cpfCnpj + ".");
                        return;
                    }
                }
            }

            String sqlInsert = "INSERT INTO cliente (cpf_cnpj, nome, telefone, email, endereco) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert)) {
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
                    System.err.println("Erro no banco de dados. Operação desfeita (rollback).");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            fecharConexao(conn);
        }
    }

    // Auxiliar para obter valor total de vendas
    private static int obterValorTotalVendas(Connection conn) throws SQLException {
        String sqlFuncao = "SELECT fn_valor_total_vendas() AS total";
        try (PreparedStatement pstmt = conn.prepareStatement(sqlFuncao);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    // 3. Registrar Venda via Procedure
    private static void registrarVenda(Scanner scanner) {
        System.out.println("\n=== REGISTRO DE VENDA ===");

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

        try (Connection conn = conectar();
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
        }
    }

    // 4. Listar Vendas pela View
    private static void listarVendas() {
        String sql = "SELECT id_venda, data_venda, cliente, produtos, valor_total FROM vw_lista_vendas";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n=== LISTA DE VENDAS ===");
            boolean encontrou = false;

            while (rs.next()) {
                encontrou = true;
                int idVenda = rs.getInt("id_venda");
                Date dataVenda = rs.getDate("data_venda");
                String cliente = rs.getString("cliente");
                String produtos = rs.getString("produtos");
                BigDecimal valorTotal = rs.getBigDecimal("valor_total");

                System.out.printf("ID: %d | Data: %s | Cliente: %s | Produtos: %s | Total: R$ %.2f%n",
                        idVenda, dataVenda, cliente, produtos, valorTotal);
            }

            if (!encontrou) {
                System.out.println("Nenhuma venda encontrada.");
            }

        } catch (SQLException e) {
            System.err.println("Erro ao consultar a view vw_lista_vendas:");
            e.printStackTrace();
        }
    }

    // 5. Deletar Venda e Estornar Estoque
    private static void deletarVenda(Scanner scanner) {
        System.out.println("\n=== DELETAR VENDA ===");
        System.out.print("ID da Venda a ser excluída: ");
        int idVenda = scanner.nextInt();

        System.out.print("ID da Loja (para estorno do estoque): ");
        int idLoja = scanner.nextInt();
        scanner.nextLine();

        Connection conn = null;
        try {
            conn = conectar();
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
            fecharConexao(conn);
        }
    }

    private static void fecharConexao(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}