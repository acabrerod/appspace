resource "helm_release" "keycloak" {
  name      = var.humanReadableName
  namespace = var.namespace

  repository = "https://charts.bitnami.com/bitnami"
  chart      = "keycloak"
  version    = "21.2.0"

  values = [
    file("${path.module}/keycloak-values.yaml")
  ]

  timeout    = 600
}

resource "kubernetes_config_map" "keycloak_realm" {
  metadata {
    name      = "keycloak-realm"
    namespace = var.namespace
  }

  data = {
    "dataspace-realm.json" = file("${path.module}/../../assets/keycloak/dataspace-realm.json")
  }
}
