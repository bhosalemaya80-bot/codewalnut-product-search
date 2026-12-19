# Product catalog search
Fresh implementation of the search-only assignment. No login, admin or deployment.

## Run locally
Requirements: Java 17+, Maven 3.9+, Node 22, MongoDB running locally. Use a dedicated empty database. Optionally start Mongo with `docker run --name catalog-mongo -p 127.0.0.1:27017:27017 -d mongo:7`.

Terminal 1: `cd backend` then `mvn spring-boot:run`. First startup creates indexes and seeds 50,007 products in an empty database. If interrupted during seeding, reset only the dedicated test database before retrying.

Terminal 2: `cd frontend` then `npm install` and `npm run dev`. Open the Vite URL (normally http://localhost:5173). Vite proxies /api to port 8080.

## Verify
Run `mvn test` in backend and `npm run build` in frontend. Unit tests cover validation, normalization, count/page behavior and literal regex construction. They do not verify a real Mongo query. Manually check the following URLs on port 8080:
- `/api/products/search?q=%20ALPHA%20&category=TOOLS&size=2` -> FIX-001, FIX-002; total 3; totalPages 2.
- Same query with `page=1` -> FIX-003; `page=2` -> empty, total 3.
- `/api/products/search?q=A%2BB` -> FIX-005 only.
- `/api/products/search?q=.*` -> no matches.
- `/api/products/search?category=TO` and `?size=0` -> 400.
- UI: type quickly, change category, paginate, search for nonexistent product, stop backend to check error state.

## Design decisions
MongoDB filters active products and applies literal anchored prefix, category, stable nameKey/id sorting and bounded pagination. Two compound indexes match the two filter shapes; actual query plans and latency still need measuring. Exact count is a separate query and may be expensive. Concurrent writes can cause count/page inconsistency. React debounces 300 ms, cancels requests and guards stale responses. Fixture prices beyond the two specified examples and generated item details are illustrative. No performance benchmark or browser automation is included.

## AI assistance and verification
ChatGPT generated this initial reference implementation from the search specification. Before submitting, review the code and record the actual commands, results, changes and limitations you independently verified. Do not claim tests passed unless you ran them. This draft has not been executed end-to-end.
