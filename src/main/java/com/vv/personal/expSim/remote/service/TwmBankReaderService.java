package com.vv.personal.expSim.remote.service;

import com.vv.personal.expSim.remote.connection.HttpConnector;
import com.vv.personal.expSim.remote.connection.UrlConnector;
import com.vv.personal.expSim.remote.engine.GetInteractor;
import com.vv.personal.twm.artifactory.generated.bank.BankProto;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Slf4j
public class TwmBankReaderService {

    private final String hostPort;

    public TwmBankReaderService(String host, int port) {
        this.hostPort = String.format("%s:%d", host, port);
    }

    public Double getBalance(String bankId) {
        UrlConnector urlConnector = new HttpConnector();
        try (GetInteractor interactor = new GetInteractor(hostPort, "/banking/bank-account/crdb", "/bank-account/" + bankId + "/balance", 30)) {
            interactor.setUrlConnector(urlConnector);
            InputStream response = interactor.trigger();

            // convert the response to object
            BankProto.BankAccount bankAccount = BankProto.BankAccount.newBuilder().mergeFrom(response).build();
            log.info("{} bal: {}", bankId, bankAccount.getBalance());
            return bankAccount.getBalance();
        } catch (ExecutionException | TimeoutException | IOException e) {
            log.error("Failed to get balance for {}", bankId, e);
            throw new RuntimeException("Failed to get balance for " + bankId);
        }
    }
}
