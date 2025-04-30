package es.uva.inf.apppi.extensions.warehouse.appgroup;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.json.JSONArray;
import org.json.JSONObject;

import org.eclipse.edc.connector.dataplane.spi.pipeline.DataSource;
import org.eclipse.edc.connector.dataplane.spi.pipeline.StreamResult;
import org.eclipse.edc.connector.dataplane.spi.pipeline.StreamFailure;
import org.eclipse.edc.spi.EdcException;
import org.eclipse.edc.spi.monitor.Monitor;

import es.uva.inf.apppi.extensions.warehouse.app.AppDataSource;
import es.uva.inf.apppi.extensions.warehouse.app.AppDataSourceFactory;

/**
 * This class represents a group of apps that are accesible via the
 * App-PIMD API. It collects all of the apps from the group using 
 * a AppDataSourceFactory, and arranges them into a JSONArray.
 */
public class AppGroupDataSource implements DataSource {

    private final AppDataSourceFactory factory;
    private final Monitor monitor;
    private final String category;
    private final String[] hashArray;
    private final String name;
    private final List<AppDataSource> appDataSourceList = new ArrayList<>();

    public AppGroupDataSource(AppDataSourceFactory factory, Monitor monitor, String category, String[] hashArray, String name) {
        this.factory = factory;
        this.monitor = monitor;
        this.category = category;
        this.hashArray = hashArray;
        this.name = name;
    }

    @Override
    public StreamResult<Stream<Part>> openPartStream() {
        JSONArray appGroup = new JSONArray();
        monitor.debug(() -> "Executing Warehouse-AppGroup request: " + category);

        for(int i = 0; i < hashArray.length; i++) {
            AppDataSource app = factory.createSource(hashArray[i], UUID.randomUUID().toString(), name);
            try {
                StreamResult<Stream<Part>> appStreamResult = app.openPartStream();
                if (appStreamResult.failed()) {
                    List<String> failureMessages = new ArrayList<>(appStreamResult.getFailure().getMessages());
                    failureMessages.add("Warehouse-AppGroup request FAILED while fetching App with hash: " + hashArray[i]);
                    return StreamResult.failure(new StreamFailure(failureMessages, StreamFailure.Reason.GENERAL_ERROR));
                }
                InputStream appStream = appStreamResult
                    .getContent()
                    .toList()
                    .get(0)
                    .openStream();
                JSONObject jsonApp = AppDataSource.convertInputStreamToJson(appStream);     
                appGroup.put(jsonApp);
                appDataSourceList.add(app);
            } catch (IOException e) {
                throw new EdcException(e);
            } catch (EdcException e) {
                throw new EdcException(e);
            }            
        }
        InputStream stream = new ByteArrayInputStream(appGroup.toString().getBytes(StandardCharsets.UTF_8));
        return StreamResult.success(Stream.of(new AppGroupPart(name, stream, "application/ld+json")));
    }

    @Override
    public void close() {
        appDataSourceList.forEach(app -> app.close());
    }

    private record AppGroupPart(String name, InputStream content, String mediaType) implements Part {

        @Override
        public long size() {
            return SIZE_UNKNOWN;
        }
    
        @Override
        public InputStream openStream() {
            return content;
        }
    
        @Override
        public String mediaType() {
            return mediaType;
        }
    }
    
}
