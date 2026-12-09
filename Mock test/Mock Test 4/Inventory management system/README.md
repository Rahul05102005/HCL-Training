# Mock Test 4 – Module 3: Maven, IDEs, and Debugging

**Learning outcome:** Build Java projects consistently and diagnose defects systematically.

This practical assessment is a small console inventory program. You can add, find, change, and remove products, check which items are running low, and see what the current stock is worth. The code stays deliberately small so you can follow a request from the menu into the service and then into a test.

## Get started

You need JDK 21 and Maven installed. From this folder, run:

```text
mvn test
mvn package
mvn exec:java -Dexec.mainClass=org.example.Main
```

The exec plugin runs the menu directly from the compiled classes. The package command also creates the project's jar under `target/`.

```text
mvn exec:java -Dexec.mainClass=org.example.Main
```

You can also run the application from your IDE by opening `Main.java` and choosing Run.

## What is in the project

```text
Inventory management system/
├── pom.xml
├── README.md
└── src/
    ├── main/java/org/example/
    │   ├── Main.java
    │   ├── Product.java
    │   └── InventoryService.java
    └── test/java/org/example/
        └── InventoryServiceTest.java
```

`Product` holds one product's ID, name, category, price, and quantity. `InventoryService` keeps the product list and applies the rules: IDs must be unique, text fields cannot be blank, prices and quantities cannot be negative, and low stock means five or fewer units by default. The service returns snapshots for list searches so callers cannot accidentally add or remove items behind its back. `Main` handles the conversation with the person at the keyboard. The JUnit tests check the service without requiring menu input.

## Try the menu

Choose a number from 1 to 9. Add a product such as `P-101`, `Notebook`, `Stationery`, `2.50`, `12`. Try adding that ID again, searching for `p-101`, updating its quantity, and checking the total value. The ID and category searches ignore letter case. A missing ID, duplicate ID, blank text, negative price, or negative quantity gets a readable message. If price or quantity isn't a number, the program asks again.

The application keeps data in memory. When you exit, the sample inventory is gone; storing records in a database or file is outside this assessment.

## Maven: build it, then check it

`pom.xml` is Maven's project description. It names the project, sets the Java release, declares the JUnit 5 test dependency, and selects the compiler and test plugins. A dependency is a library the project uses; a plugin is a tool Maven runs to do a build job. The JUnit dependency is test-scoped, so it is not part of the application's normal code.

Run these commands from the project folder:

| Command | What it does |
| --- | --- |
| `mvn validate` | Checks that the project is described well enough for Maven to proceed. |
| `mvn compile` | Compiles the application source into `target/classes`. |
| `mvn test` | Compiles and runs the unit tests. |
| `mvn package` | Runs earlier required phases, then bundles the compiled project as a jar. |
| `mvn verify` | Runs the build through verification checks after packaging. |
| `mvn install` | Runs the earlier phases and copies the finished artifact into your local Maven repository, where other projects on this machine can use it. |

Maven's default lifecycle runs in order: `validate`, `compile`, `test`, `package`, `verify`, `install`, and finally `deploy`. A later phase includes the earlier phases in that same lifecycle. So `mvn package` compiles and tests before it makes the jar. **Compile** produces class files; **package** gathers build output into a distributable artifact.

A Maven **profile** is a named set of optional build settings that can be switched on for a situation, such as enabling extra checks for a release build. Profiles help keep environment-specific build choices out of the default build. They are not a safe place for passwords. Do not put production secrets in `pom.xml`: it is usually committed to source control and can be copied into build logs or published artifacts. Use a proper secret store or protected environment configuration instead.

## IDE and debugging practice

Open the project as a Maven project in your IDE (for example IntelliJ IDEA, Eclipse, or VS Code with Java support). Set a breakpoint by clicking the gutter beside a line in `InventoryService.java`, such as the `products.add(product)` line in `addProduct`. Start `Main` in debug mode and add a product. The debugger pauses when execution reaches that line.

