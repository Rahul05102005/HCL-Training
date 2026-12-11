# SQL reporting requirements

Use the Day 20 e-commerce schema and its original sample data. All three reports use delivered orders as the definition of realized sales.

## 1. Customer order summary

Show each customer's delivered order count and spending, including customers with zero deliveries. A delivered order with no lines counts as one order with zero spending. The delivered order totals calculated from the seed are 1001 = 1250, 1002 = 170, 1003 = 1400, 1005 = 190, 1006 = 180, and 1009 = 255.

| Customer ID | Expected count | Expected spending |
| --- | ---: | ---: |
| 101 | 2 | 1420.00 |
| 102 | 1 | 1400.00 |
| 103 | 2 | 445.00 |
| 104 | 1 | 180.00 |
| 105, 106, 107, 108 | 0 each | 0.00 each |

## 2. Category revenue

Show every category. Calculate revenue using the quantity and sale price recorded on the order line. An unused category should appear with zero revenue.

| Category | Delivered line values | Expected revenue |
| --- | --- | ---: |
| Electronics | 1200 + 50 + 1200 + 200 + 200 | 2850.00 |
| Books | 90 + 55 | 145.00 |
| Home and Kitchen | 80 + 160 | 240.00 |
| Sports | 30 + 150 + 30 | 210.00 |

The water bottle's supplier is NULL. Its delivered line still contributes 30.00 to Sports.

## 3. High-value categories

Compare categories using average delivered **line value**. A single order can contain several categories, so each line contributes to its own category. Show averages strictly above 120.00.

Electronics averages 2850 / 5 = 570.00, Books averages 145 / 2 = 72.50, Home and Kitchen averages 240 / 2 = 120.00, and Sports averages 210 / 3 = 70.00. Only Electronics should appear. The exact-threshold and no-sales categories should be absent.
