# Document Images

Use this reference when the requirement document contains code screenshots or image-only snippets.

## Preferred Order

1. Read copyable text first.
2. Export or extract text from the document if possible.
3. Inspect the relevant screenshots directly.
4. Cross-check the screenshot code against existing file names, identifiers, routes, and request fields in the codebase.

## Rules

- Treat OCR output as a hint, not as the final source of truth.
- Confirm exact endpoint names, field names, and validation expressions visually.
- If the screenshot is too small, blurry, cropped, or partially occluded, stop and ask for a clearer image.
- Do not silently "fix" screenshot code to a cleaner style. Follow the document unless it is clearly broken and the user permits deviation.

## What To Extract

- exact field names
- exact route paths
- exact method names
- exact validation expressions
- exact parameter order
- exact success and error behavior

## When To Escalate To The User

Ask the user for a clearer source when:

- one character changes meaning, such as `\d` vs `\\d`
- a field name may be misspelled
- a screenshot only shows part of a method
- the screenshot and surrounding document text conflict
