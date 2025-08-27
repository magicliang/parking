{{/*
Expand the name of the chart.
*/}}
{{- define "parking-system.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Create a default fully qualified app name.
We truncate at 63 chars because some Kubernetes name fields are limited to this (by the DNS naming spec).
If release name contains chart name it will be used as a full name.
*/}}
{{- define "parking-system.fullname" -}}
{{- if .Values.fullnameOverride }}
{{- .Values.fullnameOverride | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- $name := default .Chart.Name .Values.nameOverride }}
{{- if contains $name .Release.Name }}
{{- .Release.Name | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" }}
{{- end }}
{{- end }}
{{- end }}

{{/*
Create chart name and version as used by the chart label.
*/}}
{{- define "parking-system.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Common labels
*/}}
{{- define "parking-system.labels" -}}
helm.sh/chart: {{ include "parking-system.chart" . }}
{{ include "parking-system.selectorLabels" . }}
{{- if .Chart.AppVersion }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
{{- end }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{/*
Selector labels
*/}}
{{- define "parking-system.selectorLabels" -}}
app.kubernetes.io/name: {{ include "parking-system.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{/*
Create the name of the service account to use
*/}}
{{- define "parking-system.serviceAccountName" -}}
{{- if .Values.serviceAccount.create }}
{{- default (include "parking-system.fullname" .) .Values.serviceAccount.name }}
{{- else }}
{{- default "default" .Values.serviceAccount.name }}
{{- end }}
{{- end }}

{{/*
Create the name of the config map
*/}}
{{- define "parking-system.configMapName" -}}
{{- printf "%s-config" (include "parking-system.fullname" .) }}
{{- end }}

{{/*
Create the name of the service
*/}}
{{- define "parking-system.serviceName" -}}
{{- printf "%s-service" (include "parking-system.fullname" .) }}
{{- end }}

{{/*
Create the name of the ingress
*/}}
{{- define "parking-system.ingressName" -}}
{{- printf "%s-ingress" (include "parking-system.fullname" .) }}
{{- end }}

{{/*
Create the name of the HPA
*/}}
{{- define "parking-system.hpaName" -}}
{{- printf "%s-hpa" (include "parking-system.fullname" .) }}
{{- end }}

{{/*
Create the name of the service monitor
*/}}
{{- define "parking-system.serviceMonitorName" -}}
{{- printf "%s-monitor" (include "parking-system.fullname" .) }}
{{- end }}

{{/*
Create the name of the network policy
*/}}
{{- define "parking-system.networkPolicyName" -}}
{{- printf "%s-network-policy" (include "parking-system.fullname" .) }}
{{- end }}

{{/*
Create the name of the pod disruption budget
*/}}
{{- define "parking-system.pdbName" -}}
{{- printf "%s-pdb" (include "parking-system.fullname" .) }}
{{- end }}