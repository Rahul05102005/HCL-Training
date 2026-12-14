# Bean lifecycle

1. Spring resolves the service dependency and invokes the `LifecycleBean` constructor with it.
2. The constructor stores the supplied service. With constructor injection, instantiation and dependency assignment happen in the same constructor call.
3. Spring invokes Jakarta's `@PostConstruct` callback when injection is complete.
4. The application retrieves the initialized bean and calls `sendDemoNotifications()`.
5. Try-with-resources closes the context. Spring invokes Jakarta's `@PreDestroy` callback on the managed singleton.

The lifecycle output shows each of these points. The [test results](TestResults.md) contain the observed lines in order.
