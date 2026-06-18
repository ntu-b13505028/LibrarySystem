# AGENTS.md

## Project
Java library management system for an OOP course project.

## Environment
- IDE: Eclipse
- Language: Java
- Database: MySQL
- OS: Windows

## Current status
- Database `library_system` already exists
- Tables created: users, books, borrow_records
- JDBC connection test already works
- Project is a plain Eclipse Java project

## Project structure
- `src/`: Java source files
- `lib/`: external jars
- `data/`: provided JSON seed data
- `bin/`: compiled output

## Constraints
- Use plain Java + JDBC
- Keep code simple and easy to explain in class
- No Spring or heavy frameworks
- Prefer student-friendly structure

## Next tasks
1. Import `Users.json`
2. Import `Books.json`
3. Import `Borrow_records.json`
4. Then build DAO and GUI