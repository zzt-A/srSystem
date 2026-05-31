# Checkpoints

Use checkpoints when the user wants to supervise the work phase by phase.

## Phase 1: Understanding Checkpoint

- `Confirmed from doc:` concise checklist of requirements already verified
- `Next files to touch:` only the files likely to change next
- `Minimum change set:` the smallest patch you plan to make next
- `What I will not change:` nearby files or behaviors that will stay untouched
- `User action required:` `none` or one explicit action

## Phase 2: Post-Edit Checkpoint

- `Changed files:` exact files edited
- `Behavior fixed:` what now matches the document
- `Still pending:` anything intentionally not done yet
- `Next smallest step:` one bounded follow-up step
- `User action required:` `none` or one explicit action

## Phase 3: Verification Checkpoint

- `Checks run:` build, compile, tests, or manual checks completed
- `Checks blocked:` any check blocked by environment
- `Why blocked:` exact missing prerequisite, such as Redis not running
- `User action required:` exact command or action for the user

## Resume Rule

After an interruption, restate the last approved checkpoint before continuing. Do not infer approval for the next phase.
