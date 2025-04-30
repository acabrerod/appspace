package es.uva.inf.apppi.extensions.warehouse.https;

import org.junit.jupiter.api.Test;

import dev.failsafe.RetryPolicy;

import org.junit.jupiter.api.BeforeEach;
import org.eclipse.edc.spi.monitor.Monitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.edc.connector.dataplane.http.params.HttpRequestFactory;
import org.eclipse.edc.connector.dataplane.http.spi.HttpRequestParamsProvider;
import org.eclipse.edc.connector.dataplane.http.params.HttpRequestParamsProviderImpl;
import org.eclipse.edc.monitor.logger.LoggerMonitor;
import okhttp3.Response;


public class HttpsDataSourceFactoryTest {

    HttpsDataSourceFactory factory;

    public static HttpsDataSourceFactory createHttpsFactory (Monitor monitor) {
        RetryPolicy<Response> retryPolicy = RetryPolicy.ofDefaults();
        HttpsClient client = new HttpsClient(retryPolicy, monitor);
        HttpRequestFactory httpRequestFactory = new HttpRequestFactory();
        HttpRequestParamsProvider paramsProvider = new HttpRequestParamsProviderImpl(null, null);
        
        return new HttpsDataSourceFactory(client, paramsProvider, monitor, httpRequestFactory);
    }

    @BeforeEach
    public void createFactory()  {
        Monitor monitor = new LoggerMonitor();
        factory = createHttpsFactory(monitor);
    }

    @Test
    public void supportedType() {
        assertEquals("Warehouse-Https", factory.supportedType());
    }

    @Test
    public void createSource() {
        var source = factory.createSource("https://apkfalcon.infor.uva.es:8080/get/app/package?package=com.whatsapp");

        assertTrue(source.openPartStream().succeeded());
        try {
            source.close();
        } catch (Exception e) {
        }
    }
    
}
