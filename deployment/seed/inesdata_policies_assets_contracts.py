import requests
import json
from sys import exit


###################
### DEFINITIONS ###
###################

HOST_IP = "localhost"
MANAGEMENT_PORT = 19193
KEYCLOAK_PORT = 8080

KEYCLOAK_URL = f"http://{HOST_IP}:{KEYCLOAK_PORT}/realms/dataspace/protocol/openid-connect/token"
POLICIES_URL = f"http://{HOST_IP}:{MANAGEMENT_PORT}/management/v3/policydefinitions"
ASSETS_URL   = f"http://{HOST_IP}:{MANAGEMENT_PORT}/management/v3/assets"
CONTRACT_URL = f"http://{HOST_IP}:{MANAGEMENT_PORT}/management/v3/contractdefinitions"

try:
    APPS        = json.load(open("apps.json", "r", encoding = "utf-8"))
    APP_GROUPS  = json.load(open("appgroups.json", "r", encoding = "utf-8"))
except FileNotFoundError:
    APPS        = json.load(open("./01 - codigo/deployment/seed/apps.json", "r", encoding = "utf-8"))
    APP_GROUPS  = json.load(open("./01 - codigo/deployment/seed/appgroups.json", "r", encoding = "utf-8"))


headers = {
    'Content-Type': 'application/json',
    'Accept': '*/*',
    'Accept-Encoding': 'gzip, deflate, br',
    'Connection': 'keep-alive'
}

APP_TYPE = "Warehouse-App"
APP_GROUP_TYPE = "Warehouse-AppGroup"


LOGIN_BODY = {
    "client_id": "dataspace-users",
    "grant_type": "password",
    "username": "user-c1",
    "password": "user-c1"
}
CREATE_POLICY_BODY = {
    "@context": [ "https://w3id.org/edc/connector/management/v0.0.1" ],
    "@type": "PolicyDefinition",
    "@id": "require-membership",
    "policy": {
        "@type": "Set",
        "permission": [ 
            { "action": "use", "constraint": { "leftOperand": "MembershipCredential", "operator": "eq", "rightOperand": "active" } } 
        ]
    }
}
create_asset_body = {
  "@context": {
      "@vocab": "https://w3id.org/edc/v0.0.1/ns/",
      "edc": "https://w3id.org/edc/v0.0.1/ns/",
      "dct": "http://purl.org/dc/terms/",
      "apps": "https://w3id.org/apppi/v0.3/"
  },
  "@id": "-------------",
  "@type": "edc:Asset",
  "properties": { },
  "dataAddress": { }  
}
CREATE_CONTRACT_BODY = {
    "@context": [ "https://w3id.org/edc/connector/management/v0.0.1" ],
    "@id": "general-offer",
    "@type": "ContractDefinition",
    "accessPolicyId": "require-membership",
    "contractPolicyId": "require-membership",
    "assetsSelector": {
        "@type": "Criterion",
        "operandLeft": "https://w3id.org/edc/v0.0.1/ns/id",
        "operator": "in",
        "operandRight": [ f"app.{app['package']}" for app in APPS ] + [ f"app.group.{group['category'].lower()}" for group in APP_GROUPS ]
    }
}





######################
### GET AUTH TOKEN ###
######################
response = requests.post(KEYCLOAK_URL, data = LOGIN_BODY)

if response.status_code == 200:
    headers["Authorization"] = "Bearer " + response.json()["access_token"]
else:
    print(f"Login to keycloak failed. Status code: {response.status_code}. Response: {response.text}")
    exit()




###################
### SEED POLICY ###
###################
response = requests.post(POLICIES_URL, headers = headers, json = CREATE_POLICY_BODY)

print(f"Status Code: {response.status_code}", end = "\t")
if response.status_code == 200:
    print(f"Policy with id {CREATE_POLICY_BODY['@id']} was created successfully")
elif response.status_code == 409:
    print(f"Policy with id {CREATE_POLICY_BODY['@id']} already exists")
else:
    print(f"Response: {response.text}")



###################
### SEED ASSETS ###
###################
def create_asset(body: dict) -> None:
    body["properties"]["version"] = "0.1.0"
    body["properties"]["dct:description"] = body["properties"]["description"] 
    body["properties"]["shortDescription"] = body["properties"]["description"] 
    body["properties"]["assetType"] = body["properties"]["apps:assetCategory"] 
    response = requests.post(ASSETS_URL, json = body, headers = headers)

    print(f"Status Code: {response.status_code}", end = "\t")
    if response.status_code == 200:
        print(f"Asset with id {body['@id']} was created successfully")
    elif response.status_code == 204:
        print(f"Asset with id {body['@id']} was updated successfully")
    elif response.status_code == 409:
        print(f"Asset with id {body['@id']} already exists")
    elif "Content-Type" in response.headers.keys() and response.headers["Content-Type"].find("json") > 0:
        print(json.dumps(response.json(), indent = 2))
    else:
        print(f"Response: {response.text}")


for app in APPS:
    package, name, hash = app["package"], app["name"], app["hash"]

    create_asset_body["@id"] = f"app.{package}"
    create_asset_body["properties"] = {
        "dct:type": { "@id": "https://w3id.org/apppi/v0.3/App" },
        "name": f"{name} Privacy Metadata",
        "description": f"Privacy metadata about the {name} android app",
        "description@es": f"Metadatos de privacidad de la app de android {name}",
        "apps:assetCategory": "INDIVIDUAL_APP",
        "apps:hash": hash,
        "apps:package": package,
        "dct:format": "application/ld+json",
        "http://www.w3.org/ns/dcat#keyword": f"app, {name}, android, privacy, permission"
    }
    create_asset_body["dataAddress"] = {
        "@type": "edc:DataAddress",
        "type": APP_TYPE,
        "hash": hash
    }
    create_asset(create_asset_body)


for group in APP_GROUPS:
    category, categoria, hashes = group["category"], group["categoría"], group["hashes"]

    create_asset_body["@id"] = f"app.group.{category.lower()}"
    create_asset_body["properties"] = {
        "dct:type": { "@id": "https://w3id.org/apppi/v0.3/App", "@container": "@list" },
        "name": f"{category.capitalize()} Apps Privacy Metadata",
        "description": f"Privacy metadata about {category.lower()} android apps",
        "description@es": f"Metadatos de privacidad de aplicaciones de {categoria}",
        "apps:assetCategory": "THEMATIC_GROUP",
        "apps:thematicGroupName": category,
        "dct:format": "application/ld+json",
        "http://www.w3.org/ns/dcat#keyword": f"app, {category.lower()}, android, privacy, permission"
    }
    create_asset_body["dataAddress"] = {
        "@type": "edc:DataAddress",
        "type": APP_GROUP_TYPE,
        "category": category,
        "hashes": hashes
    }
    create_asset(create_asset_body)



#####################
### SEED CONTRACT ###
#####################
response = requests.post(CONTRACT_URL, headers = headers, json = CREATE_CONTRACT_BODY)

print(f"Status Code: {response.status_code}", end = "\t")
if response.status_code == 200:
    print(f"Contract with id {CREATE_CONTRACT_BODY['@id']} was created successfully")
elif response.status_code == 409:
    print(f"Contract with id {CREATE_CONTRACT_BODY['@id']} already exists")
else:
    print(f"Response: {response.text}")