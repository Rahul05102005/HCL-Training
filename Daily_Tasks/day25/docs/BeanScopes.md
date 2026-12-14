# Bean scopes

A singleton is one instance per bean definition per Spring container. It is the default, which suits shared services that keep no mutable request-specific state. Two lookups of `SingletonBean` in this context return the same object.

A prototype produces a fresh instance on each lookup. It can be useful when each caller needs its own mutable work object. `PrototypeBean` declares this scope explicitly.

The demo prints `System.identityHashCode()` for both objects and compares the references with `==`. The reference check is decisive because distinct objects can have the same identity hash. See the [actual identity values](TestResults.md).

Spring creates and initializes prototype beans. It does not call their destruction callbacks when the context closes, so callers own cleanup for prototypes that hold resources. Also, directly injecting a prototype into a singleton resolves it once during construction. Use a fresh lookup or an `ObjectProvider` when each use needs a new instance.
