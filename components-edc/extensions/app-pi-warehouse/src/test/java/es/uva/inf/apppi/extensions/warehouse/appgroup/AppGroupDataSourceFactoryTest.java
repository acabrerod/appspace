package es.uva.inf.apppi.extensions.warehouse.appgroup;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.eclipse.edc.monitor.logger.LoggerMonitor;
import org.eclipse.edc.spi.types.domain.DataAddress;
import org.eclipse.edc.spi.types.domain.transfer.DataFlowStartMessage;
import org.eclipse.edc.spi.types.domain.transfer.FlowType;


import static es.uva.inf.apppi.spi.AppDataAddressSchema.APP_DATA_TYPE;

import es.uva.inf.apppi.extensions.warehouse.app.AppDataSourceFactory;
import es.uva.inf.apppi.extensions.warehouse.app.AppDataSourceTest;
import es.uva.inf.apppi.extensions.warehouse.https.HttpsDataSourceFactoryTest;


/**
 * AGDSF = AppGroupDataSourceFactory
 */
public class AppGroupDataSourceFactoryTest {

    private final String CATEGORY = "TRIAL";
    private final String HASHES = "25e56428b9043de8ff3834fad331a8bef6fe6be0aff13782e54fe75b159de6af,02a21c0ecbc9b20745ed274471d8a3940f7c1bdb3898662bd821d371be8f119c";

    AppGroupDataSourceFactory factory;

    @BeforeEach
    public void createAGDSF()  {
        var monitor = new LoggerMonitor();
        var httpsFactory = HttpsDataSourceFactoryTest.createHttpsFactory(monitor);
        var adsf = new AppDataSourceFactory(httpsFactory, monitor);
        factory = new AppGroupDataSourceFactory(adsf, monitor);
    }


    public DataFlowStartMessage createDataFlowStartMessage(String category, String hashes) {   
        var sourceDataAddress = DataAddress.Builder.newInstance()
            .type(APP_DATA_TYPE)
            .property("category", category)
            .property("hashes", hashes)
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
        assertEquals("Warehouse-AppGroup", factory.supportedType());
    }

    @Test
    public void validateMessageAndExecute() {        
        var message = createDataFlowStartMessage(CATEGORY, HASHES);    
        assertTrue(factory.validateRequest(message).succeeded());
        var ads = factory.createSource(message);
        assertTrue(ads.openPartStream().succeeded());
        ads.close();
    }

    @Test
    public void missingCategoryInMessage() {
        var message = createDataFlowStartMessage(null, HASHES);
        assertTrue(factory.validateRequest(message).failed());
    }

    @Test
    public void missingHashesInMessage() {
        var message = createDataFlowStartMessage(CATEGORY, null);
        assertTrue(factory.validateRequest(message).failed());
    }
    
}