- **Step Over** runs the current line and pauses on the next line without opening a method call.
- **Step Into** opens the method called by the current line so you can see how it works.
- **Step Out** finishes the current method and returns to its caller.
- **Inspect variables** by hovering over a variable or reading the Variables panel while paused.
- **Watch expressions** let you keep an expression such as `product.getPrice() * product.getQuantity()` visible as you step.
- **Call stack** shows the chain of methods that led to the pause. Select a frame to see its local variables.
- **Conditional breakpoint** pauses only when a condition is true, for example `product.getQuantity() <= 5`.
- **Logpoint** writes a message when execution reaches a line, without stopping the program. IDEs call this feature different names; check that the message is configured as a log action rather than a pause.

### Debugging scenarios

1. **A strange stock total:** Add a product with price `2.50` and quantity `12`, then expect `$30.00`. If the total is wrong, set a breakpoint in `calculateTotalInventoryValue`. Inspect each product's price and quantity, and watch `p.getPrice() * p.getQuantity()`. Step through the stream calculation and check whether the bad value was entered or the calculation is wrong.
2. **An item is missing from low stock:** Add one item with quantity `5` and another with quantity `6`. Set a conditional breakpoint on the filter in `getLowStockProducts` using `p.getQuantity() <= lowStockThreshold`. Inspect `lowStockThreshold` and each quantity. Five should appear; six should not. If neither appears, follow the call stack back to the menu and confirm option 7 called the low-stock method.

## Stack trace exercise

Try to find a product that is not in the inventory. The program catches that expected missing-item exception and prints a friendly message. For a stack trace exercise, temporarily run `inventory.getProduct("missing")` from a small test or a debugger evaluation and let the exception escape.

Read the output from the top: identify the exception type first (here it is `NoSuchElementException`) and read its message. Then scan down for the first frame from this project, such as `InventoryService.getProduct`. That frame gives you the application source file and line number; frames below it show who called it. Reproduce the same input, inspect the lookup, and decide whether the ID was mistyped or the caller should handle a missing result. Fix the cause, then rerun the focused test or action.

An AI assistant can suggest what an error means, but its explanation is a hypothesis. It may assume a different version of the code, overlook the first application frame, or misread a variable. Check the exception, line, and actual values in your own run before changing code.

## Mock test questions

Choose one answer for each question. The answer key and short explanations are at the end so you can try the questions first.

### Easy

1. What is the main purpose of `pom.xml`?
   - A. To store the program's inventory records
   - B. To describe the Maven project, its dependencies, and build settings
   - C. To replace Java source files
   - D. To hold debugger screenshots

2. Which folder normally contains application Java source in a Maven project?
   - A. `src/main/java`
   - B. `src/java/main`
   - C. `target/source`
   - D. `main/src`

3. Which command compiles the application source?
   - A. `mvn clean`
   - B. `mvn compile`
   - C. `mvn deploy`
   - D. `mvn site`

4. What is a Maven dependency?
   - A. A Java variable
   - B. A library the project uses
   - C. A breakpoint condition
   - D. A folder that Maven deletes

5. Which statement about a Maven plugin is correct?
   - A. It is a tool Maven can run to perform build tasks.
   - B. It is always a production database.
   - C. It replaces the project source code.
   - D. It can only be used by IDEs.

6. Where are the project's JUnit tests located?
   - A. `src/test/java`
   - B. `src/main/test`
   - C. `target/test/java`
   - D. `test/target`

### Medium

7. What does `mvn test` normally do?
   - A. Runs tests after the required earlier build phases
   - B. Only downloads the JDK
   - C. Publishes the project to a public server
   - D. Deletes all test source

8. What is the key difference between `compile` and `package`?
   - A. Compile runs the menu; package edits the source.
   - B. Compile creates class files; package bundles build output as an artifact.
   - C. Compile runs only tests; package skips compilation.
   - D. There is no difference.

