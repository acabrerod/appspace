package es.uva.inf.apppi.extensions.warehouse;

import org.eclipse.edc.connector.dataplane.http.params.HttpRequestFactory;
import org.eclipse.edc.connector.dataplane.http.spi.HttpRequestParamsProvider;
import org.eclipse.edc.connector.dataplane.spi.pipeline.PipelineService;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;

import dev.failsafe.RetryPolicy;
import es.uva.inf.apppi.extensions.warehouse.app.AppDataSourceFactory;
import es.uva.inf.apppi.extensions.warehouse.appgroup.AppGroupDataSourceFactory;
import es.uva.inf.apppi.extensions.warehouse.https.HttpsClient;
import es.uva.inf.apppi.extensions.warehouse.https.HttpsDataSourceFactory;
import okhttp3.Response;


/**
 * This extension allows the Data Plane to access the App-PIMD API
 * registering 3 DataSourceFactories: HttpsDataSourceFactory,
 * AppDataSourceFactory and AppGroupDataSourceFactory.
 */
public class WarehouseExtension implements ServiceExtension {

    @Inject
    private PipelineService pipelineService;

    @Inject
    private HttpRequestParamsProvider paramsProvider;

    @Override
    public String name() {
        return "APP-PI Warehouse Extension";
    }

    @Override
    public void initialize(ServiceExtensionContext context) {
        Monitor monitor = context.getMonitor();

        RetryPolicy<Response> retryPolicy = RetryPolicy.ofDefaults();
        HttpsClient client = new HttpsClient(retryPolicy, monitor);

        HttpRequestFactory httpRequestFactory = new HttpRequestFactory();
        
        // Add HttpsDataSourceFactory
        HttpsDataSourceFactory httpsSF = new HttpsDataSourceFactory(client, paramsProvider, monitor, httpRequestFactory);
        pipelineService.registerFactory(httpsSF);

        // Add AppDataSourceFactory
        var appDSF = new AppDataSourceFactory(httpsSF, monitor);
        pipelineService.registerFactory(appDSF);

        // Add AppGroupDataSourceFactory
        var appGroupDSF = new AppGroupDataSourceFactory(appDSF, monitor);
        pipelineService.registerFactory(appGroupDSF);
    }


    
    
}
