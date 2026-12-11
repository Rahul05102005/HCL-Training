# Java Stream requirements

Java uses integer cents for money. Each order has a unique ID and refers to one known customer.

1. **Available products** should have stock above zero and a price strictly above 2500 cents. Sort by price from lowest to highest, then by ID. The notebook equals the threshold and the headphones have no stock, so the expected results are Mouse at 4000, Desk Lamp at 4000, and Keyboard at 7000 cents. A threshold of 7000 should leave an empty list.
2. **Order totals by status** should include every order once, including shipped and cancelled orders because this is a status audit. The delivered total is 12000 + 3000 + 15000 + 8000 + 5000 = 43000 cents. The shipped and cancelled totals are 2000 and 50000 cents. Empty input should give an empty map.
3. **Top customers** should include only delivered orders. Sum each customer's spending and rank by total descending, breaking ties by customer ID ascending. Aarav (101) and Meera (102) each spent 15000 cents, Rohan (103) spent 8000, and Kavya (104) spent 5000. Expect Aarav, Meera, and Rohan, in that order. If the only delivery is Kavya's, return only Kavya. A shipped or cancelled order should not add spending, and a customer without deliveries should not enter the ranking.
