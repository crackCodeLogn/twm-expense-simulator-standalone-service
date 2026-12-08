package com.vv.personal.expSim.remote.engine;

import com.google.protobuf.GeneratedMessage;
import com.vv.personal.expSim.remote.connection.UrlConnector;
import lombok.Setter;

import java.io.InputStream;
import java.util.concurrent.*;

/**
 * @author Vivek
 * @updated 2026-12-06
 * @since 13/03/21
 */
public abstract class Interactor implements AutoCloseable {
    private final ExecutorService executor = Executors.newFixedThreadPool(1);
    private final String endpoint;
    private final int requestTimeout;
    private final String requestMethod;
    @Setter
    private UrlConnector urlConnector = null;

    Interactor(
            String host,
            String basePath,
            String endpoint,
            String requestMethod,
            int requestTimeout,
            String... requestParams) {
        this.endpoint = generateApiEndpoint(host, basePath, endpoint, requestParams);
        this.requestTimeout = requestTimeout;
        this.requestMethod = requestMethod;
    }

    public InputStream trigger() throws TimeoutException, ExecutionException {
        return trigger(null);
    }

    public <V extends GeneratedMessage> InputStream trigger(V v)
            throws TimeoutException, ExecutionException {
        try {
            Future<InputStream> diurnalResponse = executor.submit(generateTask(v));
            return diurnalResponse.get(requestTimeout, TimeUnit.SECONDS);
        } catch (InterruptedException | NullPointerException e) {
            e.printStackTrace();
        } catch (TimeoutException | ExecutionException e) {
            throw e;
        }
        return null;
    }

    @Override
    public void close() {
        executor.shutdown();
        if (urlConnector != null) urlConnector.disconnect();
    }

    String getEndpoint() {
        return endpoint;
    }

    private String generateApiEndpoint(
            String host, String basePath, String endpoint, String... requestParams) {
        StringBuilder params = new StringBuilder();

        if (requestParams != null) {
            if (requestParams.length % 2 != 0)
                throw new IllegalArgumentException("Request params must be a pair");

            params.append("?");
            for (int i = 0; i < requestParams.length; i += 2)
                params.append(requestParams[i]).append("=").append(requestParams[i + 1]).append("&");
            params.deleteCharAt(params.length() - 1);
        }

        return String.format("%s%s%s%s", host, basePath, endpoint, params);
    }

    private <V extends GeneratedMessage> Callable<InputStream> generateTask(V v) {
        return () -> {
            if (urlConnector == null) return null;

            urlConnector.setUrl(endpoint);
            // System.out.println("endpoint: "+endpoint);
            urlConnector.setRequestParameters(
                    requestMethod, requestTimeout * 1000, requestTimeout * 1000);
            if (v != null) v.writeTo(urlConnector.getRequestStream());
            urlConnector.connect();

            return urlConnector.getResponseStream();
        };
    }
}
