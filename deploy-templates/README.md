# ddm-notification-service

![Version: 0.0.1](https://img.shields.io/badge/Version-0.0.1-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 0.0.1](https://img.shields.io/badge/AppVersion-0.0.1-informational?style=flat-square)
ddm-notification-service
**Homepage:** <MDDA-BPD>
## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| mdda-bpd |  |  |
## Source Code

* <https://github.com>

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| affinity | object | `{}` |  |
| auditchecker.enabled | bool | `true` |  |
| auditchecker.image.pullPolicy | string | `"IfNotPresent"` |  |
| auditchecker.image.repository | string | `"busybox"` |  |
| auditchecker.image.tag | float | `1.32` |  |
| auditchecker.securityContext.allowPrivilegeEscalation | bool | `false` |  |
| auditchecker.securityContext.runAsGroup | int | `1000` |  |
| auditchecker.securityContext.runAsNonRoot | bool | `true` |  |
| auditchecker.securityContext.runAsUser | int | `1000` |  |
| automountServiceAccountToken | string | `""` |  |
| autoscaling.hpa.enabled | bool | `false` |  |
| autoscaling.hpa.maxReplicas | int | `3` |  |
| autoscaling.hpa.minReplicas | int | `1` |  |
| clusterName | string | `""` |  |
| config.audit.kafka.schemaRegistryUrl | string | `""` |  |
| config.data-platform.datasource.connectionTimeout | int | `4000` |  |
| config.data-platform.datasource.maxPoolSize | int | `10` |  |
| config.logging.aspect.enabled | bool | `false` |  |
| config.server.max-http-request-header-size | string | `"32KB"` |  |
| config.tracing.samplingProbability | float | `0.1` |  |
| config.ussa.url | string | `"http://user-settings-service-api:8080"` |  |
| container.extraEnvVars | string | `""` |  |
| container.extraVolumeMounts | string | `""` |  |
| container.extraVolumes | string | `""` |  |
| container.lifecycleHooks | object | `{}` |  |
| container.livenessProbe | string | `"httpGet:\n  path: /actuator/health/liveness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 1\ninitialDelaySeconds: 180\nperiodSeconds: 20\nsuccessThreshold: 1\ntimeoutSeconds: 5\n"` |  |
| container.port | int | `8080` |  |
| container.readinessProbe | string | `"httpGet:\n  path: /actuator/health/readiness\n  port: {{ .Values.container.port }}\n  httpHeaders:\n    - name: X-B3-Sampled\n      value: \"0\"\nfailureThreshold: 30\ninitialDelaySeconds: 50\nperiodSeconds: 10\nsuccessThreshold: 1\ntimeoutSeconds: 1\n"` |  |
| container.resources | object | `{}` |  |
| container.securityContext.runAsUser | int | `1001` |  |
| container.startupProbe | string | `""` |  |
| dbchecker.enabled | bool | `true` |  |
| dbchecker.image.pullPolicy | string | `"IfNotPresent"` |  |
| dbchecker.image.repository | string | `"busybox"` |  |
| dbchecker.image.tag | float | `1.32` |  |
| dbchecker.securityContext.allowPrivilegeEscalation | bool | `false` |  |
| dbchecker.securityContext.runAsGroup | int | `1000` |  |
| dbchecker.securityContext.runAsNonRoot | bool | `true` |  |
| dbchecker.securityContext.runAsUser | int | `1000` |  |
| dnsPolicy | string | `""` |  |
| eso.enabled | bool | `false` |  |
| eso.secretStore.kind | string | `"ClusterSecretStore"` |  |
| eso.secretStore.name | string | `"vault"` |  |
| extraInitContainers | string | `""` |  |
| extraTrafficExcludeOutboundPorts | string | `"465,6379,9093,9092,5432,6380,26379,26380"` |  |
| global.deploymentMode | string | `nil` |  |
| global.deploymentStrategy | string | `"Recreate"` |  |
| global.imagePullSecrets | list | `[]` |  |
| global.imageRegistry | string | `nil` |  |
| global.language | string | `"en"` |  |
| image.pullPolicy | string | `"IfNotPresent"` |  |
| image.pullSecrets[0] | string | `"regcred"` |  |
| image.repository | string | `"ddm-notification-service"` |  |
| image.tag | string | `"latest"` |  |
| istio.sidecar.enabled | bool | `true` |  |
| istio.sidecar.requestsLimitsEnabled | bool | `true` |  |
| istio.sidecar.resources.limits | object | `{}` |  |
| istio.sidecar.resources.requests | object | `{}` |  |
| kafka.bootstrapServers | string | `""` |  |
| kafka.clusterName | string | `"kafka-cluster"` |  |
| kafka.errorHandler.initialInterval | int | `1500` |  |
| kafka.errorHandler.maxElapsedTime | int | `6000` |  |
| kafka.errorHandler.multiplier | int | `2` |  |
| kafka.numPartitions | int | `15` |  |
| kafka.replicationFactor | int | `1` |  |
| kafka.schemaRegistrySecretName | string | `""` |  |
| kafka.secretName | string | `""` |  |
| kafka.ssl.certType | string | `"PEM"` |  |
| kafka.ssl.enabled | bool | `true` |  |
| kafkachecker.enabled | bool | `true` |  |
| kafkachecker.image.pullPolicy | string | `"IfNotPresent"` |  |
| kafkachecker.image.repository | string | `"busybox"` |  |
| kafkachecker.image.tag | float | `1.32` |  |
| kafkachecker.securityContext.allowPrivilegeEscalation | bool | `false` |  |
| kafkachecker.securityContext.runAsGroup | int | `1000` |  |
| kafkachecker.securityContext.runAsNonRoot | bool | `true` |  |
| kafkachecker.securityContext.runAsUser | int | `1000` |  |
| keycloak.certificatesEndpoint | string | `"/protocol/openid-connect/certs"` |  |
| keycloak.mygov-biz-client.clientName | string | `"realm-admin"` |  |
| keycloak.mygov-biz-client.public | bool | `false` |  |
| keycloak.mygov-biz-client.realm | string | `"mygov-biz-portal"` |  |
| keycloak.mygov-biz-client.secretName | string | `"keycloak-client-realm-admin-realm-mygov-biz-secret"` |  |
| keycloak.officerClient.clientName | string | `"realm-admin"` |  |
| keycloak.officerClient.public | bool | `false` |  |
| keycloak.officerClient.realm | string | `"officer-portal"` |  |
| keycloak.officerClient.secretName | string | `"keycloak-realm-admin-officer-client-secret"` |  |
| keycloak.officerPortal.enabled | bool | `false` |  |
| keycloak.realms.admin | string | `"admin"` |  |
| keycloak.realms.mygov-biz | string | `"mygov-biz-portal"` |  |
| keycloak.url | string | `""` |  |
| nameOverride | string | `""` |  |
| nodeSelector | object | `{}` |  |
| notifications.email.address | string | `"mock@mail.com"` |  |
| otelExporter.endpoint | string | `"http://jaeger-collector.opentelemetry-operator:4318/v1/traces"` |  |
| podSecurityContext.fsGroup | int | `1001` |  |
| postgres.appSecretName | string | `"postgresql-app-secrets"` |  |
| postgres.database | string | `"notifications"` |  |
| postgres.databaseOverwrite | string | `""` |  |
| postgres.host | string | `""` |  |
| postgres.integrationSecretName | string | `"postgresql-connection-details"` |  |
| postgres.port | string | `""` |  |
| replicas | int | `1` |  |
| schedulerName | string | `""` |  |
| service.nodePort | string | `""` |  |
| service.port | int | `8080` |  |
| service.type | string | `"ClusterIP"` |  |
| serviceAccount.create | bool | `true` |  |
| serviceAccount.name | string | `"ddm-notification-service"` |  |
| serviceMonitor.enabled | bool | `true` |  |
| serviceMonitor.interval | string | `"15s"` |  |
| serviceMonitor.kiali.enabled | bool | `true` |  |
| serviceMonitor.kiali.interval | string | `"15s"` |  |
| serviceMonitor.kiali.port | int | `15090` |  |
| serviceMonitor.kiali.scrapePath | string | `"/stats/prometheus"` |  |
| serviceMonitor.scrapePath | string | `"/actuator/prometheus"` |  |
| smtp.auth | bool | `true` |  |
| smtp.mode | string | `"SMTPS"` |  |
| smtp.oauth2.enabled | bool | `false` |  |
| smtp.secretName | string | `"smtp-credentials"` |  |
| smtp.timeout | int | `15000` |  |
| terminationGracePeriodSeconds | int | `30` |  |
| tolerations | object | `{}` |  |
