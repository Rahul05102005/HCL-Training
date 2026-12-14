package com.hcl.notification.demo;

import com.hcl.notification.scope.PrototypeBean;
import com.hcl.notification.scope.SingletonBean;
import org.springframework.context.ApplicationContext;

public class BeanScopeDemo {
    public static void show(ApplicationContext context) {
        var firstSingleton = context.getBean(SingletonBean.class);
        var secondSingleton = context.getBean(SingletonBean.class);
        System.out.printf("Singleton identities: %d, %d | same reference: %b%n",
                System.identityHashCode(firstSingleton), System.identityHashCode(secondSingleton),
                firstSingleton == secondSingleton);

        var firstPrototype = context.getBean(PrototypeBean.class);
        var secondPrototype = context.getBean(PrototypeBean.class);
        System.out.printf("Prototype identities: %d, %d | same reference: %b%n",
                System.identityHashCode(firstPrototype), System.identityHashCode(secondPrototype),
                firstPrototype == secondPrototype);
    }
}
