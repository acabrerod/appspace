package es.uva.inf.apppi.extensions.warehouse.https;

import org.junit.jupiter.api.Test;

import dev.failsafe.RetryPolicy;

import org.eclipse.edc.spi.monitor.Monitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;

import org.eclipse.edc.monitor.logger.LoggerMonitor;

import okhttp3.Request;
import okhttp3.Response;


public class HtppsClientTest {

    @Test
    public void clientAllowsConnectionWithAPKFalcon() {
        Monitor monitor = new LoggerMonitor();
        RetryPolicy<Response> retryPolicy = RetryPolicy.ofDefaults();
        HttpsClient client = new HttpsClient(retryPolicy, monitor);

        Request request = new Request.Builder()
            .get()
            .url("https://apkfalcon.infor.uva.es:8080/get/app/package?package=com.whatsapp")
            .build();
        try {
            Response response = client.execute(request);
            assertEquals(200, response.code());
        } catch (IOException e) {
            e.printStackTrace();
            fail();
        }        
    }
    
}
