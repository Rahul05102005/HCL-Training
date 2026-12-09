# Views

A view gives a saved SELECT query a name. When a report reads `vw_order_summary`, MySQL joins orders with customers for the display name and left joins the line items. The total uses the quantity and recorded sale price on each line, so later catalogue price changes do not affect old orders. An order without items appears with a total of zero.

`CREATE OR REPLACE VIEW` creates the view or updates the saved definition when the report changes. The order summary uses grouping and aggregation, so changes to orders go through the underlying tables.

The order report exposes the customer name needed for the report. Email, employee details, and other unused columns are omitted. To enforce that boundary, give a reporting account SELECT access on the view and keep base-table access out of its grants. The view uses definer security, so the definer must retain the permissions required by the saved query.

SportX's match summary keeps fixtures visible before a venue, referee, or match result is available. Its LEFT JOINs are what allow the report to keep those fixtures in the schedule.
