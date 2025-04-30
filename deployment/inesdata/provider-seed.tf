resource "kubernetes_job" "provider_vault_init" {
  depends_on = [module.provider-vault]
  metadata {
    name      = "provider-vault-init-job"
    namespace = kubernetes_namespace.ns.metadata.0.name
  }

  spec {
    template {
      metadata {
        name = "provider-vault-init"
      }

      spec {
        restart_policy = "OnFailure"

        container {
          name  = "vault-init"
          image = "hashicorp/vault:1.17.0"

          command = ["sh", "-c", "sleep 15 && sh /vault/resources/init-vault.sh"]

          env {
            name  = "VAULT_ADDR"
            value = "http://provider-vault:8200"
          }

          env {
            name  = "VAULT_TOKEN"
            value = "root"
          }

          volume_mount {
            name       = "resources"
            mount_path = "/vault/resources"
            read_only  = true
          }
        }

        volume {
            name = "resources"
            config_map {
                name = kubernetes_config_map.vault_init.metadata[0].name
            }
        }
      }
    }
  }
}

resource "kubernetes_config_map" "vault_init" {
  metadata {
    name      = "provider-vault-init"
    namespace = kubernetes_namespace.ns.metadata.0.name
  }

  data = {
    "init-vault.sh"    = file("${path.module}/../assets/secrets/init-vault.sh")
    "private-key.json" = file("${path.module}/../assets/secrets/private-key-c1.json")
    "public-key.json"  = file("${path.module}/../assets/secrets/public-key-c1.json")
    "props.props"      = file("${path.module}/../assets/secrets/connector-c1.properties")
  }
}
