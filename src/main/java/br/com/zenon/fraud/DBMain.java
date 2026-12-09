import br.com.zenon.fraud.domain.records.Transaction;
import br.com.zenon.fraud.service.TransactionSQLRepository;

import static java.lang.IO.println;


void main() {

    String costumerOriginName1 = "C1231006815";
    String costumerOriginName2 = "C12345";
    String fileName = "data/PS_20174392719_1491204439457_log.csv";
    Optional<Transaction> transactionFinded;
    TransactionSQLRepository transactionSQLRepository = new TransactionSQLRepository();

    transactionSQLRepository.ReadLines(fileName, 10_000);



    long startListSearchTime = System.nanoTime();
    transactionFinded = transactionSQLRepository.FindTransaction(costumerOriginName1 );
    long finalListSearchTime = System.nanoTime();
    println("Tempo total para pesquisar um registro existente no banco: " + (finalListSearchTime - startListSearchTime));
    println(transactionFinded);

    startListSearchTime = System.nanoTime();
    transactionFinded = transactionSQLRepository.FindTransaction(costumerOriginName2 );
    finalListSearchTime = System.nanoTime();
    println("Tempo total para pesquisar um registro inexistente no banco: " + (finalListSearchTime - startListSearchTime));
    println(transactionFinded);
}


