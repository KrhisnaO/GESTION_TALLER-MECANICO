import json
import os

e = os.environ
secretos = [
    {"name": "acr-password", "value": e["CLAVE_ACR"]},
    {"name": "oracle-password", "value": e["ORACLE_PASSWORD"]},
    {"name": "clave-enlaces", "value": e["CLAVE_ENLACES"]},
]
variables = [
    {"name": "SPRING_PROFILES_ACTIVE", "value": "oracle"},
    {"name": "ORACLE_URL", "value": f"jdbc:oracle:thin:@{e['ORACLE_SERVICIO']}?TNS_ADMIN=/wallet"},
    {"name": "ORACLE_USER", "value": e["ORACLE_USER"]},
    {"name": "ORACLE_PASSWORD", "secretRef": "oracle-password"},
    {"name": "TALLER_CLAVE_ENLACES", "secretRef": "clave-enlaces"},
    {"name": "TALLER_URL_BASE", "value": e["URL"]},
    {"name": "TALLER_DATOS_DEMO", "value": e.get("DATOS_DEMO") or "false"},
]
definicion = {
    "location": e["REGION"],
    "properties": {
        "managedEnvironmentId": e["ENTORNO_ID"],
        "workloadProfileName": "Consumption",
        "configuration": {
            "activeRevisionsMode": "Single",
            "ingress": {"external": True, "targetPort": 8080, "transport": "auto"},
            "registries": [{"server": e["IMAGEN"].split("/")[0], "username": e["ACR"],
                            "passwordSecretRef": "acr-password"}],
            "secrets": secretos,
        },
        "template": {
            "containers": [{
                "name": e["APP"],
                "image": e["IMAGEN"],
                "resources": {"cpu": 1.0, "memory": "2Gi"},
                "env": variables,
                "volumeMounts": [
                    {"volumeName": "fotos", "mountPath": "/datos/archivos"},
                    {"volumeName": "wallet", "mountPath": "/wallet"},
                ],
                "probes": [
                    {"type": "Startup", "httpGet": {"path": "/actuator/health/liveness", "port": 8080},
                     "periodSeconds": 10, "failureThreshold": 18},
                    {"type": "Liveness", "httpGet": {"path": "/actuator/health/liveness", "port": 8080}},
                    {"type": "Readiness", "httpGet": {"path": "/actuator/health/readiness", "port": 8080}},
                ],
            }],
            "scale": {"minReplicas": 1, "maxReplicas": 1},
            "volumes": [
                {"name": "fotos", "storageName": "fotos", "storageType": "AzureFile",
                 "mountOptions": "uid=10001,gid=10001,dir_mode=0750,file_mode=0640"},
                {"name": "wallet", "storageName": "wallet", "storageType": "AzureFile",
                 "mountOptions": "uid=10001,gid=10001,dir_mode=0500,file_mode=0400"},
            ],
        },
    },
}
print(json.dumps(definicion, indent=2, ensure_ascii=False))
