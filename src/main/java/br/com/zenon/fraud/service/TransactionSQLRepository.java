package br.com.zenon.fraud.service;

import br.com.zenon.fraud.api.io.ConnectionFactory;
import br.com.zenon.fraud.api.io.TransactionIngestor;
import br.com.zenon.fraud.domain.enums.Type;
import br.com.zenon.fraud.domain.records.Transaction;
import br.com.zenon.fraud.domain.records.TransactionCustomer;

import java.sql.*;
import java.util.*;

import static java.lang.IO.println;


public class TransactionSQLRepository implements TransactionRepository{

    @Override
    public void ReadLines(String fileName, int limit) {
        TransactionIngestor transactionIngestor = new TransactionIngestor(fileName);

        long startListLoadTime = System.nanoTime();
        transactionIngestor.readLines(limit);
        for(Transaction transaction : transactionIngestor.getTransactions()){
            save(transaction);
        }
        long finalListLoadTime = System.nanoTime();
        println("Tempo total para carregar o 10.000 registros no banco: " + (finalListLoadTime - startListLoadTime));
    }


    private Connection getConnection() throws SQLException {
        return ConnectionFactory.getConnection();

    }

    @Override
    public Optional<Transaction> FindTransaction(String costumerOriginName) {
        String sql = """
            
                SELECT 
                t.step,
                t.type,
                t.amount,
                t.is_fraud,
                t.is_flagged_fraud,
                orig.name        AS orig_name,
                orig.old_balance AS orig_old_balance,
                orig.new_balance AS orig_new_balance,
                rec.name         AS rec_name,
                rec.old_balance  AS rec_old_balance,
                rec.new_balance  AS rec_new_balance
            FROM transaction t
            JOIN zenon_bank.transaction_customer orig ON orig.id = t.origin_id
            JOIN zenon_bank.transaction_customer rec  ON rec.id  = t.recipient_id
            WHERE orig.name = ?
            """;

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, costumerOriginName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TransactionCustomer origin = new TransactionCustomer(
                            rs.getString("orig_name"),
                            rs.getBigDecimal("orig_old_balance"),
                            rs.getBigDecimal("orig_new_balance")
                    );

                    TransactionCustomer recipient = new TransactionCustomer(
                            rs.getString("rec_name"),
                            rs.getBigDecimal("rec_old_balance"),
                            rs.getBigDecimal("rec_new_balance")
                    );

                    Transaction transaction = new Transaction(
                            rs.getInt("step"),
                            Type.valueOf(rs.getString("type")),
                            rs.getBigDecimal("amount"),
                            origin,
                            recipient,
                            rs.getBoolean("is_fraud"),
                            rs.getBoolean("is_flagged_fraud")
                    );

                    return Optional.of(transaction);
                }
            }

        } catch (SQLException   e) {
        e.
        printStackTrace();
        }
        return Optional.empty();
    }

        public long salvarCliente(TransactionCustomer customer) {
        String sql = "INSERT INTO transaction_customer (name, old_balance, new_balance) VALUES (?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.name());
            ps.setBigDecimal(2, customer.oldBalance());
            ps.setBigDecimal(3, customer.newBalance());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public void save(Transaction transaction) {

        long originId = salvarCliente(transaction.origin());
        long recipientId = salvarCliente(transaction.recipient());

        String sql = "INSERT INTO transaction (step, type, amount, origin_id, recipient_id, is_fraud, is_flagged_fraud) VALUES (?, ?, ?, ?, ?, ?, ?)";

        // Novamente, chamamos getConnection() aqui
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());
            ps.setLong(4, originId);
            ps.setLong(5, recipientId);
            ps.setBoolean(6, transaction.isFraud());
            ps.setBoolean(7, transaction.isFlaggedFraud());

            ps.executeUpdate();
//            System.out.println("Transação salva com sucesso!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public Optional<Transaction> findByOriginName(String costumerOriginName) {
        return FindTransaction(costumerOriginName);
    }


}
