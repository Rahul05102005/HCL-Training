# Day 23 test results

I compiled the standalone Java program with JDK 21.0.6 and ran the class. The SQL reports ran on an isolated MySQL 8.0.43 instance using the Day 20 e-commerce seed. Java money values below are in cents.

| Test | Expected | Actual | Status |
| --- | --- | --- | --- |
| Available products | Mouse, Desk Lamp, Keyboard at 4000, 4000, 7000 | IDs 3, 4, 5 in that order, with those prices | PASS |
| Product boundaries | Exclude zero stock and exact-threshold products. Above 7000, return none. | Headphones and Notebook excluded. Higher threshold returned an empty list. | PASS |
| Order totals by status | Delivered 43000, shipped 2000, cancelled 50000 | Delivered 43000, shipped 2000, cancelled 50000 | PASS |
| Empty orders | Empty map | Empty map | PASS |
| Top customers | Aarav 15000, Meera 15000, Rohan 8000 | IDs 101, 102, 103 in that order with the expected amounts | PASS |
| Fewer than three with deliveries | Kavya 5000 only | ID 104, 5000. Shipped, cancelled, and no-order customers excluded. | PASS |
| Customer summary | Eight rows and all count/amount pairs in the hand calculation | 101 (2, 1420.00), 102 (1, 1400.00), 103 (2, 445.00), 104 (1, 180.00), 105–108 (0, 0.00) | PASS |
| Customer edge cases | Keep customers with zero deliveries. A delivered order without lines counts once with zero value. | Customer 108 stayed at (0, 0.00). Customer 107 changed to (1, 0.00) with a temporary empty order. | PASS |
| Category revenue | Electronics 2850.00, Books 145.00, Home and Kitchen 240.00, Sports 210.00 | All four rows and amounts matched | PASS |
| Category edge cases | Show 0.00 for a new category. Keep the 30.00 Sports line with a missing supplier. | Lab category returned 0.00. The delivered line returned NULL supplier and 30.00 value, and Sports remained at 210.00. | PASS |
| High-value categories | Electronics only at 570.00 | Electronics only at 570.00 | PASS |
| Average boundaries | Exclude Home and Kitchen at exactly 120.00 and any category without sales | Both categories were absent from the results | PASS |

The [AI usage log](AI-USAGE.md) records four additional SportX review checks. The Java snippets ran against the existing SportX build. MySQL checked the SQL snippets against the proposed relational schema. Every check returned its expected value.

## Repeat the two SQL edge cases

Use the same Workbench connection throughout. Run this setup on the seeded practice database.

```sql
USE day20_ecommerce;
START TRANSACTION;
INSERT INTO categories (category_id, category_name) VALUES (23001, 'Lab category');
INSERT INTO orders (order_id, customer_id, order_date, status)
VALUES (23001, 107, '2026-12-11', 'DELIVERED');
```

Run the three reports again. Then execute `ROLLBACK` in the same connection. The rollback was verified to remove both temporary rows.
