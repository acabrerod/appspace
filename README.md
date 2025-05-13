# AppSpace -- Código TFG Alfonso Cabrero

Este repositorio contiene el código que permite desplegar un espacio de datos de pruebas utilizando los componentes de EDC o de INESData. Para ello nos hemos basado en los repositorios [EDC Minimum Viable Dataspace](https://github.com/eclipse-edc/MinimumViableDataspace) e [INESData Local Environment](https://github.com/INESData/inesdata-local-env), en sus versiones 0.12.0 y 0.9.0 respectivamente.

En ambos espacios de datos encontramos un consumidor y un proveedor. El proveedor está diseñado para compartir los datos del [repositorio App-PIMD](https://ingpriv.uva.es/repositorio-app-pimd/) del proyecto App Privacy Impact de la Universidad de Valladolid.

Vista previa de AppSpace con EDC.
![](./images/appspace-edc.drawio.png)

Vista previa de AppSpace con INESData.
![](./images/appspace-inesdata.drawio.png)

## 1. Contenido:

 - **ontology**: Ontología que modela los metadatos que comparte el proveedor del espacio de datos.
 - **components-edc**: Proyecto de Gradle que compila los componentes de EDC.
 - **components-inesdata**: Proyecto de Gradle que compila el conector de INESData.
 - **deployment**: Ficheros y configuración para desplegar los espacios de datos. Utiliza terraform y docker compose.
 - **test**: Código para probar el funcionamiento del espacio de datos, en las que el consumidor solicita el acceso a los datos.


## 2. Instrucciones de despliegue

Los comandos se deben ejecutar en el directorio que se indica con el comando cd, y en caso de que no se indique niguno, desde el directorio raíz del repositorio.

### 2.1 Requisitos

Para el despliegue de AppSpace son necesarias las siguientes herramientas:

 - JDK 17+
 - Python 3
 - Docker
 - KinD (solo EDC)
 - Kubectl (solo EDC)
 - Terraform (solo EDC)


### 2.2 Despliegue de AppSpace con INESData

Compilar los componentes y almacenarlos en el repositorio local de Docker.
```shell
cd components-inesdata
./gradlew build
./gradlew dockerize
```

Desplegar el espacio de datos con Docker Compose.
```shell
cd deployment/inesdata
docker compose up
```

Poblar el proveedor con metadatos.
```shell
cd deployment/seed
python3 ./inesdata_policies_assets_contracts.py
```



###  2.3 Despliegue de AppSpace con EDC

Compilar los componentes y almacenarlos en el repositorio local de Docker.
```shell
cd components-edc
./gradlew build -x checkstyleMain -x checkstyleTest -x test -x javadoc
./gradlew dockerize -Ppersistence=true
```

Crear el clúster con KinD, cargar las imágenes, crear un controlador ingress con nginx, y esperar a que esté listo.
```shell
kind create cluster -n mvd --config deployment/kind.config.yaml

kind load docker-image -n mvd controlplane:latest dataplane:latest identity-hub:latest

kubectl apply -f \
https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/kind/deploy.yaml

kubectl wait --namespace ingress-nginx \
--for=condition=ready pod \
--selector=app.kubernetes.io/component=controller \
--timeout=90s
```

Desplegar el espacio de datos con Terraform. se 
```shell
cd deployment/edc
terraform init
terraform apply
```

Poblar el proveedor con identidad y metadatos.
```shell
cd deployment/seed
python3 ./identity.py
python3 ./policies_assets_contracts.py
```

###  2.4 Pruebas

Para comprobar que el espacio de datos se ha desplegado correctamente se pueden ejecutar `docker container ls`, o `kubectl get pods -n mvd`

Y para probarlo se pueden utilizar los cuadernos del directorio [test](./test).