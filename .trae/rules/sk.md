---
name: strict-doc-implementer
description: Strict document-driven implementation and bug fixing for existing codebases. Use when the user provides requirement documents, screenshots, course handouts, or step-by-step specs and explicitly wants the code changed to match the documents with minimal deviation, no optimization, and no extra refactoring. Especially use when document code is embedded in images, when external setup or downloads must be left to the user, or when the user wants approval checkpoints between phases.
---

# Strict Doc Implementer

Follow this workflow when the user wants the code to match a document exactly.

## Core Rules

- Treat the document as the source of truth. Do not optimize, redesign, or refactor unless the document explicitly requires it.
- Change the minimum number of files and lines needed to make the code match the document.
- Do not take over user-owned actions such as downloading software, installing dependencies, starting middleware, changing IDE settings, or modifying system configuration unless the user explicitly asks.
- If an environment issue blocks progress, stop and tell the user exactly what they need to do. Do not work around it with unrelated code changes.
- Preserve unrelated user changes already present in the worktree.
- If any document detail is unreadable or ambiguous, say so and ask for a clearer source instead of guessing.

## Phased Workflow

### Phase 1: Read Before Editing

1. Inspect the relevant code first.
2. Extract the document requirements before making any patch.
3. Build a concrete checklist from the document:
   - page fields and interactions
   - request and response fields
   - validation rules
   - endpoint paths
   - execution order
   - success and failure behavior

If the user asked to supervise each step, stop here and present:

- confirmed requirements from the document
- files that appear relevant
- files you expect to change
- the smallest next edit set

Do not edit until the user approves the next step.

### Phase 2: Handle Image-Based Code Carefully

- Prefer copyable text from `docx`, `pdf`, or plain text attachments.
- For legacy `.doc` or image-heavy documents, extract what text you can, then inspect screenshots directly.
- Cross-check image code with surrounding text and existing identifiers in the codebase.
- If OCR output is partial, use it only as a hint and confirm the exact code visually.
- If one or two characters remain uncertain, stop and ask for a clearer screenshot.

See [doc-images.md](references/doc-images.md) when the document contains screenshot-only code.

### Phase 3: Edit in Small, Reviewable Units

- Edit only one bounded area at a time when the user wants supervision.
- Before each edit batch, state exactly what you are about to change.
- After each edit batch, summarize:
  - files changed
  - behavior fixed
  - anything intentionally left untouched

If the user wants step-by-step control, stop after each bounded edit batch and wait for approval before moving on.

### Phase 4: Verify Without Taking Over User-Owned Setup

- Run local verification that stays within the repository when possible, such as build, compile, lint, or unit tests.
- Do not install missing tools or start external services unless the user explicitly asks.
- If verification depends on services like Redis, MySQL, or a browser driver, report the exact prerequisite and the exact check you could run after the user completes it.

## Resume Behavior

When resuming after an interruption, begin by restating:

- the last confirmed document requirements
- the files already changed
- the smallest next step still pending

If the user wanted supervision, do not skip ahead to later phases on resume.

## Checkpoint Format

Use this short format at each pause:

- `Confirmed from doc:`
- `Next files to touch:`
- `Minimum change set:`
- `What I will not change:`
- `User action required:`

See [checkpoints.md](references/checkpoints.md) for examples.
