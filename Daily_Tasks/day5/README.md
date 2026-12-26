# Day 5 – Interfaces, Polymorphism, and Payment Strategies

The payment example models a common `Payment` contract with card, cash, and UPI implementations. It also demonstrates a `Refundable` capability, role inheritance, and a strategy interface. `PaymentApp` executes different payment implementations through interface references.

Compile and run from the repository root:

```powershell
javac -d day5/out (Get-ChildItem day5/src/main/java -Recurse -Filter *.java).FullName
java -cp day5/out app.PaymentApp
```