9. What happens when you run `mvn install`?
   - A. Maven installs Java on the computer.
   - B. Maven runs earlier lifecycle phases and copies the artifact into the local Maven repository.
   - C. Maven uploads the project to GitHub.
   - D. Maven adds a product to inventory.

10. Which phase comes immediately after `package` in the default lifecycle?
   - A. `test`
   - B. `validate`
   - C. `verify`
   - D. `compile`

11. What is a Maven profile useful for?
   - A. Turning a named set of build settings on for a particular situation
   - B. Storing a user's password in source control
   - C. Renaming Java classes at runtime
   - D. Replacing all Maven lifecycle phases

12. Why should production secrets stay out of `pom.xml`?
   - A. Maven cannot read XML text.
   - B. The file can be committed, logged, or included in distributed build output.
   - C. Secrets make Java compile too quickly.
   - D. Profiles cannot use configuration.

13. Which debugger action runs the current line without opening a called method?
   - A. Step Into
   - B. Step Out
   - C. Step Over
   - D. Resume All

14. What does the call stack help you understand?
   - A. Which methods led to the current execution point
   - B. Which files are staged in Git
   - C. How Maven chose a dependency version
   - D. How many products are in a list

### Practical scenarios

15. You want the debugger to pause only when a product's quantity is five or less. What should you set?
   - A. A conditional breakpoint with `product.getQuantity() <= 5`
   - B. A Maven profile named `quantity`
   - C. A watch on the stack trace text
   - D. A logpoint that always pauses

16. You want to see the value of price times quantity as you step through the total calculation. What is a good tool?
   - A. A watch expression
   - B. A Maven dependency
   - C. A Java package name
   - D. The `install` phase

17. A stack trace contains many library frames. What is a useful next move?
   - A. Find the first frame belonging to your application and inspect that source line.
   - B. Ignore all exception types.
   - C. Delete the whole `target` folder and assume the issue is fixed.
   - D. Change every dependency version.

18. The inventory total is wrong only for one product. Which debugging approach is most useful first?
   - A. Inspect that product's price and quantity, then check their multiplication.
   - B. Rewrite the Maven lifecycle.
   - C. Remove all unit tests.
   - D. Add a production password to `pom.xml`.

19. An AI explanation says the product ID is null, but the debugger shows `"P-101"` at the failing line. What should you do?
   - A. Trust the AI and change unrelated code.
   - B. Verify the exception and actual source values, then revise the diagnosis based on evidence.
   - C. Stop reading the stack trace.
   - D. Turn off Maven.

20. You want to record a value when execution reaches a line but keep the program running. Which feature fits?
   - A. Step Into
   - B. Logpoint configured to log without pausing
   - C. A failing assertion
   - D. A compile error

## Answer key

1. **B** — The POM describes the project and its build.
2. **A** — Maven's standard source layout uses `src/main/java`.
3. **B** — `compile` compiles main source files.
4. **B** — Dependencies are libraries used by the project.
5. **A** — Plugins supply build actions such as compilation and testing.
6. **A** — Test source belongs in `src/test/java`.
7. **A** — Maven reaches the test phase after earlier required phases.
8. **B** — Compilation makes class files; packaging bundles the project artifact.
9. **B** — `install` also places the built artifact in the local Maven repository.
10. **C** — `verify` follows `package` in the default lifecycle.
11. **A** — Profiles let you enable named build configuration when needed.
12. **B** — A committed or distributed POM can expose secrets.
13. **C** — Step Over executes a call without entering it.
14. **A** — The call stack shows the route through methods to the current point.
15. **A** — A conditional breakpoint pauses only when its condition is true.
16. **A** — A watch keeps an expression's value visible while debugging.
17. **A** — The first application frame usually points to the relevant project code.
18. **A** — Check the input values and multiplication before changing unrelated parts.
19. **B** — Treat AI suggestions as hypotheses and confirm them in the running code.
20. **B** — A logpoint can emit a message without interrupting execution.
