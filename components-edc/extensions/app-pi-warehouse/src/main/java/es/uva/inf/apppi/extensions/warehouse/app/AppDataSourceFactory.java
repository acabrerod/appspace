package es.uva.inf.apppi.extensions.warehouse.app;

import org.eclipse.edc.connector.dataplane.spi.pipeline.DataSourceFactory;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.result.Result;
import org.eclipse.edc.spi.types.domain.DataAddress;
import org.eclipse.edc.spi.types.domain.transfer.DataFlowStartMessage;
import org.jetbrains.annotations.NotNull;

import es.uva.inf.apppi.extensions.warehouse.https.HttpsDataSourceFactory;

import static es.uva.inf.apppi.spi.AppDataAddressSchema.APP_DATA_TYPE;

/**
 * This class handles Warehouse-App requests, creating AppDataSource.
 */
public class AppDataSourceFactory implements DataSourceFactory {

    private final static String HASH = "hash";
    public final static String APP_PIMD_IP = "apkfalcon.infor.uva.es:8080";
    public final static String APP_PIMD_URL = "https://" + APP_PIMD_IP + "/get/app/hash?hash=";

    private final HttpsDataSourceFactory factory;
    private final Monitor monitor;


    public AppDataSourceFactory(HttpsDataSourceFactory factory, Monitor monitor) {
        this.factory = factory;
        this.monitor = monitor;
    }

    @Override
    public String supportedType() {
        return APP_DATA_TYPE;
    }

    @Override
    public AppDataSource createSource(DataFlowStartMessage request) {
        DataAddress dataAddress = request.getSourceDataAddress();
        String hash = dataAddress.getStringProperty(HASH);
        String id = request.getId();
        String name = dataAddress.getStringProperty("name");
        
        return createSource(hash, id, name);
    }

    public AppDataSource createSource(String hash, String id, String name) {
        String url = APP_PIMD_URL + hash;
        return new AppDataSource(factory, monitor, url, id, name);
    }


    @Override
    public @NotNull Result<Void> validateRequest(DataFlowStartMessage request) {
        if (!request.getSourceDataAddress().hasProperty(HASH)) {
            return Result.failure("Failed to validate AppDataSource: " + HASH + " field is missing");
        }
        return Result.success();
    }
}
