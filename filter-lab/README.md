# filter-lab (STARTER) — JPA Specification practice

1. IntelliJ: File > Open... > select this folder's `pom.xml` > Open as Project
2. Project SDK: Java 17 or newer (File > Project Structure > Project)
3. Wait for Maven to download dependencies (progress bar at the bottom)
4. Run `FilterLabApplication` -> http://localhost:8080/api/v1/products
5. H2 console: http://localhost:8080/h2  (JDBC URL: jdbc:h2:mem:filterlab, user: sa, no password)

Exercises: fill every `// TODO ExN` in
- `specification/ProductSpecifications.java` (Ex0-8, Ex10)
- `service/ProductService.java` (Ex9)

Check: right-click `src/test/java` > Run 'All Tests'. All green = done.
