#
#  Copyright (c) 2024 Metaform Systems, Inc.
#
#  This program and the accompanying materials are made available under the
#  terms of the Apache License, Version 2.0 which is available at
#  https://www.apache.org/licenses/LICENSE-2.0
#
#  SPDX-License-Identifier: Apache-2.0
#
#  Contributors:
#       Metaform Systems, Inc. - initial API and implementation
#

# provider connector "provider-qna"
module "provider-qna-connector" {
  source            = "../modules/connector"
  humanReadableName = "provider-qna"
  participantId     = var.provider-did
  database = {
    user     = "qna"
    password = "provider-qna"
    url      = "jdbc:postgresql://${module.provider-postgres.database-url}/provider_qna"
  }
  namespace     = kubernetes_namespace.ns.metadata.0.name
  vault-url     = "http://provider-vault:8200"
  sts-token-url = "${module.provider-identityhub.sts-token-url}/token"
  useSVE        = var.useSVE
}

module "provider-identityhub" {
  depends_on        = [module.provider-vault]
  source            = "../modules/identity-hub"
  credentials-dir   = dirname("../assets/credentials/k8s/provider/")
  humanReadableName = "provider-identityhub"
  # must be named "provider-identityhub" until we regenerate DIDs and credentials
  participantId = var.provider-did
  vault-url     = "http://provider-vault:8200"
  service-name  = "provider"
  namespace     = kubernetes_namespace.ns.metadata.0.name

  database = {
    user     = "identity"
    password = "identity"
    url      = "jdbc:postgresql://${module.provider-postgres.database-url}/identity"
  }
  useSVE = var.useSVE
}

module "provider-vault" {
  source            = "../modules/vault"
  humanReadableName = "provider-vault"
  namespace         = kubernetes_namespace.ns.metadata.0.name
}

# Postgres database for the consumer
module "provider-postgres" {
  # depends_on    = [kubernetes_config_map.postgres-initdb-config-cs]
  source        = "../modules/postgres"
  instance-name = "provider"
  init-sql-configs = [
    kubernetes_config_map.postgres-initdb-config-pqna.metadata[0].name,
    kubernetes_config_map.postgres-initdb-config-ih.metadata[0].name,
  ]
  namespace = kubernetes_namespace.ns.metadata.0.name
}

resource "kubernetes_config_map" "postgres-initdb-config-pqna" {
  metadata {
    name      = "provider-qna-initdb-config"
    namespace = kubernetes_namespace.ns.metadata.0.name
  }
  data = {
    "provider-qna-initdb-config.sql" = <<-EOT
        CREATE USER qna WITH ENCRYPTED PASSWORD 'provider-qna' SUPERUSER;
        CREATE DATABASE provider_qna;
        \c provider_qna

      EOT
  }
}

resource "kubernetes_config_map" "postgres-initdb-config-ih" {
  metadata {
    name      = "ih-initdb-config"
    namespace = kubernetes_namespace.ns.metadata.0.name
  }
  data = {
    "ih-initdb-config.sql" = <<-EOT
        CREATE USER identity WITH ENCRYPTED PASSWORD 'identity' SUPERUSER;
        CREATE DATABASE identity;
        \c identity
      EOT
  }
}