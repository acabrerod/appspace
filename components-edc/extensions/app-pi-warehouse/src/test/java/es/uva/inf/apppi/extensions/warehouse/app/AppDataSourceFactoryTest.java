package es.uva.inf.apppi.extensions.warehouse.app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.junit.jupiter.api.BeforeEach;
import org.eclipse.edc.spi.monitor.Monitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.eclipse.edc.monitor.logger.LoggerMonitor;
import org.eclipse.edc.spi.types.domain.DataAddress;
import org.eclipse.edc.spi.types.domain.transfer.DataFlowStartMessage;
import org.eclipse.edc.spi.types.domain.transfer.FlowType;


import static es.uva.inf.apppi.spi.AppDataAddressSchema.APP_DATA_TYPE;
import es.uva.inf.apppi.extensions.warehouse.https.HttpsDataSourceFactoryTest;


/**
 * ADSF = AppDataSourceFactory
 */
public class AppDataSourceFactoryTest {

    AppDataSourceFactory factory;

    @BeforeEach
    public void createADSF()  {
        Monitor monitor = new LoggerMonitor();
        var httpsFactory = HttpsDataSourceFactoryTest.createHttpsFactory(monitor);
        factory = new AppDataSourceFactory(httpsFactory, monitor);
    }


    public DataFlowStartMessage createDataFlowStartMessage(String hash) {   
        var sourceDataAddress = DataAddress.Builder.newInstance()
            .type(APP_DATA_TYPE)
            .property("hash", hash)
            .property("name", AppDataSourceTest.DATA_SOURCE_NAME)
            .build();
        return DataFlowStartMessage.Builder.newInstance()
            .processId(UUID.randomUUID().toString())
            .sourceDataAddress(sourceDataAddress)
            .flowType(FlowType.PULL)
            .id(UUID.randomUUID().toString())
            .build();
    }


    @Test
    public void supportedType() {
        assertEquals("Warehouse-App", factory.supportedType());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        AppDataSourceTest.DISCORD_HASH, AppDataSourceTest.COM_NICE_MAIN_HASH, AppDataSourceTest.ZOOM_HASH
    })
    public void validateMessageAndExecute(String hash) throws InterruptedException {
        var message = createDataFlowStartMessage(hash);
        assertTrue(factory.validateRequest(message).succeeded());

        Thread.sleep(2000);
        var ads = factory.createSource(message);
        assertTrue(ads.openPartStream().succeeded());
        ads.close();
    }

    @Test
    public void missingHashInMessage() {
        var message = createDataFlowStartMessage(null);
        assertTrue(factory.validateRequest(message).failed());
    }
    
    
}
