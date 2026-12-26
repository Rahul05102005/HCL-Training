# Day 6 – Custom Exceptions and AI Stack-Trace Practice

`OrderProcessor` validates quantities, reports insufficient inventory with a custom checked exception and cause, and always prints an audit message from `finally`. `OrderApp` exercises the success and error paths. `AI-Stack-Trace-Notes.md` records the debugging analysis.

Compile and run from the repository root:

```powershell
javac -d day6/out (Get-ChildItem day6/src/main/java -Recurse -Filter *.java).FullName
java -cp day6/out exception.OrderApp
```
