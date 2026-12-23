# Decrypted artifacts

Extracted from `WiHacker.apk` for analysis. Not used at build time; the app
module ships the original encrypted assets instead.

| File | Origin | SHA-256 |
|---|---|---|
| `payload.apk` | `assets/nLrjFex5/…/4UVK0aXdX7` after header strip + SHA-256-XOR decrypt | `38370AC3…6E1B0C` (inner `classes.dex`) |
| `payload-classes.dex` | `classes.dex` inside `payload.apk` | `38370AC38D6DA0A0492B4F6033183CAEA2EDF86606D2B6BBEE590BF78A6E1B0C` |
| `libnative-arm64.so` | `assets/n_7ff5c1a1_64` after rolling-XOR decrypt | `78AEFE16D6EBFA83D43F92A40BFEB2688047C441734E3ED92A1B31A28D97F4DE` |
| `libnative-arm.so` | `assets/n_7ff5c1a1_32` after rolling-XOR decrypt | `14CAE9EA1A212F1E7CEA8EC78240EE8C90F0835D53DCD11E6DF6428BAF458D4F` |
| `config.bin` | `assets/data/config.bin` | `375E8044C3749856A57437D6B2DAA7F050F6600F44C1AC276217043115A17CC8` |

Notes:

- The two libraries are AArch64 and ARMv7 respectively — the sample ships no
  x86/x86_64 builds.
- `config.bin` is encrypted with a key derived at runtime; it does not decode
  with the loader's rolling table or any single-byte key. The reconstruction
  treats it as opaque and falls back to compiled-in defaults.
- `payload.apk` is a valid ZIP and can be opened directly with jadx.
