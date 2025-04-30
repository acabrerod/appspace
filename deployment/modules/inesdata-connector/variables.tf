#
#  Copyright (c) 2023 Contributors to the Eclipse Foundation
#
#  See the NOTICE file(s) distributed with this work for additional
#  information regarding copyright ownership.
#
#  This program and the accompanying materials are made available under the
#  terms of the Apache License, Version 2.0 which is available at
#  https://www.apache.org/licenses/LICENSE-2.0
#
#  Unless required by applicable law or agreed to in writing, software
#  distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
#  WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
#  License for the specific language governing permissions and limitations
#  under the License.
#
#  SPDX-License-Identifier: Apache-2.0
#

## Normally, you shouldn't need to change any values here. If you do, please be sure to also change them in the seed script (seed-k8s.sh).
## Neglecting to do that will render the connectors and identity hubs inoperable!


variable "humanReadableName" {
  type        = string
  description = "Human readable name of the connector, NOT the BPN!!. Required."
}

variable "namespace" {
  type = string
}

variable "database" {
  type = object({
    url      = string
    user     = string
    password = string
  })
}

variable "vault-url" {
  description = "URL of the Hashicorp Vault"
  type        = string
}

variable "ports" {
  type = object({
    web        = number
    management = number
    protocol   = number
    control    = number
    catalog    = number
    shared     = number
    public     = number
  })
  default = {
    web        = 19191
    management = 19193
    protocol   = 19194
    control    = 19192
    catalog    = 19195
    shared     = 19196
    public     = 19291 
  }
}