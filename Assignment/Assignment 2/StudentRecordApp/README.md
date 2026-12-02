# Student Record App

A small Java 21 command line project for adding, listing, and searching student records.

## Build and run

From this directory:

```sh
mvn clean package
mvn exec:java -Dexec.mainClass="com.hcl.student.Main"
```

Choose 1 to add, 2 to list, 3 to search by ID, and 0 to exit. Data is stored in memory for this run only.
