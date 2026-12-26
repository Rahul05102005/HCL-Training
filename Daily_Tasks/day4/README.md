# Day 4 – Encapsulation and Debugging

This banking example separates the `model`, `service`, and `app` packages. `BankAccount` owns the account state and withdrawal rules, while `BankService` coordinates a withdrawal and reports the result. The screenshots record debugger call-stack and watch-window practice.

Run from the repository root:

```powershell
javac -d day4/out day4/src/main/java/model/BankAccount.java day4/src/main/java/service/BankService.java day4/src/main/java/app/BankApp.java
java -cp day4/out app.BankApp
```
