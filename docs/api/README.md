# API documentation

Human-readable API docs live in this directory. The OpenAPI contracts in
[`contracts/`](../../contracts/) are the source of truth; `contract-generator`
owns them. `api-documenter` writes these docs from the contract and code, and
reports drift instead of changing the contract.

| Context | Contract (when present) | Human doc | Status |
| ------- | ----------------------- | --------- | ------ |
| products | `contracts/products.yaml` | `products.md` | available |
| auth | `contracts/auth.yaml` | `auth.md` | pending |
| payments | `contracts/payments.yaml` | `payments.md` | pending |

Contracts and docs are created when the service API exists; do not add
placeholder contracts or documents.

When an API changes:

1. `contract-generator` updates `contracts/<context>.yaml`.
2. `api-documenter` updates `docs/api/<context>.md` from that contract.

Do not duplicate full schemas here. Link to the contract and document only the
integration details a reader needs.
