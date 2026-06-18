# Kubernetes

Exemplo minimo com Kustomize para o `whatsapp-service`.

```powershell
kubectl create namespace dev
kubectl apply -k k8s/overlays/dev
```

Overlays disponiveis: `dev`, `hom`, `prod`.

Antes de aplicar, ajuste o `configmap.yaml` e `secret.yaml` do ambiente:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `EVOLUTION_URL`
- `EVOLUTION_API_KEY`
- `EVOLUTION_INSTANCE`
- `JWT_SECRET`
- `PROCESSOR_DELAY`
- `PROCESSING_TIMEOUT`
- `ERROR_RETRY_DELAY`
- `RATE_LIMIT_ENABLED`
- `RATE_LIMIT_SEND_PER_MINUTE`
- `S3_BUCKET`
- `S3_PREFIX`
- `S3_REGION`
- `S3_ENDPOINT`
- `S3_ACCESS_KEY`
- `S3_SECRET_KEY`

O exemplo espera uma imagem chamada `whatsapp-service:latest` e servicos de Postgres/Evolution acessiveis pelo cluster.

HPA ficou fora do manifesto base. Configure quando houver meta real de escala.
