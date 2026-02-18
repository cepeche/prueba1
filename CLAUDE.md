# CLAUDE.md

This file provides guidance for AI assistants (Claude and others) working in the `cepeche/prueba1` repository.

## Repository Overview

**Name:** prueba1
**Owner:** cepeche
**License:** MIT
**Created:** 2014

This is a minimal repository currently containing only a `LICENSE` and a stub `README.md`. It has a single commit and no application code yet. This document captures the current state and establishes conventions for future development.

## Current Repository Structure

```
prueba1/
├── LICENSE       # MIT License (copyright cepeche, 2014)
├── README.md     # Project title stub ("prueba1")
└── CLAUDE.md     # This file
```

## Development Workflow

### Branches

- `master` — the main stable branch
- Feature branches should be created from `master` using a descriptive name, e.g., `feature/add-authentication` or `fix/login-bug`

### Git Conventions

- Write clear, imperative commit messages (e.g., `Add user authentication`, `Fix login redirect bug`)
- Keep commits focused and atomic — one logical change per commit
- Do not commit generated files, build artifacts, or secrets
- Always push to the designated feature branch; never push directly to `master` without a pull request review

### Making Changes

1. Ensure you are on the correct branch before making any changes
2. Read existing files before modifying them
3. Prefer editing existing files over creating new ones
4. Delete unused code rather than commenting it out or leaving dead stubs

## Code Conventions (to be established as the project grows)

Since the repository has no application code yet, the following are placeholder guidelines to fill in as the project takes shape:

- **Language / Framework:** To be determined
- **Formatting:** Follow the language's standard formatter (e.g., Prettier for JS/TS, Black for Python, gofmt for Go)
- **Testing:** Add tests alongside new features; all tests must pass before merging
- **Linting:** Address all linter warnings before committing
- **Dependencies:** Document new runtime dependencies in the appropriate manifest file (e.g., `package.json`, `requirements.txt`, `go.mod`)

## What AI Assistants Should Know

- This repo is in an early/empty state — treat any structural decisions as foundational and document them here as they are made
- Do not assume a tech stack; check for manifest files (`package.json`, `Cargo.toml`, `pyproject.toml`, etc.) before making language-specific assumptions
- The README is currently a stub — update it alongside any meaningful change to the project
- MIT License applies to all code added to this repository

## Updating This File

Keep `CLAUDE.md` up to date whenever:
- A new tech stack, framework, or major dependency is introduced
- Build, test, or lint commands are established
- Project structure changes significantly
- New conventions or workflows are adopted
