package es.uva.inf.apppi.extensions.warehouse.appgroup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.edc.monitor.logger.LoggerMonitor;
import org.eclipse.edc.spi.monitor.Monitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.eclipse.edc.connector.dataplane.spi.pipeline.StreamFailure.Reason.GENERAL_ERROR;


import es.uva.inf.apppi.extensions.warehouse.app.AppDataSourceFactory;
import es.uva.inf.apppi.extensions.warehouse.https.HttpsDataSourceFactoryTest;


/**
 * AGDS = AppGroupDataSource
 */
public class AppGroupDataSourceTest {

    public static final String DATA_SOURCE_NAME = "warehouse";

    Monitor monitor;
    AppDataSourceFactory factory;

    @BeforeEach
    public void createFactoryAndMonitor()  {
        monitor = new LoggerMonitor();
        var httpsFactory = HttpsDataSourceFactoryTest.createHttpsFactory(monitor);
        factory = new AppDataSourceFactory(httpsFactory, monitor);
    }


    @Test
    public void createAGDSAndExecute() {
        String category = "TRIAL";
        String[] hashes = {
            "00006852e356353884f5a4ab213f3739240bb0a526162265f923e2477e2907fd", 
            "25e56428b9043de8ff3834fad331a8bef6fe6be0aff13782e54fe75b159de6af"
        };
        var agds = new AppGroupDataSource(factory, monitor, category, hashes, DATA_SOURCE_NAME);
        
        assertTrue(agds.openPartStream().succeeded());
        agds.close();
    }

    @Test
    public void createADSAndExecuteWithWrongHash() throws InterruptedException {
        String category = "TRIAL";
        String[] hashes = {
            "00006852e356353884f5a4ab213f3739240bb0a526162265f923e2477e2907fd", 
            "-----------------", 
            "02a21c0ecbc9b20745ed274471d8a3940f7c1bdb3898662bd821d371be8f119c"
        };
        var agds = new AppGroupDataSource(factory, monitor, category, hashes, DATA_SOURCE_NAME);
        
        Thread.sleep(2000);
        var result = agds.openPartStream();
        assertTrue(result.failed());
        assertEquals(GENERAL_ERROR, result.reason());
        agds.close();
    }
    
}
