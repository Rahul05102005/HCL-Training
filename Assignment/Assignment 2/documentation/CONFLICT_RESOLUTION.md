# Conflict resolution

## How the conflict was created
Both branches started from the same `main` commit. On `conflict/menu-details`, the title line in `showMenu()` was changed to:

```java
System.out.println("=== Student Records Console ===");
```

On `main`, the same line was independently changed to:

```java
System.out.println("=== Student Records Manager ===");
```

Both branches committed their edit, then the conflict branch was merged into `main`. Since Git could not choose which version of the same line to keep, it stopped and marked that section as conflicted. The actual conflict marker section was:

```text
<<<<<<< HEAD
        System.out.println("=== Student Records Manager ===");
=======
        System.out.println("=== Student Records Console ===");
>>>>>>> conflict/menu-details
```

## Final resolved version

```java
private static void showMenu() {
    System.out.println("=== Student Records App ===");
    System.out.println("1. Add student");
    System.out.println("2. View all students");
    System.out.println("3. Search by ID");
    System.out.println("0. Exit");
    System.out.print("Choose an option: ");
}
```

## Why and how it was resolved
Git reports a content conflict when both sides edit overlapping lines and there is no safe automatic choice. I reviewed both title changes, picked one clear title for the combined application, removed all conflict markers, and kept every menu option. The resolution was committed on `main`. The Java files were then compiled with Java 21 and the add, search, and list flows were run with sample input.
