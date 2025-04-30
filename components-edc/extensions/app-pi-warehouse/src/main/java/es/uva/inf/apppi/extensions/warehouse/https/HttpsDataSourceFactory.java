package es.uva.inf.apppi.extensions.warehouse.https;

import org.eclipse.edc.connector.dataplane.http.params.HttpRequestFactory;
import org.eclipse.edc.connector.dataplane.http.pipeline.HttpDataSourceFactory;
import org.eclipse.edc.connector.dataplane.http.spi.HttpDataAddress;
import org.eclipse.edc.connector.dataplane.http.spi.HttpRequestParamsProvider;
import org.eclipse.edc.connector.dataplane.spi.pipeline.DataSource;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.types.domain.transfer.DataFlowStartMessage;
import org.eclipse.edc.spi.types.domain.transfer.FlowType;

import static es.uva.inf.apppi.spi.HttpsDataAddressSchema.HTTPS_DATA_TYPE;

import java.util.UUID;


/**
 * This Factory accepts HTTPS_DATA_TYPE leveraging on HttpDataSourceFactory.
 * It uses HttpsClient to create HttpDataSources that are able to connect with
 * the App-PIMD API.
 */
public class HttpsDataSourceFactory extends HttpDataSourceFactory {

    private static final String DATA_SOURCE_NAME = "warehouse";

    public HttpsDataSourceFactory(HttpsClient client, HttpRequestParamsProvider requestParamsProvider, Monitor monitor, HttpRequestFactory requestFactory) {
        super(client, requestParamsProvider, monitor, requestFactory);
    }

    @Override
    public String supportedType() {
        return HTTPS_DATA_TYPE;
    }

    public DataSource createSource(String url) {
        var sourceDataAddress = HttpDataAddress.Builder.newInstance()
            .type(HTTPS_DATA_TYPE)
            .baseUrl(url)
            .name(DATA_SOURCE_NAME)
            .build();
        var message = DataFlowStartMessage.Builder.newInstance()
            .processId(UUID.randomUUID().toString())
            .sourceDataAddress(sourceDataAddress)
            .flowType(FlowType.PULL)
            .id(UUID.randomUUID().toString())
            .build();
        return super.createSource(message);
    }
}