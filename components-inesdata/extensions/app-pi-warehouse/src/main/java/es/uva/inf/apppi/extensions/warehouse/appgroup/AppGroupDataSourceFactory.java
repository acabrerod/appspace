package es.uva.inf.apppi.extensions.warehouse.appgroup;

import static es.uva.inf.apppi.spi.AppGroupDataAddressSchema.APP_GROUP_DATA_TYPE;

import org.eclipse.edc.connector.dataplane.spi.pipeline.DataSourceFactory;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.result.Result;
import org.eclipse.edc.spi.types.domain.DataAddress;
import org.eclipse.edc.spi.types.domain.transfer.DataFlowStartMessage;
import org.jetbrains.annotations.NotNull;

import es.uva.inf.apppi.extensions.warehouse.app.AppDataSourceFactory;

/**
 * This class handles Warehouse-AppGroup requests, creating AppGroupDataSource.
 */
public class AppGroupDataSourceFactory implements DataSourceFactory {

    private final static String CATEGORY = "category";
    private final static String HASHES = "hashes";

    private final AppDataSourceFactory factory;
    private final Monitor monitor;


    public AppGroupDataSourceFactory(AppDataSourceFactory factory, Monitor monitor) {
        this.factory = factory;
        this.monitor = monitor;
    }

    @Override
    public String supportedType() {
        return APP_GROUP_DATA_TYPE;
    }

    @Override
    public AppGroupDataSource createSource(DataFlowStartMessage request) {
        DataAddress dataAddress = request.getSourceDataAddress();
        String category = dataAddress.getStringProperty(CATEGORY);
        String[] hashArray = dataAddress.getStringProperty(HASHES).split(",");
        String name = dataAddress.getStringProperty("name");        
        
        return new AppGroupDataSource(factory, monitor, category, hashArray, name);
    }


    @Override
    public @NotNull Result<Void> validateRequest(DataFlowStartMessage request) {
        if (!request.getSourceDataAddress().hasProperty(CATEGORY)) {
            return Result.failure("Failed to validate AppGroupDataSource: " + CATEGORY + " field is missing");
        }
        if (!request.getSourceDataAddress().hasProperty(HASHES)) {
            return Result.failure("Failed to validate AppGroupDataSource: " + HASHES + " field is missing");
        }
        return Result.success();
    }
}
