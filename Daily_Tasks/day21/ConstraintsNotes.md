# Constraints

| Rule | SQL example | Why it helps |
| --- | --- | --- |
| PRIMARY KEY | `PRIMARY KEY (customer_id)` | Each customer has a distinct ID, even when two customers share a name. |
| FOREIGN KEY | `FOREIGN KEY (customer_id) REFERENCES customers (customer_id)` | Each order belongs to a customer who exists. |
| UNIQUE | `UNIQUE (email)` | Two customers cannot use the same email address. |
| CHECK | `CHECK (stock_quantity >= 0)` | The catalogue cannot show negative stock. |
| NOT NULL | `customer_name VARCHAR(100) NOT NULL` | Every customer needs a name. The new check also rejects empty names and names made only of spaces. |
| DEFAULT | `ALTER COLUMN status SET DEFAULT 'PENDING'` | An order starts as pending when its status is omitted. An explicit NULL still fails the existing NOT NULL rule. |

## What happens when a parent is deleted?

- **CASCADE** makes sense for line items that belong to one order. Deleting the order also deletes its items.
- **SET NULL** keeps products in the catalogue when a supplier is removed. It works because the product's supplier field allows NULL.
- **RESTRICT** blocks deletion of a customer while an order still points to that customer.

Day 21 replaces three existing foreign keys to make these actions explicit. Existing primary keys, unique constraints, and other business checks are reused. In SportX, the new standings check keeps played matches equal to wins, draws, and losses combined.
