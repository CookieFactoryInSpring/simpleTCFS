# Known Limitations and Production Considerations

This repository is a teaching example. Its implementation deliberately keeps a
number of concerns visible and approachable, rather than providing a production
ready commerce system. The following limitations are known and should be
addressed before adapting the code for a real deployment.

## Authentication and Docker exposure

The Docker Compose deployment exposes the backend and bank service without an
authentication or authorization mechanism. This is convenient for the CLI and
for inspecting the REST API during the course, but it must not be used for
publicly reachable services.

A production deployment should authenticate callers, authorize access to each
customer's data, and expose only the services that must be reachable from
outside the private deployment network. In particular, the bank service should
normally be an internal dependency rather than a published host port.

## PostgreSQL data durability

The Compose PostgreSQL service has no persistent volume. Its data is therefore
lost whenever its container is removed, for example after `docker compose down`.
This makes the examples reproducible from a clean state, but it is not a
durable database setup.

A production deployment needs a persistent volume or managed database storage,
backups, restore procedures, and schema migrations.

## Credit-card data

The example stores the credit-card number as plain text in `Customer` and
passes it through application DTOs. This is intentionally simple for the
payment demonstration, but real cardholder data must not be handled this way.

A production system should delegate card collection to a PCI-compliant payment
provider and store only a provider token and any strictly necessary masked
metadata. Card numbers must not be returned by general customer endpoints or
written to application logs.

## Payment consistency and bank availability

`Cashier` calls the external bank before the local order transaction is safely
committed. A failure after a successful charge can therefore leave a payment
without its corresponding order; retrying the request could charge the
customer again. `BankProxy` also has no explicit connection or read timeout,
so an unavailable bank can keep requests and database transactions waiting for
too long.

A production implementation needs idempotency keys for payment requests,
explicit HTTP timeouts, and a resilience policy such as bounded retries and a
circuit breaker. Consistency between the local order and an external payment
usually requires an outbox/Saga-style workflow or a compensating refund,
rather than relying on a single local JPA transaction.

## Monetary values

Cookie prices and order prices use `double`. Binary floating-point arithmetic
can introduce rounding errors, which is unsuitable for amounts charged to a
customer.

Use `BigDecimal` with an explicit scale and rounding policy, or a dedicated
money type, throughout price calculation, persistence, and payment DTOs.

## Eager cart loading

`Customer.cart` is deliberately declared with `FetchType.EAGER` to provide an
example of an eager JPA relationship. It also means that queries which only
need customer identity or profile information may load carts unnecessarily and
can create N+1 query patterns when listing customers.

In a production-oriented model, make the cart lazy by default and use a
repository method with an `@EntityGraph` (or a dedicated DTO query) only for
operations that actually need the cart. The cart must then be initialized
inside the service transaction before it is serialized.

## Concurrent customer registration

`CustomerRegistry` first checks whether a name exists and then inserts the new
customer. Two concurrent transactions can both observe that the name is absent
before one of their inserts is rejected by the database unique constraint.

The database constraint remains the authoritative protection. The application
should translate the resulting `DataIntegrityViolationException` into the same
`409 Conflict` response as the ordinary duplicate-name path, without exposing
database details to the caller.
