# Spring Core notes

With manual wiring, the caller creates the sender and passes it into a service constructor. With inversion of control, Spring takes responsibility for creating the sender, deciding which candidate to inject, and managing its lifecycle. The service still calls the same interface.

An IoC container keeps track of bean definitions and resolves their dependencies. `ApplicationContext` is Spring's container interface for applications. It can look up beans, provide configuration, and publish events. In this lab the entry point uses it to retrieve the formatter and the lifecycle bean.

A **bean** is an object managed by the container. The lab uses two ways to register one.

| Approach | Lab example |
| --- | --- |
| Component scanning finds annotated classes below the application package. | `@Component` registers the email and SMS senders. `@Service` describes notification workflow and `@Repository` describes template access. |
| Java configuration declares factory methods on a `@Configuration` class. | `AppConfig` exposes a `DateTimeFormatter` through an `@Bean` method. Its name defaults to the method name. |

Annotation-based scanning suits classes you own. A Java factory method is useful when an object comes from a library or needs explicit setup. Here Spring manages a standard Java formatter configured with an English locale.
