# Project Directory Reorganization Design

## Goal

Reorganize the repository into clear frontend, backend, database, and
documentation areas without changing application behavior or disturbing
existing uncommitted feature work.

## Target Structure

```text
gxTravel/
|-- frontend/        # Vue 3 and Vite application
|-- backend/         # Spring Boot application
|-- database/        # Database schema and migration SQL
|-- docs/            # Project documentation and design records
|-- .github/         # Repository automation
|-- .gitignore
|-- README.md
`-- CLAUDE.md
```

## Move Mapping

| Current path | Target path |
| --- | --- |
| `guangxi-client/` | `frontend/` |
| `guangxi-travel/` | `backend/` |
| `forum_tables.sql` | `database/forum_tables.sql` |
| `forum_tables_simple.sql` | `database/forum_tables_simple.sql` |

The internal directory structures of the Vue and Spring Boot projects remain
unchanged.

## Repository Documentation

Add or update the root README so it identifies the frontend and backend
technology stacks and provides commands that run from the new paths.

Update repository-level documentation or configuration that explicitly
references `guangxi-client` or `guangxi-travel`. Application source references
are changed only when they contain a real filesystem dependency on an old
path.

## Generated and Temporary Files

The following files are not application source and will not be moved as part
of the source layout:

- `frontend/node_modules/`
- `frontend/dist/`
- `backend/target/`
- Frontend and backend `*.log` files
- JVM crash logs such as `hs_err_pid*.log`
- Temporary screenshots and generated visual test artifacts

Relevant ignore rules will be added or updated. Existing tracked artifacts
will be reviewed before removal so that user-owned files are not deleted
accidentally.

## Change Safety

- Preserve all current uncommitted source changes during directory moves.
- Do not restore files already deleted in the working tree.
- Do not refactor Java, Vue, SQL, or application behavior.
- Do not change dependency versions.
- Keep IDE-specific directories out of the logical project structure.

## Verification

After reorganization:

1. Confirm Git recognizes the project moves and retains current modifications.
2. Search maintained files for stale references to the old directory names.
3. Install or verify frontend dependencies and run the frontend build.
4. Run the backend Maven test or package command.
5. Verify the documented startup commands use `frontend/` and `backend/`.

## Success Criteria

- Frontend source is under `frontend/`.
- Backend source is under `backend/`.
- SQL files are under `database/`.
- Documentation is under `docs/`.
- Existing uncommitted work is preserved.
- Frontend and backend verification commands complete successfully, or any
  pre-existing failure is recorded with its exact cause.
