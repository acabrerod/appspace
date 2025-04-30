# Based on the script "seed-k8s.sh" from EDC MVD

import requests


###################
### DEFINITIONS ###
###################


API_KEY = "c3VwZXItdXNlcg==.c3VwZXItc2VjcmV0LWtleQo="

CONSUMER_CONTROLPLANE_SERVICE_URL = "http://consumer-controlplane:8082"
CONSUMER_IDENTITYHUB_URL = "http://consumer-identityhub:7082"

PROVIDER_CONTROLPLANE_SERVICE_URL = "http://provider-qna-controlplane:8082"
PROVIDER_IDENTITYHUB_URL = "http://provider-identityhub:7082"


HOST_IP = "192.168.68.120"
CONSUMER_URL = f"http://{HOST_IP}/consumer/cs/api/identity/v1alpha/participants/"
PROVIDER_URL = f"http://{HOST_IP}/provider/cs/api/identity/v1alpha/participants/"


# CONSUMER PARTICIPANT IDENTITY CONTEXT
DATA_CONSUMER = {
    "roles": [],
    "serviceEndpoints": [
        {
            "type": "CredentialService",
            "serviceEndpoint": f"{CONSUMER_IDENTITYHUB_URL}/api/credentials/v1/participants/ZGlkOndlYjpjb25zdW1lci1pZGVudGl0eWh1YiUzQTcwODM6Y29uc3VtZXI=",
            "id": "consumer-credentialservice-1"
        }, {
            "type": "ProtocolEndpoint",
            "serviceEndpoint": f"{CONSUMER_CONTROLPLANE_SERVICE_URL}/api/dsp",
            "id": "consumer-dsp"
        }
    ],
    "active": True,
    "participantId": "did:web:consumer-identityhub%3A7083:consumer",
    "did": "did:web:consumer-identityhub%3A7083:consumer",
    "key": {
        "keyId": "did:web:consumer-identityhub%3A7083:consumer#key-1",
        "privateKeyAlias": "did:web:consumer-identityhub%3A7083:consumer#key-1",
        "keyGeneratorParams": {
            "algorithm": "EC"
        }
    }
}



# PROVIDER PARTICIPANT IDENTITY CONTEXT
DATA_PROVIDER = {
    "roles": [],
    "serviceEndpoints": [
        {
            "type": "CredentialService",
            "serviceEndpoint": f"{PROVIDER_IDENTITYHUB_URL}/api/credentials/v1/participants/ZGlkOndlYjpwcm92aWRlci1pZGVudGl0eWh1YiUzQTcwODM6cHJvdmlkZXI=",
            "id": "provider-credentialservice-1"
        }, {
            "type": "ProtocolEndpoint",
            "serviceEndpoint": f"{PROVIDER_CONTROLPLANE_SERVICE_URL}/api/dsp",
            "id": "provider-dsp"
        }
    ],
    "active": True,
    "participantId": "did:web:provider-identityhub%3A7083:provider",
    "did": "did:web:provider-identityhub%3A7083:provider",
    "key": {
        "keyId": "did:web:provider-identityhub%3A7083:provider#key-1",
        "privateKeyAlias": "did:web:provider-identityhub%3A7083:provider#key-1",
        "keyGeneratorParams": {
            "algorithm": "EC"
        }
    }
}



#####################
### SEED IDENTITY ###
#####################

HEADERS = { "Content-Type": "application/json", "x-api-key": API_KEY }
response = requests.post(CONSUMER_URL, headers = HEADERS, json = DATA_CONSUMER)

print(f"Status Code: {response.status_code}", end = "\t")
print("Response:", response.text)


response = requests.post(PROVIDER_URL, headers = HEADERS, json = DATA_PROVIDER)

print(f"Status Code: {response.status_code}", end = "\t")
print("Response:", response.text)
