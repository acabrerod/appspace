resource "kubernetes_deployment" "connector" {
  metadata {
    name      = "${lower(var.humanReadableName)}-connector"
    namespace = var.namespace
    labels = {
      App = "${lower(var.humanReadableName)}-connector"
    }
  }

  spec {
    replicas = 1
    selector {
      match_labels = {
        App = "${lower(var.humanReadableName)}-connector"
      }
    }

    template {
      metadata {
        labels = {
          App = "${lower(var.humanReadableName)}-connector"
        }
      }

      spec {
        container {
          name              = "connector-${lower(var.humanReadableName)}"
          image             = "inesdata-connector:latest"
          image_pull_policy = "Never"

          env_from {
            config_map_ref {
              name = kubernetes_config_map.connector-config.metadata[0].name
            }
          }

          port {
            container_port = var.ports.web
            name           = "default-port"
          }
          port {
            container_port = var.ports.management
            name           = "management-port"
          }
          port {
            container_port = var.ports.protocol
            name           = "protocol-port"
          }
          port {
            container_port = var.ports.control
            name           = "control-port"
          }
          port {
            container_port = var.ports.catalog
            name           = "catalog-port"
          }
          port {
            container_port = var.ports.shared
            name           = "shared-port"
          }
          port {
            container_port = var.ports.public
            name           = "public-port"
          }

          volume_mount {
            name       = "resources"
            mount_path = "/opt/connector/resources"
          }
        }

        volume {
          name = "resources"
          config_map {
            name = kubernetes_config_map.connector-config.metadata[0].name
          }
        }
      }
    }
  }
}

