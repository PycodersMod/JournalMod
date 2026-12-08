# JournalMod v4.0.0 Release Validation

Date: 2026-12-08 (China Standard Time)

## Target

- Minecraft Java Edition 1.20.1
- Minecraft Forge 47.2.0
- Java 17

## Automated tests and build

Command run from `forge/1.20.1`:

```powershell
.\gradlew.bat test --rerun-tasks build --no-daemon
```

Result: `BUILD SUCCESSFUL`; 73 tests, 0 failures, 0 errors, and 0 skipped tests. `git diff --check` also passed.

The tests cover configuration parsing and examples, item names and NBT, Journal Book Space data isolation and persistence helpers, page ordering and image layout, progression generation and parent grouping, empty-award behavior, the white advancement background, resource loading, and dedicated-server class-loading boundaries.

## Forge client runtime acceptance

An isolated Forge 1.20.1 client and integrated server completed the v4 runtime acceptance harness. The result was `PASS`. The run loaded six configured advancement entries and verified that all six share the single `journalmod:root`; it also exercised Journal Book Space activation and persistence behavior, page recording and duplicate handling, milestone awards, the J-key GUI request, lowercase `pageid`, and configured dropped-item protection.

The generated advancement data and white background asset were present in the built mod resources. The exact runtime logs and world remain in the author's local test archive and are intentionally not included in this public repository.

## Artifact

- `journalmod-4.0.0.jar`
- SHA-256: `DB5C79B5119F8D8E19ADC95B42E9687AAC66D2882E7615BF72F8F98F4C1FDCEF`
- Size: 354,043 bytes
- Development acceptance harness classes are excluded from the distributable JAR.

This validation covers the Forge 1.20.1 target only; it does not claim support for other Minecraft versions or loaders.
