{{- define "ddm-notification-service.certificate.kafkaSecretName" -}}
{{- printf "%s-client-tls-kafka" (include "ddm-notification-service.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end }}
{{- define "ddm-notification-service.certificate.postgresSecretName" -}}
{{- printf "%s-client-tls-postgres" (include "ddm-notification-service.name" .) | trunc 63 | trimSuffix "-" -}}
{{- end }}
{{- define "ddm-notification-service.name" }}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{- define "ddm-notification-service.chart" }}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{- define "ddm-notification-service.labels" }}
helm.sh/chart: {{ include "ddm-notification-service.chart" . }}
{{ include "ddm-notification-service.selectorLabels" . }}
{{- if .Chart.AppVersion }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
{{- end }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{- define "ddm-notification-service.selectorLabels" }}
app.kubernetes.io/name: {{ include "ddm-notification-service.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{- define "ddm-notification-service.serviceAccountName" }}
{{- if .Values.serviceAccount.create }}
{{- default (include "ddm-notification-service.name" .) .Values.serviceAccount.name }}
{{- else }}
{{- default "default" .Values.serviceAccount.name }}
{{- end }}
{{- end }}

{{- define "ddm-notification-service.configWatcher.name" }}
{{- printf "%s%%s" (include "ddm-notification-service.name" . ) "config-watcher" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{- define "ddm-notification-service.configWatcher.labels" }}
helm.sh/chart: {{ include "ddm-notification-service.chart" . }}
{{ include "ddm-notification-service.configWatcher.selectorLabels" . }}
{{- if .Chart.AppVersion }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
{{- end }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{- define "ddm-notification-service.configWatcher.selectorLabels" }}
app.kubernetes.io/name: {{ printf "%s-config-watcher" (include "ddm-notification-service.name" .) }}
app.kubernetes.io/instance: {{ printf "%s-config-watcher" .Release.Name }}
{{- end }}

{{- define "ddm-notification-service.configWatcher.serviceAccountName" }}
{{- if .Values.configWatcher.serviceAccount.create }}
{{- default (printf "%s-config-watcher" (include "ddm-notification-service.name" .)) .Values.configWatcher.serviceAccount.name }}
{{- else }}
{{- default "default" .Values.configWatcher.serviceAccount.name }}
{{- end }}
{{- end }}

{{- define "ddm-notification-service.smtp.secret" }}
{{- default (printf "%s%s" (include "ddm-notification-service.name" .) "smtp") .Values.smtp.secretName | trunc 63 }}
{{- end }}

{{- define "keycloak.realm.citizen-portal" }}
{{- printf "%s-%s" .Release.Namespace (index .Values.keycloak.realms "citizen-portal") }}
{{- end }}

{{- define "keycloak.realm.officer" }}
{{- printf "%s-%s" .Release.Namespace .Values.keycloak.officerClient.realm }}
{{- end }}

{{- define "keycloak.urlPrefix" }}
{{- printf "%s%s%s" .Values.keycloak.url "/realms/" .Release.Namespace }}
{{- end }}

{{- define "issuer.citizen-portal" }}
{{- printf "%s-%s" (include "keycloak.urlPrefix" .) (index .Values "keycloak" "realms" "citizen-portal") }}
{{- end }}

{{- define "issuer.admin" }}
{{- printf "%s-%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.admin }}
{{- end }}

{{- define "issuer.officer-portal" -}}
{{- printf "%s-%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.officerPortal -}}
{{- end }}

{{- define "jwksUri.citizen-portal" }}
{{- printf "%s-%s%s" (include "keycloak.urlPrefix" .) (index .Values "keycloak" "realms" "citizen-portal") .Values.keycloak.certificatesEndpoint }}
{{- end }}

{{- define "jwksUri.admin" }}
{{- printf "%s-%s%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.admin .Values.keycloak.certificatesEndpoint }}
{{- end }}

{{- define "jwksUri.officer-portal" -}}
{{- printf "%s-%s%s" (include "keycloak.urlPrefix" .) .Values.keycloak.realms.officerPortal .Values.keycloak.certificatesEndpoint -}}
{{- end }}

{{- define "ddm-notification-service.istioResources" }}
{{- if .Values.istio.sidecar.resources.limits.cpu }}
sidecar.istio.io/proxyCPULimit: {{ .Values.istio.sidecar.resources.limits.cpu | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.limits.memory }}
sidecar.istio.io/proxyMemoryLimit: {{ .Values.istio.sidecar.resources.limits.memory | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.requests.cpu }}
sidecar.istio.io/proxyCPU: {{ .Values.istio.sidecar.resources.requests.cpu | quote }}
{{- end }}
{{- if .Values.istio.sidecar.resources.requests.memory }}
sidecar.istio.io/proxyMemory: {{ .Values.istio.sidecar.resources.requests.memory | quote }}
{{- end }}
{{- end }}

{{- define  "database.name" -}}
{{- if .Values.postgres.databaseOverwrite -}}
{{- .Values.postgres.databaseOverwrite -}}
{{- else -}}
{{- $clusterName := .Values.clusterName | replace "-" "_" -}}
{{- $releaseNameSpace := .Release.Namespace | replace "-" "_" -}}
{{- printf "%s_%s_%s" $clusterName $releaseNameSpace .Values.postgres.database -}}
{{- end -}}
{{- end -}}