resource "kubernetes_config_map" "connector-config" {
  metadata {
    name      = "${lower(var.humanReadableName)}-connector-config"
    namespace = var.namespace
  }

  data = {
    # "store.pfx"                                 = filebase64("${path.module}/../../assets/secrets/store.pfx")

    EDC_KEYSTORE                                = "/opt/connector/resources/store.pfx"
    EDC_KEYSTORE_PASSWORD                       = "root"
    # EDC_FS_CONFIG                               = "/opt/connector/resources/connector.properties"

    EDC_PARTICIPANT_ID                          = "connector"
    EDC_DSP_CALLBACK_ADDRESS                    = "http://provider-connector:${var.ports.protocol}/protocol"
    WEB_HTTP_PORT                               = var.ports.web
    WEB_HTTP_PATH                               = "/api"
    WEB_HTTP_MANAGEMENT_PORT                    = var.ports.management
    WEB_HTTP_MANAGEMENT_PATH                    = "/management"
    WEB_HTTP_PROTOCOL_PORT                      = var.ports.protocol
    WEB_HTTP_PROTOCOL_PATH                      = "/protocol"
    EDC_TRANSFER_PROXY_TOKEN_SIGNER_PRIVATEKEY_ALIAS    = "private-key"
    EDC_TRANSFER_PROXY_TOKEN_VERIFIER_PUBLICKEY_ALIAS   = "public-key"
    EDC_WEB_REST_CORS_ENABLED                   = true
    EDC_WEB_REST_CORS_HEADERS                   = "origin, content-type, accept, authorization, x-api-key, content-disposition, chunk-index, total-chunks"
    WEB_HTTP_PUBLIC_PORT                        = var.ports.public
    WEB_HTTP_PUBLIC_PATH                        = "/public"
    WEB_HTTP_CONTROL_PORT                       = var.ports.control
    WEB_HTTP_CONTROL_PATH                       = "/control"
    WEB_HTTP_CATALOG_PORT                       = var.ports.catalog
    WEB_HTTP_CATALOG_PATH                       = "/federatedcatalog"
    EDC_DATAPLANE_API_PUBLIC_BASEURL            = "http://provider-connector:${var.ports.public}/public"
    WEB_HTTP_SHARED_PORT                        = var.ports.shared
    WEB_HTTP_SHARED_PATH                        = "/shared"

    EDC_VAULT_HASHICORP_URL                     = var.vault-url
    EDC_VAULT_HASHICORP_TOKEN                   = "root"

    EDC_DATASOURCE_DEFAULT_URL                  = var.database.url
    EDC_DATASOURCE_DEFAULT_USER                 = var.database.user
    EDC_DATASOURCE_DEFAULT_PASSWORD             = var.database.password
    EDC_DATASOURCE_DEFAULT_POOL_MAXIDLECONNECTIONS  = 10
    EDC_DATASOURCE_DEFAULT_POOL_MAXTOTALCONNECTIONS = 10
    EDC_DATASOURCE_DEFAULT_POOL_MINIDLECONNECTIONS  = 5

    EDC_AWS_ACCESS_KEY                          = "access-key-c1"
    EDC_AWS_SECRET_ACCESS_KEY                   = "secret-key-c1"
    EDC_AWS_ENDPOINT_OVERRIDE                   = "http://minio-c1:9000"
    EDC_AWS_REGION                              = "us-east-1"
    EDC_AWS_BUCKET_NAME                         = "bucket-connector-1"

    EDC_OAUTH_TOKEN_URL                         = "http://appspace-keycloak:8080/realms/dataspace/protocol/openid-connect/token"
    EDC_OAUTH_PROVIDER_AUDIENCE                 = "http://appspace-keycloak:8080/realms/dataspace"
    EDC_OAUTH_ENDPOINT_AUDIENCE                 = "http://appspace-keycloak:8080/realms/dataspace"
    EDC_OAUTH_PROVIDER_JWKS_URL                 = "http://appspace-keycloak:8080/realms/dataspace/protocol/openid-connect/certs"
    EDC_OAUTH_CERTIFICATE_ALIAS                 = "public-key"
    EDC_OAUTH_PRIVATE_KEY_ALIAS                 = "private-key"
    EDC_OAUTH_CLIENT_ID                         = "connector"
    EDC_OAUTH_VALIDATION_NBF_LEEWAY             = 10

    EDC_API_AUTH_OAUTH2_ALLOWEDROLES_1_ROLE     = "connector-admin"
    EDC_API_AUTH_OAUTH2_ALLOWEDROLES_2_ROLE     = "connector-management"
    EDC_API_AUTH_OAUTH2_ALLOWEDROLES_3_ROLE     = "connector-user"

    EDC_CATALOG_CONFIGURATION_PARTICIPANT_1_NAME        = "provider-connector"
    EDC_CATALOG_CONFIGURATION_PARTICIPANT_1_ID          = "provider-connector"
    EDC_CATALOG_CONFIGURATION_PARTICIPANT_1_TARGETURL   = "http://provider-connector:${var.ports.protocol}/protocol"
    EDC_CATALOG_CONFIGURATION_PARTICIPANT_2_NAME        = "consumer-connector"
    EDC_CATALOG_CONFIGURATION_PARTICIPANT_2_ID          = "consumer-connector"
    EDC_CATALOG_CONFIGURATION_PARTICIPANT_2_TARGETURL   = "http://consumer-connector:29194/protocol"
    EDC_CATALOG_REGISTRATION_SERVICE_HOST               = "http://registration-service:59191/api"
    EDC_CATALOG_CACHE_EXECUTION_PERIOD_SECONDS          = 15
    EDC_CATALOG_CACHE_PARTITION_NUM_CRAWLERS            = 2
    EDC_CATALOG_CACHE_EXECUTION_DELAY_SECONDS           = 5
    EDC_PARTICIPANTS_CACHE_EXECUTION_PERIOD_SECONDS     = 1800
    EDC_VOCABULARIES_TASK_EXECUTION_PERIOD_SECONDS      = 1800
    EDC_DATA_PLANE_SELF_UNREGISTRATION                  = true

  }
}
