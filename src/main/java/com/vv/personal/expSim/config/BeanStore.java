package com.vv.personal.expSim.config;

import com.vv.personal.expSim.engine.CoreEngine;
import com.vv.personal.expSim.engine.ExportToCsv;
import com.vv.personal.expSim.reader.impl.JsonReadBankMapping;
import com.vv.personal.expSim.reader.impl.JsonReadBanks;
import com.vv.personal.expSim.reader.impl.JsonReadTransactions;
import com.vv.personal.expSim.remote.service.TwmBankReaderService;
import jakarta.inject.Inject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Vivek
 * @since 12/06/21
 */
@Configuration
public class BeanStore {

    @Inject
    ExpenseSimulatorConfig expenseSimulatorConfig;

    @Bean
    @Deprecated
    public JsonReadBanks JsonReadBanks() {
        return new JsonReadBanks(expenseSimulatorConfig.banksFileLocation());
    }

    @Bean
    public JsonReadTransactions JsonReadTransactions() {
        return new JsonReadTransactions(expenseSimulatorConfig.transactionsFileLocation());
    }

    @Bean
    public JsonReadBankMapping JsonReadBankMapping() {
        return new JsonReadBankMapping(expenseSimulatorConfig.bankMappingFileLocation());
    }

    @Bean
    public TwmBankReaderService TwmBankReaderService() {
        return new TwmBankReaderService(expenseSimulatorConfig.remoteTwmBankHttpHost(), expenseSimulatorConfig.remoteTwmBankHttpPort());
    }

    @Bean
    public CoreEngine CoreEngine() {
        return new CoreEngine();
    }

    @Bean
    public ExportToCsv ExportToCsv() {
        return new ExportToCsv(expenseSimulatorConfig.simulatorCsvFileLocation(),
                expenseSimulatorConfig.simulatorCsvCopyFileLocation(),
                expenseSimulatorConfig.simulatorCsvDelimiter());
    }
}