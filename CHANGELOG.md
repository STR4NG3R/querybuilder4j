# Changelog

All notable changes to querybuilder4j are documented here. The section of each version is also
used as the notes of its GitHub Release.

## [1.4.0] - 2026-12-18

### Added

- Shortcuts for a criteria with one parameter or none, on every builder:
  `where(criteria, name, value)`, `where(criteria)`, `andWhere(criteria, name, value)`,
  `andWhere(criteria)`, and the same for `having` / `andHaving` on `Selector`. They build exactly
  the same SQL and parameters as the lambda form, and a `Collection` value still expands to one
  placeholder per element.
- GitHub Actions workflow that tests, builds the jar, sources and javadoc, and publishes the
  GitHub Release (with the tag) when the version in `pom.xml` has no tag yet.

## [1.3.0] - 2026-11-12

### Added

- Keyset (cursor) pagination: `Selector.keyset(...)`, `clearKeyset()` and `getOrderColumns()`.
- `Order` enum (`Order.ASC` / `Order.DESC`) for `orderBy`.

## [1.2.3] - 2026-09-18

### Added

- `Selector.getTableNames()`, to resolve per-table metadata.

## [1.2.2] - 2026-09-18

### Added

- `Delete.getBaseTableName()`, to resolve the table without parsing aliases.

## [1.2.1] - 2026-09-18

### Added

- Per-table soft-delete columns in `Selector`.

[1.4.0]: https://github.com/STR4NG3R/querybuilder4j/releases/tag/1.4.0
[1.3.0]: https://github.com/STR4NG3R/querybuilder4j/releases/tag/1.3.0
[1.2.3]: https://github.com/STR4NG3R/querybuilder4j/releases/tag/1.2.3
[1.2.2]: https://github.com/STR4NG3R/querybuilder4j/releases/tag/1.2.2
[1.2.1]: https://github.com/STR4NG3R/querybuilder4j/releases/tag/1.2.1
