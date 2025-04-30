package es.uva.inf.apppi.extensions.warehouse.https;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import org.eclipse.edc.http.client.EdcHttpClientImpl;
import org.eclipse.edc.spi.monitor.Monitor;

import dev.failsafe.RetryPolicy;
import okhttp3.OkHttpClient;
import okhttp3.Response;


/**
 * This class leverages on EdcHttpClientImpl but switches the
 * okhttp3 client for a self-built one that allows HTTPS connections
 * with the App-PIMD API (i.e. warehouse api)
 */
public class HttpsClient extends EdcHttpClientImpl {


    public HttpsClient(RetryPolicy<Response> retryPolicy, Monitor monitor) {
        super(getClient(monitor), retryPolicy, monitor);
    }

    /*
     * Returns the OkHttpClient used for this class. Reads the App-PIMD API
     * certificate.
     */
    private static OkHttpClient getClient(Monitor monitor) {
        try {
            InputStream certInputStream = OkHttpClient.class.getResourceAsStream("/apppi_cert.pem");
            return getClientWithCustomCert(certInputStream);
        } catch (Exception e) { 
            monitor.warning(() -> "Unable to access App-PI certificate"); 
        }
        return new OkHttpClient();
    }


    /**
     * Returns a OkHttpClient that accepts the provided certificate.
     */
    private static OkHttpClient getClientWithCustomCert(InputStream certInputStream) throws Exception {
        // Cargar el certificado desde el InputStream
        CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
        Certificate certificate = certificateFactory.generateCertificate(certInputStream);

        // Crear un KeyStore con el certificado
        KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        keyStore.load(null, null);
        keyStore.setCertificateEntry("custom_cert", certificate);

        // Crear un TrustManager con el KeyStore
        TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trustManagerFactory.init(keyStore);
        TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();

        // Crear un contexto SSL con el TrustManager
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustManagers, new java.security.SecureRandom());

        // Construir el cliente OkHttp con SSL personalizado
        return new OkHttpClient.Builder()
                .sslSocketFactory(sslContext.getSocketFactory(), (X509TrustManager) trustManagers[0])
                .build();
    }

}