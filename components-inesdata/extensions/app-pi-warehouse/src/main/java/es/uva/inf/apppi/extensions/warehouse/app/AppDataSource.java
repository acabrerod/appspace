package es.uva.inf.apppi.extensions.warehouse.app;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import static java.lang.String.format;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import org.eclipse.edc.connector.dataplane.spi.pipeline.DataSource;
import org.eclipse.edc.connector.dataplane.spi.pipeline.StreamResult;
import org.eclipse.edc.spi.EdcException;
import org.eclipse.edc.spi.monitor.Monitor;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.uva.inf.apppi.extensions.warehouse.https.HttpsDataSourceFactory;

/**
 * This class represents an App that is accesible via the
 * App-PIMD API. The JSON App received is transformed into
 * a JSON-LD using the App-PI Ontology.
 */
public class AppDataSource implements DataSource {

    private final HttpsDataSourceFactory factory;
    private final Monitor monitor;
    private final String url;
    private final String requestId;
    private final String name;
    private final AtomicReference<DataSource> appRef = new AtomicReference<>();

    public AppDataSource(HttpsDataSourceFactory factory, Monitor monitor, String url, String requestId, String name) {
        this.factory = factory;
        this.monitor = monitor;
        this.url = url;
        this.requestId = requestId;
        this.name = name;
    }

    @Override
    public StreamResult<Stream<Part>> openPartStream() {
        monitor.debug(() -> "Executing Warehouse-App request: " + url);
        DataSource app = factory.createSource(url);
        try {
            StreamResult<Stream<Part>> appStreamResult = app.openPartStream();
            if (appStreamResult.failed())
                return StreamResult.error("Warehouse-App request FAILED while fetching: " + url);
            
            InputStream appStream = appStreamResult
                .getContent()
                .toList()
                .get(0)
                .openStream();
            InputStream appJSONLDStream = convertAppToJsonLd(appStream);
            appRef.set(app);
            return StreamResult.success(Stream.of(new AppPart(name, appJSONLDStream, "application/ld+json")));
        } catch (IOException e) {
            throw new EdcException(e);
        } catch (EdcException e) {
            throw new EdcException(e);
        } catch (JSONException e) {
            return StreamResult.error(format("Error while formatting Warehouse-App response for request with id %s", requestId));
        }
    }

    @Override
    public void close() {
        DataSource app = appRef.get();
        if (app != null){
            try {
                app.close();
            } catch (Exception e){
            }
        }
            
    }

    private record AppPart(String name, InputStream content, String mediaType) implements Part {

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


    /**
     * Transforms an App JSON InputStream into a JSON-LD InputStream,
     * for which it adds a @context and @type properties, and renames
     * and removes properties accordingly
     */
    private static InputStream convertAppToJsonLd(InputStream stream) throws IOException {
        JSONObject app = convertInputStreamToJson(stream).getJSONObject("App");
        app.put("@type", "App");

        // ADD CONTEXT
        JSONObject context = new JSONObject();
        context.put("@vocab", "https://w3id.org/appspace/v0.2/");
        app.put("@context", context);

        // PARSE SCORES, USED AND DECLARED PERMISSIONS, AND DECLARED PERMISSION GROUPS
        parseList(app, "Score", "score_list");
        parseList(app, "Permission", "uses_permission_list");
        parseList(app, "Permission", "defines_permission_list");
        parseList(app, "PermissionGroup", "defines_group_list");
        parseList(app, "ExtractionMetadata", "extraction_metadata_list");    

        // RENAME PROPERTIES
        renameJSONKey(app, "version_code", "versionCode");
        renameJSONKey(app, "version_name", "versionName");
        renameJSONKey(app, "min_sdk_version", "minSDKVersion");
        renameJSONKey(app, "target_sdk_version", "targetSDKVersion");
        renameJSONKey(app, "max_sdk_version", "maxSDKVersion");

        renameJSONKey(app, "uses_permission_list", "usesPermission");
        renameJSONKey(app, "defines_permission_list", "appDeclares");
        renameJSONKey(app, "score_list", "hasScore");
        renameJSONKey(app, "extraction_metadata_list", "hasExtractionMetadata");

        return new ByteArrayInputStream(app.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static JSONObject convertInputStreamToJson(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        StringBuilder jsonText = new StringBuilder();
        String line;        
        while ((line = reader.readLine()) != null) {
            jsonText.append(line);
        }
        inputStream.close();
        return new JSONObject(jsonText.toString());
    }

    private static void renameJSONKey(JSONObject json, String key, String renamedKey) {
        if (!json.has(key))
            return;
        Object value = json.get(key);
        json.put(renamedKey, value);
        json.remove(key);
    }

    /**
     * Parses the JSONArray that is located in the listKey property
     * from the json JSONObject.
     */
    private static void parseList(JSONObject json, String entityName, String listKey) {
        if (json.isNull(listKey))
            return;
        JSONArray entities = json.getJSONArray(listKey);

        for (int i = 0; i < entities.length(); i++) {
            JSONObject entity = entities.getJSONObject(i);
            entity.put("@type", entityName);

            JSONObject data = entity.getJSONObject(entityName);
            Iterator<String> keys = data.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                entity.put(key, data.get(key));
            }
            entity.remove(entityName);
            if (entityName.equals("Permission"))
                parsePermissionEntity(entity);
            if (entityName.equals("PermissionGroup"))
                parsePermissionGroupEntity(entity);
            if (entityName.equals("Score"))
                parseScoreEntity(entity);
            if (entityName.equals("ExtractionMetadata"))
                parseExtractionMetadataEntity(entity);
        }
    }

    private static void parsePermissionEntity(JSONObject permission) {
        renameJSONKey(permission, "name", "permissionName");
        renameJSONKey(permission, "protection_level", "protectionLevel");

        permission.remove("declared_group_list");
        permission.remove("rank_list");
    }

    private static void parsePermissionGroupEntity(JSONObject permission) {
        renameJSONKey(permission, "name", "permissionGroupName");
    }

    private static void parseScoreEntity(JSONObject score) {        
        JSONObject scoringSystem = new JSONObject(); 
        scoringSystem.put("@type", "ScoringSystem");
        scoringSystem.put("scoringSystemName", score.get("rank_name"));
        score.put("usesScoringSystem", scoringSystem);

        score.remove("app_hash");
        score.remove("rank_name");
    }

    private static void parseExtractionMetadataEntity(JSONObject extractionMetadata) {
        renameJSONKey(extractionMetadata, "source", "extractionSource");
        renameJSONKey(extractionMetadata, "method", "extractionMethod");
        renameJSONKey(extractionMetadata, "timestamp", "extractionTimestamp");
    }
    
}
