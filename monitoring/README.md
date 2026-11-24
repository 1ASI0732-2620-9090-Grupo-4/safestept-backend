# Monitoreo continuo de SafeStep (Prometheus + Grafana)

Stack local que recolecta y muestra las métricas del backend (sección 7.4 del informe).

```
safestep-api (Actuator + Micrometer, puerto interno 8093)
      │  /actuator/prometheus cada 15 s
      ▼
Prometheus :9090 ──► Grafana :3000 (dashboards)
      │ alertas (reglas de alerts.yml)
      ▼
Alertmanager :9093 ──► canal de Discord (webhook)
```

## Requisitos

- Docker Desktop en ejecución.
- La pila de la aplicación levantada (`docker compose up -d --build` en la carpeta del backend): crea la red
  `safestep_default` y el contenedor `safestep-api`. Prometheus y Grafana necesitan una aplicación a la que monitorear.

## Uso (desde esta carpeta)

1. Copiar `.env.example` a `.env` y definir `GRAFANA_ADMIN_PASSWORD` y `DISCORD_WEBHOOK_URL` (webhook del canal de Discord:
   Ajustes del canal → Integraciones → Webhooks). `.env` no se versiona; la URL es un secreto.
2. `docker compose up -d`
3. Prometheus: <http://localhost:9090> (Status → Target health: el job `safestep-api` debe estar **UP**).
4. Grafana: <http://localhost:3000> (usuario `admin` y la contraseña del `.env`). Abre directamente el dashboard
   **SafeStep API**; en *Dashboards* está además el de la comunidad 4701 (JVM).

## Contenido

| Ruta | Para qué sirve |
|------|----------------|
| `prometheus/prometheus.yml` | Qué se recolecta (job `safestep-api`) y cada cuánto |
| `prometheus/alerts.yml` | Reglas de alerta: API caída, tasa de 5xx, latencia p95, heap y pool de conexiones |
| `prometheus/tests/alerts_test.yml` | Pruebas unitarias de las reglas (`promtool test rules`) |
| `alertmanager/alertmanager.yml` | Cómo se notifica: agrupación, repetición, inhibición y envío a Discord (con aviso de «resuelta») |
| `grafana/provisioning/` | Fuente de datos y proveedor de dashboards, cargados al arrancar (sin configurar a mano) |
| `grafana/dashboards/safestep-api.json` | Dashboard propio: disponibilidad, tráfico, errores 5xx, latencia p95, heap, conexiones a la BD y CPU |
| `grafana/dashboards/jvm-micrometer-4701.json` | Dashboard de la comunidad 4701 (JVM / Micrometer). El 10280 de la guía se descartó: está hecho para Spring Boot 2.1 y la mitad de sus paneles no encuentran las métricas actuales |

## Alertas

Las reglas están en `prometheus/alerts.yml`; sus estados se ven en <http://localhost:9090/alerts>. Para probarlas sin
esperar a que ocurra un fallo real (desde esta carpeta, en PowerShell):

```powershell
docker run --rm -v "${PWD}/prometheus:/rules:ro" --entrypoint promtool prom/prometheus:v3.5.0 test rules /rules/tests/alerts_test.yml
```

Prueba real de `SafeStepApiDown`: `docker stop safestep-api` y esperar unos 90 s (queda *Pending* y luego *Firing*);
`docker start safestep-api` y la alerta se resuelve sola. Con Discord configurado llegan dos mensajes: `[ALERTA]` a
los ~90 s y `[RESUELTA]` cerca de un minuto después de que la API vuelva. Alertmanager: <http://localhost:9093>.

## Seguridad

- Las métricas salen por el puerto de gestión `8093`, distinto del puerto público de la API (`8092`); la API pública
  responde 401/404 en `/actuator/**`. Solo se exponen `health`, `info` y `prometheus`.
- Prometheus y Grafana publican sus puertos solo en `127.0.0.1` (esta computadora).
- La contraseña de Grafana y la URL del webhook de Discord viven en `.env`, que está en `.gitignore`. Alertmanager recibe
  el webhook como secreto de Docker (archivo en `/run/secrets`), no dentro de la imagen ni del YAML.
