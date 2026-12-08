package com.vv.personal.expSim.engine;

import com.vv.personal.expSim.config.BeanStore;
import com.vv.personal.expSim.config.ExpenseSimulatorConfig;
import com.vv.personal.expSim.reader.impl.JsonReadBankMapping;
import com.vv.personal.expSim.reader.impl.JsonReadTransactions;
import com.vv.personal.expSim.remote.service.TwmBankReaderService;
import com.vv.personal.expSim.util.FileUtil;
import com.vv.personal.twm.artifactory.generated.expSim.ExpenseSimProto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

import static com.vv.personal.expSim.constants.Constants.COMMA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Vivek
 * @since 12/06/21
 */
@ExtendWith(MockitoExtension.class)
public class ExportToCsvTest {

    @Mock
    BeanStore beanStore;
    @Mock
    ExpenseSimulatorConfig expenseSimulatorConfig;
    @Mock
    TwmBankReaderService twmBankReaderService;

    @InjectMocks
    Orchestrator orchestrator = new Orchestrator();

    @Test
    public void testExport() throws IOException {
        Mockito.when(beanStore.CoreEngine()).thenReturn(new CoreEngine());
        Mockito.when(expenseSimulatorConfig.simulatorCsvDelimiter()).thenReturn(",");

        JsonReadTransactions readTransactions = new JsonReadTransactions("src/test/resources/transactions.json");
        ExpenseSimProto.TransactionList transactionList = readTransactions.builderRead().build();

        JsonReadBankMapping readBankMapping = new JsonReadBankMapping("src/test/resources/config.bank-mapping.json");
        ExpenseSimProto.BankMapping bankMapping = readBankMapping.builderRead().build();

        Mockito.when(beanStore.TwmBankReaderService()).thenReturn(twmBankReaderService);
        Mockito.when(twmBankReaderService.getBalance("id-b1")).thenReturn(231.0);
        Mockito.when(twmBankReaderService.getBalance("id-b2")).thenReturn(501.0);

        Map<String, Double> bankBalances = orchestrator.queryBankBalances(bankMapping.getBankToIdMap().values());

        ExpenseSimProto.StatementList statementList = orchestrator.computeStatements(transactionList, bankMapping.getBankToIdMap(), bankBalances);

        ExportToCsv exportToCsv = new ExportToCsv("target", "target", COMMA);
        exportToCsv.setBankCodes(bankMapping.getBankToIdMap().keySet().stream().toList());
        exportToCsv.setStatementList(statementList);
        File csv = exportToCsv.export();

        System.out.println(csv.getAbsolutePath());
        System.out.println(csv.getName());
        assertTrue(csv.exists());

        String[] lines = FileUtil.readFile(csv.getAbsolutePath()).split("\n");
        Arrays.stream(lines).forEach(System.out::println);
        assertEquals("20210612,-3880.13,501.00,B1,,4111.13,U,", lines[1]);
        assertEquals("20210615,-3880.13,441.00,B2,,10.0,U,Checking 2", lines[3]);
        csv.delete();
    }
}