package com.vv.personal.expSim.remote.connection;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ProtocolException;
import java.net.URL;

/**
 * @author Vivek
 * @since 12/03/21
 */
public interface UrlConnector {

    void setUrl(String endPoint) throws IOException;

    void setRequestParameters(String requestMethod, int connectTimeout, int readTimeout)
            throws ProtocolException;

    OutputStream getRequestStream() throws IOException;

    void connect() throws IOException;

    InputStream getResponseStream() throws IOException;

    void disconnect();

    URL getConnectionUrl();

    void setBypassAuthorization(boolean bypassAuthorization);
}
