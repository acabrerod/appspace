module "provider-connector" {
  depends_on    = [
    module.provider-postgres,
    # module.appspace-keycloak,
    kubernetes_job.provider_vault_init
  ]
  source            = "../modules/inesdata-connector"
  humanReadableName = "provider"
  namespace     = kubernetes_namespace.ns.metadata.0.name

  database = {
    user     = "connector"
    password = "connector"
    url      = "jdbc:postgresql://${module.provider-postgres.database-url}/connector"
  }
  vault-url     = "http://provider-vault:8200"
}

module "provider-vault" {
  source            = "../modules/vault"
  humanReadableName = "provider-vault"
  namespace         = kubernetes_namespace.ns.metadata.0.name
}

module "provider-postgres" {
  source        = "../modules/postgres"
  instance-name = "provider"
  init-sql-configs = [
    kubernetes_config_map.postgres-connector-initdb-config.metadata[0].name
  ]
  namespace = kubernetes_namespace.ns.metadata.0.name
}

resource "kubernetes_config_map" "postgres-connector-initdb-config" {
  metadata {
    name      = "connector-initdb-config"
    namespace = kubernetes_namespace.ns.metadata.0.name
  }
  data = {
    "connector-initdb-config.sql" = <<-EOT
        CREATE USER connector WITH ENCRYPTED PASSWORD 'connector' SUPERUSER;
        CREATE DATABASE connector;
        \c connector

      EOT
  }
}