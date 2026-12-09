package com.vv.personal.expSim.engine;

import com.vv.personal.expSim.config.BeanStore;
import com.vv.personal.expSim.config.ExpenseSimulatorConfig;
import com.vv.personal.twm.artifactory.generated.expSim.ExpenseSimProto;
import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import java.io.IOException;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * @author Vivek
 * @since 12/06/21
 */
@Slf4j
@ApplicationScoped
public class Orchestrator {
  @Inject public BeanStore beanStore;
  @Inject ExpenseSimulatorConfig expenseSimulatorConfig;

  void onStart(@Observes StartupEvent event) throws IOException {
    log.info("***Application starting up***");

    ExpenseSimProto.TransactionList transactionList =
        beanStore.JsonReadTransactions().builderRead().build();
    ExpenseSimProto.BankMapping bankMapping = beanStore.JsonReadBankMapping().builderRead().build();
    if (!loadUp(transactionList, bankMapping)) {
      log.error("Failed to load-up completely. Exiting now!");
      Quarkus.asyncExit();
      return;
    }
    log.info("Initiating querying of data from twm-bank for bank mappings");
    Map<String, Double> bankBalances = queryBankBalances(bankMapping.getBankToIdMap().values());
    log.info("LoadUp complete!");

    ExpenseSimProto.StatementList statements =
        computeStatements(transactionList, bankMapping.getBankToIdMap(), bankBalances);
    log.debug("Generated Statements =>\n{}", statements);
    log.info("Generated [{}] statements", statements.getStatementsCount());

    ExportToCsv exportToCsv = beanStore.ExportToCsv();
    exportToCsv.setBankCodes(bankMapping.getBankToIdMap().keySet().stream().toList());
    exportToCsv.setStatementList(statements);
    exportToCsv.export();

    log.info("*** Shutting Down! ***");
    Quarkus.asyncExit();
  }

  private boolean loadUp(
      ExpenseSimProto.TransactionList transactionList, ExpenseSimProto.BankMapping bankMapping) {
    return transactionList.getTransactionsCount() > 0 && bankMapping.getBankToIdCount() > 0;
  }

  public ExpenseSimProto.StatementList computeStatements(
      ExpenseSimProto.TransactionList transactionList,
      Map<String, String> bankNameIdMap,
      Map<String, Double> bankIdBalanceMap) {
    Queue<ExpenseSimProto.Transaction> transactions =
        new LinkedList<>(transactionList.getTransactionsList());
    return beanStore
        .CoreEngine()
        .initiateCompute(
            bankNameIdMap,
            bankIdBalanceMap,
            transactions,
            expenseSimulatorConfig.simulatorCsvDelimiter());
  }

  public Map<String, Double> queryBankBalances(Collection<String> bankIdBalances) {
    return bankIdBalances.stream()
        .collect(
            Collectors.toMap(
                bankId -> bankId, bankId -> beanStore.TwmBankReaderService().getBalance(bankId)));
  }
}
