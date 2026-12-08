package com.vv.personal.expSim.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithConverter;

/**
 * @author Vivek
 * @since 12/06/21
 */
@ConfigMapping(prefix = "expense-simulator")
public interface ExpenseSimulatorConfig {

    @Deprecated
    String banksFileLocation();

    String transactionsFileLocation();

    String bankMappingFileLocation();

    String simulatorCsvFileLocation();

    String simulatorCsvCopyFileLocation();

    String remoteTwmBankHttpHost();

    int remoteTwmBankHttpPort();

    @WithConverter(DelimiterInConverter.class)
    String simulatorCsvDelimiter();
}