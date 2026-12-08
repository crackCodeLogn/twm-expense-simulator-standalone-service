package com.vv.personal.expSim.remote.connection;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URL;

import static com.vv.personal.expSim.remote.Constants.*;

/**
 * @author Vivek
 * @updated 2026-12-06
 * @since 13/03/21
 */
public class HttpConnector implements UrlConnector {

    private HttpURLConnection httpURLConnection;

    public HttpConnector() {
    }

    @Override
    public void setUrl(String endPoint) throws IOException {
        URL url = new URL("http://" + endPoint);
        httpURLConnection = (HttpURLConnection) url.openConnection();
    }

    @Override
    public void setRequestParameters(String requestMethod, int connectTimeout, int readTimeout)
            throws ProtocolException {
        httpURLConnection.setDoOutput(!requestMethod.equals(REQUEST_GET));

        httpURLConnection.setRequestMethod(requestMethod);
        httpURLConnection.setRequestProperty(
                REQUEST_PROPERTY_CONTENT_TYPE_KEY, REQUEST_PROPERTY_CONTENT_TYPE_PROTO);
        httpURLConnection.setConnectTimeout(connectTimeout);
        httpURLConnection.setReadTimeout(readTimeout);
    }

    @Override
    public OutputStream getRequestStream() throws IOException {
        return httpURLConnection.getOutputStream();
    }

    @Override
    public void connect() throws IOException {
        httpURLConnection.connect();
    }

    @Override
    public InputStream getResponseStream() throws IOException {
        return httpURLConnection.getInputStream();
    }

    @Override
    public void disconnect() {
        if (httpURLConnection != null) {
            httpURLConnection.disconnect();
        }
    }

    @Override
    public URL getConnectionUrl() {
        return httpURLConnection.getURL();
    }

    @Override
    public void setBypassAuthorization(boolean bypassAuthorization) {
    }
}
