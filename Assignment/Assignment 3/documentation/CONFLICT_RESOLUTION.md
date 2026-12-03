# Conflict Resolution

## Why the conflict happened

Both feature branches started from the same commit and changed the same line in the same shared file. Git could not safely decide which version should win, so it stopped the merge and marked the file as conflicted.

## Conflicting edits and resolution

The actual branch-specific edits, Git conflict markers, and final resolved source are recorded here after the conflict is created and resolved. The resolution keeps the intended application behavior and removes all conflict markers.

See `COMMAND_OUTPUT.md` for the real merge output and status from Git.
