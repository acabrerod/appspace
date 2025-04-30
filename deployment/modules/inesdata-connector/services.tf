resource "kubernetes_service" "connector-service" {
  metadata {
    name      = "${var.humanReadableName}-connector-service"
    namespace = var.namespace
  }
  spec {
    type = "NodePort"
    selector = {
      App = kubernetes_deployment.connector.spec.0.template.0.metadata[0].labels.App
    }
    port {
      name          = "health"
      port          = var.ports.web
      target_port   = var.ports.web
      node_port     = var.ports.web + 11000  # 19191 + 11000 = 30191
    }
    port {
      name          = "management"
      port          = var.ports.management
      target_port   = var.ports.management
      node_port     = var.ports.management + 11000  # 19193 + 11000 = 30193
    }
    port {
      name          = "catalog"
      port          = var.ports.catalog
      target_port   = var.ports.catalog
      node_port     = var.ports.catalog + 11000  # 19195 + 11000 = 30195
    }
    port {
      name          = "protocol"
      port          = var.ports.protocol
      target_port   = var.ports.protocol
      node_port     = var.ports.protocol + 11000  # 19194 + 11000 = 30194
    }
    port {
      name          = "shared"
      port          = var.ports.shared
      target_port   = var.ports.shared
      node_port     = var.ports.shared + 11000  # 19196 + 11000 = 30196
    }
    port {
      name          = "control"
      port          = var.ports.control
      target_port   = var.ports.control
      node_port     = var.ports.control + 11000  # 19192 + 11000 = 30192
    }
    port {
      name          = "public"
      port          = var.ports.public
      target_port   = var.ports.public
      node_port     = var.ports.public + 11000  # 19291 + 11000 = 30291
    }
  }
}