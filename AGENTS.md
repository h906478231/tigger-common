# AGENTS Guide for `tigger-common`

This guide is for coding agents operating in this repo.
It documents build/test commands and observed coding conventions.

## 1) Repo Overview
- Primary stack: Java 8 + Maven multi-module + Spring Boot ecosystem.
- Root aggregator: `pom.xml` (`cn.tigger:tigger-dependencies:1.0.0`).
- Modules included by root `pom.xml`:
  - `tigger-base-api`
  - `tigger-elasticsearch-api`
  - `tigger-redis-api`
  - `tigger-activemq-api`
  - `tigger-websocket-api`
  - `tigger-rocketmq-api`
  - `tigger-tool`
- Additional Maven projects (not listed in root `<modules>`):
  - `tigger-springboot`
  - `tigger-im`
  - `tigger-app`
  - `bom-dependencies`

## 2) Cursor/Copilot Rules
- `.cursorrules`: not present.
- `.cursor/rules/`: not present.
- `.github/copilot-instructions.md`: not present.
- No in-repo Cursor/Copilot instruction files are currently enforced.

## 3) Tooling and Prerequisites
- Build tool: Maven (`mvn`).
- Java target: 8 (`maven.compiler.source/target=8` in multiple modules).
- Maven wrapper (`mvnw`/`mvnw.cmd`) is not present.
- Some dependency/deploy settings reference private Nexus endpoints.

## 4) Build Commands

### Root-aggregated build
- Compile all root modules:
  - `mvn clean compile`
- Package all root modules:
  - `mvn clean package`

### Module-targeted build from repo root
- Build one module + dependencies:
  - `mvn -pl tigger-redis-api -am clean package`
  - `mvn -pl tigger-tool -am clean package`

### Standalone module build (not in root `<modules>`)
- `mvn -f tigger-springboot/pom.xml clean package`
- `mvn -f tigger-im/pom.xml clean package`

## 5) Test Commands

### Standard module/root tests
- Run tests for root-aggregated modules:
  - `mvn test`
- Run tests for one module:
  - `mvn -pl tigger-redis-api test`
  - `mvn -pl tigger-elasticsearch-api test`

### Standalone module tests
- `mvn -f tigger-springboot/pom.xml test`
- `mvn -f tigger-im/pom.xml test`

### Single-test execution (important)
- Single class in a module:
  - `mvn -pl tigger-redis-api -Dtest=RedisApiTest test`
- Single method in a module:
  - `mvn -pl tigger-redis-api -Dtest=RedisApiTest#getObj test`
- Single class in standalone module:
  - `mvn -f tigger-springboot/pom.xml -Dtest=SpiTest test`

### Test framework caveat
- Tests are mixed:
  - JUnit 5 (`org.junit.jupiter.api.Test`) in multiple modules.
  - JUnit 3 style (`TestCase`) still exists in `tigger-app`.
- If method-level selection fails in older tests, fallback to class or module level.

## 6) Lint/Format/Static Analysis
- No repo-wide lint profile/plugin was found (no root Checkstyle/Spotless/PMD setup).
- No dedicated formatting command is defined in this repo.
- Practical compile-only validation:
  - `mvn -q -DskipTests compile`

## 7) Runtime Commands (when module is an app)
- Spring Boot modules can typically run via:
  - `mvn -f tigger-springboot/pom.xml spring-boot:run`
  - `mvn -f tigger-tool/pom.xml -pl tool-batchjob spring-boot:run`
- Many modules are libraries/APIs and are not runnable applications.

## 8) Coding Style Conventions (Observed)

### Language and compatibility
- Keep new code Java 8 compatible unless module config is intentionally upgraded.

### Naming and package structure
- Packages are lowercase under `cn.tigger...`.
- Common class suffixes are used consistently:
  - `*Controller`, `*Service`, `*ServiceImpl`, `*Dao`/`*Mapper`
  - `*DTO`, `*VO`, `*Model`, `*Properties`, `*Config`, `*Exception`
- Enum constants are `UPPER_SNAKE_CASE`.

### Imports and formatting
- Import ordering is not fully uniform across modules.
- Keep the touched file's existing ordering; avoid reorder-only diffs.
- Prefer explicit imports; do not introduce wildcard imports in new code.
- Indentation is 4 spaces in Java files.

### Lombok usage
- Lombok is heavily used (`@Data`, `@Builder`, `@AllArgsConstructor`, `@NoArgsConstructor`, `@Slf4j`).
- Constructor injection often uses `@AllArgsConstructor` + `final` fields.
- Follow the local class style (Lombok-heavy classes should stay Lombok-heavy).

### Logging
- Logging is SLF4J via Lombok `@Slf4j`.
- Use parameterized logs (`log.info("key: {}", value)`).

### Null checks and guards
- Both `null == x` and `x == null` appear; style is mixed.
- Match local style in the file you edit.
- Keep guard-clause behavior and early-return semantics.

### Error handling
- Runtime/domain exceptions are common (`ResException`, `LoginException`, `RuntimeException`).
- Service code tends to fail fast with explicit `throw new ...`.
- Do not swallow exceptions silently.

### Spring/MyBatis patterns
- Controllers commonly return `ResponseEntity<...>`.
- Transactions use `@Transactional(rollbackFor = Exception.class)` where needed.
- MyBatis-Plus usage is common (`BaseMapper`, `ServiceImpl`, `LambdaQueryWrapper`).

### Comments and docs
- Many files use Chinese Javadoc/comments.
- Keep language consistent with the touched module/file.
- Add comments only for non-obvious behavior.

## 9) Agent Working Rules for This Repo
- Make minimal, focused diffs.
- Avoid refactoring unrelated files while fixing bugs.
- Respect module boundaries (root-aggregated vs standalone modules).
- Validate at least compile/test scope for changed modules before finishing.
- If you add/modify a workflow command, update this file.

## 10) Evidence Base (files inspected)
- `pom.xml`
- `tigger-base-api/pom.xml`
- `tigger-tool/pom.xml`
- `tigger-springboot/pom.xml`
- `tigger-im/pom.xml`
- `tigger-app/pom.xml`
- `tigger-springboot/src/main/java/cn/tigger/boot/controller/CustomerController.java`
- `tigger-im/src/main/java/cn/tigger/im/service/impl/UserServiceImpl.java`
- `tigger-im/src/main/java/cn/tigger/im/core/exception/ResException.java`
- `tigger-redis-api/src/test/java/cn/tigger/redis/RedisApiTest.java`
- `tigger-app/src/test/java/cn/tigger/AppTest.java`
