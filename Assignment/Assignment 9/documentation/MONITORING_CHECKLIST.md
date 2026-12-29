# Production monitoring checklist

This is a beginner-level checklist for a deployed service. Use the selected Actuator endpoints for application-level signals and the hosting platform for machine-level signals. Set alert thresholds from a known healthy baseline and expected traffic rather than choosing arbitrary universal numbers.

## A. Availability

| Monitor | Why it matters / issue found | Action |
| --- | --- | --- |
| `/actuator/health` status and external HTTP health checks | Finds a stopped process, failed startup, or application that cannot answer requests. | Check deployment and application logs using the correlation ID; restart or roll back if the release is unhealthy. |
| Database health and connection checks when a database is added | Finds unavailable database hosts, authentication failures, or exhausted connections. | Check database service, credentials in secret storage, network path, and pool saturation. This sample uses memory only. |
| Process restart count and uptime | Frequent restarts can indicate crashes, memory pressure, or failed probes. | Compare restart time with logs and recent deployments; inspect crash and JVM evidence before changing restart policy. |

## B. Latency

| Monitor | Why it matters / issue found | Action |
| --- | --- | --- |
| Request count, duration, and status from `/actuator/metrics/http.server.requests` | Tracks request volume and latency, including average and percentile trends in a metrics backend. | Break down slow routes and statuses; compare with deploys and dependency timing. |
| Slow API request trend by route | Finds slow queries, excessive work, or downstream delays. | Use correlation IDs to follow sample requests; profile the route and dependency before optimizing. |
| Server and downstream timeout counts | Finds caller or dependency timeouts and requests that occupy workers too long. | Check thread/connection pools and downstream health; set timeouts to fit the service's response objective. |

## C. Errors

| Monitor | Why it matters / issue found | Action |
| --- | --- | --- |
| HTTP 4xx rate by route | A rise can identify client incompatibility, invalid input, or access problems. | Review sanitized validation logs and recent API changes; keep expected client errors separate from server failures. |
| HTTP 5xx rate and application exception count | Finds defects or dependencies that stop requests completing. | Search by correlation ID, check release/dependency health, and roll back or mitigate when the service objective is at risk. |
| Failed database operations | Finds connectivity, capacity, schema, or transaction issues. | Check database health, pool metrics, recent migrations, and bounded retries. |
| Repeated authentication failures in a secured deployment | Can identify misconfiguration or suspicious repeated attempts. | Alert on aggregate counts; never log credentials or tokens; use rate limits and identity-provider controls. This sample has no authentication feature. |

## D. Resource usage

| Monitor | Why it matters / issue found | Action |
| --- | --- | --- |
| Host/container CPU utilization | Sustained high CPU can cause latency and worker starvation. | Inspect hot routes, traffic shifts, and profiling data; scale or optimize after identifying the cause. |
| Process memory and JVM heap used/max | Finds leaks, undersized memory limits, or heap pressure. | Inspect heap trends and garbage collection; collect a controlled heap dump only with appropriate data handling. |
| Garbage collection count and pause time | Long or frequent pauses can cause latency spikes or out-of-memory errors. | Compare allocation and heap trends; inspect object retention and allocation-heavy code. |
| Database connection pool active/idle/pending counts | Finds exhausted pools and slow database work. | Inspect slow queries and connection leaks; tune pool size in relation to database capacity. |
| Disk free space and log growth | Finds full volumes and unexpectedly noisy logs. | Check retention and rotation, compress/archive as configured, and alert before the volume fills. |

Actuator `/actuator/metrics` provides in-process measurements for a monitoring agent to scrape. Production monitoring should send metrics and logs to a protected, access-controlled monitoring platform; do not expose extra Actuator endpoints publicly just to make them easier to view.
