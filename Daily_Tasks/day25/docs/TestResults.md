# Day 25 test results

Maven 3.9.6 compiled all 11 Java sources and packaged the lab with JDK 21 and Spring Boot 3.3.4. The sandboxed clean compile hit a JAR access error. I verified a clean compile, packaging, and execution from a fresh temporary copy outside that restriction, using cached dependencies offline.

## Observed console output

```text
Lifecycle: constructor called.
Lifecycle: NotificationService received.
Lifecycle: @PostConstruct ran.
Notification Lab context started.
Configured date formatter: 14 Dec 2026
Lifecycle: bean in use.
Email notification: Welcome to the tournament.
SMS notification: Your match starts in 30 minutes.
Singleton identities: 1097069005, 1097069005 | same reference: true
Prototype identities: 682981033, 131037934 | same reference: false
Lifecycle: @PreDestroy ran.
```

| Check | Observed result | Status |
| --- | --- | --- |
| Application startup | Context started and the packaged application exited normally. | PASS |
| Email | The welcome text reached the email sender. | PASS |
| SMS | The match reminder reached the SMS sender. | PASS |
| Constructor injection | Spring supplied NotificationService to the lifecycle bean and wired both senders and the template repository into the service. | PASS |
| Primary selection | The unqualified sender produced the email line. | PASS |
| Qualifier selection | The named sender produced the SMS line. | PASS |
| Explicit bean | The formatter retrieved from the context printed 14 Dec 2026. | PASS |
| PostConstruct | Initialization ran after constructor injection and before use. | PASS |
| PreDestroy | Shutdown printed the destruction callback. | PASS |
| Singleton | Both lookups had the same identity hash and their references compared equal. | PASS |
| Prototype | The two lookups returned different references. | PASS |

The run checked actual console notifications. Sending through an external provider is outside this lab. The SportX backend was reviewed from its source.
