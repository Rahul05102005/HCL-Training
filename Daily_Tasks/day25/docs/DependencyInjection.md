# Dependency injection

Spring can supply dependencies in three common ways. These short examples assume the class has been registered as a bean and Spring can resolve its sender.

## Constructor injection

```java
class ConstructorExample {
    private final NotificationSender sender;

    ConstructorExample(NotificationSender sender) {
        this.sender = sender;
    }
}
```

The dependency is required when creating the object. A test can pass a fake sender directly, and the field can be final. Spring can use a single constructor without `@Autowired`. The lab writes the annotation explicitly on the service constructor to show where resolution happens.

## Setter injection

```java
class SetterExample {
    private NotificationSender sender;

    @Autowired
    void setSender(NotificationSender sender) {
        this.sender = sender;
    }
}
```

Spring calls the setter after construction. The class has a period before the dependency is set, and the setter can replace it later.

## Field injection

```java
class FieldExample {
    @Autowired
    private NotificationSender sender;
}
```

Spring injects the field after construction. The dependency is hidden from the constructor, so plain Java tests have no direct way to supply it. The runnable lab uses constructors for all its injected dependencies.

## Two implementations of one interface

The service takes two `NotificationSender` arguments. The unqualified argument gets `EmailNotificationSender` because its bean is marked `@Primary`. The second parameter uses `@Qualifier("smsNotificationSender")` to pick SMS explicitly. Both arguments still use the same interface.
