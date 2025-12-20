# Contributing to NoSQL Database Implementation

Thank you for contributing! This document provides guidelines for maintaining code quality and consistency.

## Build Requirements

- **Java 17+** (JDK 17 or later)
- **Maven 3.9+**
- **Python 3.x** (for tooling scripts)

## Before You Commit

Run the quality gate script to ensure your changes build correctly:

```bash
python3 tools/validate_build.py
```

This verifies:
- Maven clean succeeds
- Code compiles without errors
- JAR packaging works

## Code Style

### Java
- Use meaningful variable and method names
- Keep methods focused (single responsibility)
- Validate all external inputs (environment variables, API parameters)
- Handle errors explicitly - avoid silent failures
- Follow existing patterns in the codebase

### Configuration
- All runtime configuration comes from environment variables
- Provide sensible defaults
- Validate all config values at startup (fail-fast)
- Document new environment variables in README

### Error Handling
- Use `ErrorResponse` utility for consistent API error responses
- Return appropriate HTTP status codes:
  - 400 for client errors (validation failures)
  - 404 for not found
  - 500 for server errors
- Include descriptive error messages

## Commit Messages

Use descriptive commit messages with format:

```
<type>(<scope>): <subject>

<body explaining WHY the change was made>
```

Types: `fix`, `safety`, `refactor`, `structure`, `tooling`, `policy`, `docs`, `chore`

Example:
```
safety(api): add validation for student ID parameter

API endpoints must validate untrusted input before database queries.
This prevents potential abuse from malformed or malicious IDs.
```

## Pull Requests

- Keep PRs focused on a single logical change
- Update documentation if you change behavior
- Ensure all quality gates pass
- Describe WHAT changed and WHY

## Adding Dependencies

- Avoid adding new dependencies unless necessary
- Justify why existing libraries can't solve the problem
- Check dependency licenses for compatibility
- Update pom.xml with specific versions (avoid version ranges)

## Project Structure

```
dbms-nosql/
├── src/main/java/app/
│   ├── Main.java           # Entry point, routing
│   ├── config/             # Configuration loading
│   ├── model/              # Domain models
│   ├── store/              # NoSQL store implementations
│   └── util/               # Shared utilities
├── pom.xml                 # Maven dependencies
└── README.md               # User documentation

tools/                      # Python automation scripts
```

## Testing

Currently no automated tests exist. When adding functionality:
- Manually test all code paths
- Verify error handling with invalid inputs
- Check behavior with missing environment variables
- Test with actual NoSQL stores when possible

## Questions?

Open an issue for clarification on contributing guidelines.
