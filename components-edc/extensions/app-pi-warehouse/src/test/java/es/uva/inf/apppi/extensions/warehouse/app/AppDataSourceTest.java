package es.uva.inf.apppi.extensions.warehouse.app;

import static es.uva.inf.apppi.extensions.warehouse.app.AppDataSourceFactory.APP_PIMD_URL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.eclipse.edc.monitor.logger.LoggerMonitor;
import org.eclipse.edc.spi.monitor.Monitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.eclipse.edc.connector.dataplane.spi.pipeline.StreamFailure.Reason.GENERAL_ERROR;


import es.uva.inf.apppi.extensions.warehouse.https.HttpsDataSourceFactory;
import es.uva.inf.apppi.extensions.warehouse.https.HttpsDataSourceFactoryTest;


/**
 * ADS = AppDataSource
 */
public class AppDataSourceTest {

    public static final String DATA_SOURCE_NAME = "warehouse";

    public static final String DISCORD_HASH = "00006852e356353884f5a4ab213f3739240bb0a526162265f923e2477e2907fd";
    public static final String COM_NICE_MAIN_HASH = "25e56428b9043de8ff3834fad331a8bef6fe6be0aff13782e54fe75b159de6af";
    public static final String ZOOM_HASH = "02a21c0ecbc9b20745ed274471d8a3940f7c1bdb3898662bd821d371be8f119c";


    Monitor monitor;
    HttpsDataSourceFactory factory;

    @BeforeEach
    public void createFactoryAndMonitor()  {
        monitor = new LoggerMonitor();
        factory = HttpsDataSourceFactoryTest.createHttpsFactory(monitor);
    }


    @ParameterizedTest
    @ValueSource(strings = {
        DISCORD_HASH, COM_NICE_MAIN_HASH, ZOOM_HASH
    })
    public void createADSAndExecute(String hash) throws InterruptedException {
        String url = APP_PIMD_URL + hash;
        var ads = new AppDataSource(factory, monitor, url, UUID.randomUUID().toString(), DATA_SOURCE_NAME);
        
        Thread.sleep(2000);
        assertTrue(ads.openPartStream().succeeded());
        ads.close();
    }

    @Test
    public void createADSAndExecuteWithWrongHash() {
        String url = APP_PIMD_URL + "----";
        var ads = new AppDataSource(factory, monitor, url, UUID.randomUUID().toString(), DATA_SOURCE_NAME);
        
        var result = ads.openPartStream();
        assertTrue(result.failed());
        assertEquals(GENERAL_ERROR, result.reason());
        ads.close();
    }

    @Test
    public void callCloseBeforeExection() {
        var ads = new AppDataSource(factory, monitor, null, null, null);
        ads.close();
    }    
    
}
