# Project Directory Reorganization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Move the Vue frontend, Spring Boot backend, and SQL files into clear top-level directories while preserving all current work.

**Architecture:** Keep both applications internally unchanged and rename only their repository-level directories. Update active repository documentation and executable path configuration, while leaving historical plans and specifications unchanged as records of their original context.

**Tech Stack:** Git, PowerShell, Vue 3/Vite, Spring Boot/Maven

---

### Task 1: Capture the Working Tree Baseline

**Files:**
- Inspect: repository working tree

- [ ] **Step 1: Save the current status for comparison**

Run:

```powershell
git status --short
git diff --stat
```

Expected: existing forum, frontend, and backend work is visible before any move.

- [ ] **Step 2: Confirm destination directories do not exist**

Run:

```powershell
Test-Path frontend
Test-Path backend
Test-Path database
```

Expected: `False`, `False`, and `False`.

### Task 2: Move the Top-Level Projects and SQL Files

**Files:**
- Move: `guangxi-client/` to `frontend/`
- Move: `guangxi-travel/` to `backend/`
- Move: `forum_tables.sql` to `database/forum_tables.sql`
- Move: `forum_tables_simple.sql` to `database/forum_tables_simple.sql`

- [ ] **Step 1: Resolve and validate source and destination paths**

Run:

```powershell
$root = (Resolve-Path '.').Path
$frontendSource = (Resolve-Path 'guangxi-client').Path
$backendSource = (Resolve-Path 'guangxi-travel').Path
if ($frontendSource -notlike "$root\*" -or $backendSource -notlike "$root\*") {
    throw 'Source paths are outside the workspace.'
}
if (Test-Path 'frontend' -or Test-Path 'backend' -or Test-Path 'database') {
    throw 'A destination path already exists.'
}
```

Expected: command completes without output.

- [ ] **Step 2: Rename the application directories**

Run:

```powershell
Move-Item -LiteralPath 'guangxi-client' -Destination 'frontend'
Move-Item -LiteralPath 'guangxi-travel' -Destination 'backend'
```

Expected: `frontend/package.json` and `backend/pom.xml` exist.

- [ ] **Step 3: Create the database directory and move SQL files**

Run:

```powershell
New-Item -ItemType Directory -Path 'database'
Move-Item -LiteralPath 'forum_tables.sql' -Destination 'database/forum_tables.sql'
Move-Item -LiteralPath 'forum_tables_simple.sql' -Destination 'database/forum_tables_simple.sql'
```

Expected: both SQL files exist under `database/`.

### Task 3: Update Active Repository Metadata

**Files:**
- Create: `.gitignore`
- Create: `README.md`
- Modify: `CLAUDE.md`
- Modify: `.claude/settings.json`
- Modify: `.claude/settings.local.json`
- Modify: `.claude/skills/amap-skill/SKILL.md`

- [ ] **Step 1: Add repository-wide generated-file ignores**

Create `.gitignore` with:

```gitignore
# Build output and dependencies
**/node_modules/
**/dist/
**/target/

# Runtime logs and crash reports
*.log
hs_err_pid*.log

# IDE state
.idea/
**/.idea/

# OS metadata
.DS_Store
Thumbs.db
```

- [ ] **Step 2: Add root project documentation**

Create `README.md` documenting:

```markdown
# Guangxi Travel

Full-stack Guangxi travel management application.

## Project Structure

- `frontend/` - Vue 3, Vite, and Element Plus client
- `backend/` - Spring Boot and MyBatis API
- `database/` - MySQL schema and supporting SQL
- `docs/` - Design and implementation documentation

## Start the Frontend

```powershell
cd frontend
npm install
npm run dev
```

## Start the Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend requires Java 17+, MySQL 8, and the local values configured in
`backend/src/main/resources/application.properties`.
```

- [ ] **Step 3: Replace active path references**

In current repository instructions and executable tool configuration:

```text
guangxi-client -> frontend
guangxi-travel -> backend
```

Do not rewrite historical files under `docs/superpowers/plans/` or
`docs/superpowers/specs/`.

- [ ] **Step 4: Check formatting**

Run:

```powershell
git diff --check
```

Expected: no whitespace errors.

### Task 4: Verify the Reorganized Repository

**Files:**
- Verify: `frontend/`
- Verify: `backend/`
- Verify: `database/`
- Verify: active repository metadata

- [ ] **Step 1: Confirm the target structure**

Run:

```powershell
Get-ChildItem -Force | Select-Object Name,Mode
Test-Path 'frontend/package.json'
Test-Path 'backend/pom.xml'
Test-Path 'database/forum_tables.sql'
Test-Path 'database/forum_tables_simple.sql'
```

Expected: all four path checks return `True`; old application directories are absent.

- [ ] **Step 2: Confirm active old-path references are gone**

Run a text scan over `CLAUDE.md`, `.claude/`, `.github/`, `README.md`,
`frontend/README.md`, and active configuration files.

Expected: no actionable reference to `guangxi-client` or `guangxi-travel`.
Historical documentation and Maven artifact names are allowed.

- [ ] **Step 3: Build the frontend**

Run:

```powershell
npm run build
```

Working directory: `frontend/`

Expected: Vite exits with code `0`.

- [ ] **Step 4: Test the backend**

Run:

```powershell
.\mvnw.cmd test
```

Working directory: `backend/`

Expected: Maven exits with code `0`, or an existing environment-dependent
failure is recorded without modifying application behavior.

- [ ] **Step 5: Compare Git state with the baseline**

Run:

```powershell
git status --short
git diff --stat
git diff --check
```

Expected: Git reports directory renames where possible, current feature edits
remain present under their new paths, and no whitespace errors are introduced.
