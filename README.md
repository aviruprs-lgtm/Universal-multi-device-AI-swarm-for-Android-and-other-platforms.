# Universal Multi-Device AI Swarm

A universal, offline-first, multi-device AI inference system. Android is the first target; the architecture is designed to extend to desktop platforms.

## Project goals

- Run open-weight language models locally on supported devices.
- Pool compatible devices into a dynamic swarm with coordinator election, worker discovery, health checks and failover.
- Support heterogeneous hardware and multiple inference backends through adapters.
- Automatically resolve, install, validate and benchmark missing compatible runtime components where technically feasible.
- Cache model files locally and on user-authorized external/cloud storage for offline use.
- Provide a small bundled local assistant for setup guidance, diagnostics and orchestration.
- Never claim a model is supported until its model/backend/device combination passes validation.

## Engineering principles

1. **Evidence-based compatibility:** model metadata, runtime requirements, hardware capability and smoke-test results determine compatibility.
2. **Safe component management:** downloads are versioned and checksum-verified; installation and execution use explicit permissions and deterministic tooling.
3. **Offline-first:** cloud storage is a source and backup for weights, not assumed remote compute.
4. **Network-aware scheduling:** LAN is preferred; WAN distribution is used only when measured bandwidth and latency justify it.
5. **Graceful fallback:** local backend → compatible alternative backend → capable swarm worker → explicit blocker.
6. **Modular delivery:** inference engines and architecture adapters can be updated independently of the main application.

## Planned components

- Android application and local runtime manager
- Model catalogue, importer and metadata inspector
- Compatibility resolver and adapter registry
- Inference backend adapters (initial candidate: llama.cpp/GGUF)
- Device discovery, secure peer transport and swarm scheduler
- Model shard/cache manager with integrity verification
- Built-in lightweight assistant
- Cloud and USB storage connectors
- Automated Android build and test pipeline

## Important limitation

Universal model support is an engineering objective, not a claim that every model can run on every device. Hardware limits, unavailable operators, licensing, memory, thermal constraints and network conditions can make some configurations infeasible. The app must report these constraints accurately.

## Development status

**Stage:** repository initialisation and architecture baseline.

No inference backend, distributed execution engine or installable APK is considered complete until implemented, built and tested with recorded evidence.

## Repository layout

See `docs/ARCHITECTURE.md` and `docs/ROADMAP.md`.
