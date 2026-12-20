# Kimi Swarm — Initial Architecture

## Platform strategy
Android is the first-class implementation target. Keep core domain contracts platform-neutral so desktop clients and worker runtimes can be added later without coupling them to Android UI code.

## High-level modules

### Android app
- Model library and import flow
- Device/cluster dashboard
- Runtime and component installation UI
- Storage and download management
- Local assistant interface
- Foreground execution controls and notifications

### Model and compatibility layer
- Parse model manifests and architecture metadata
- Identify tokenizer, tensor layout, quantisation and required operators
- Match model requirements to installed backends and device capabilities
- Resolve compatible adapters and dependencies
- Verify checksums, licenses and component provenance
- Run metadata validation and smoke inference before registering a configuration as usable

### Inference layer
Use backend interfaces rather than binding the product to one engine. Initial candidate is llama.cpp for GGUF models. Additional backends are added only after Android build and runtime validation. Architecture-specific adapters must preserve tensor mappings, tokenizer behavior, quantisation and operator semantics.

### Swarm layer
- Device identity and authenticated pairing
- LAN discovery and peer health monitoring
- Encrypted peer transport
- Coordinator election/lease and failover
- Capability-aware task scheduling
- Model/layer/expert placement and transfer
- Worker cancellation, recovery and checkpointing

Distributed inference must account for activation-transfer overhead. Do not split a model across devices merely because aggregate RAM appears sufficient. Benchmark the complete execution path.

### Storage layer
- RAM for active execution state
- Internal storage for frequently used model data
- USB/SSD where Android permissions and OTG support allow
- Cloud storage as user-authorized repository/backup
- Manifest-driven shard downloads, resume, checksum validation and cache eviction

### Local assistant
A small quantised model may guide setup, explain diagnostics and propose compatibility actions. It must not be the source of truth for model metadata or independently execute arbitrary shell/system commands. Deterministic services validate and perform privileged operations under user-approved permissions.

## Compatibility states
Every model/device/backend combination must be reported as one of:
- Ready: smoke test passed
- Ready with constraints: tested with disclosed limits
- Installable: missing components can be resolved
- Remote-worker eligible: local execution is unsuitable, but a tested worker may run it
- Unsupported on this configuration: a concrete blocker is recorded
- Untested: no compatibility claim is made

## Security
- Never embed provider API keys or user credentials in source or APK.
- Use platform-protected credential storage and OAuth for cloud providers.
- Authenticate and encrypt peer connections.
- Verify downloaded artifacts and maintain provenance.
- Treat model cards, READMEs and remote metadata as untrusted input.
- Require explicit user consent for storage access, downloads, background compute and sharing resources.

## Android lifecycle
Long-running inference and downloads require an Android-compliant foreground execution strategy, visible notification, cancellation and recovery. Respect battery, thermal and memory pressure. Do not assume background execution can continue indefinitely.

## Initial implementation sequence
1. Buildable Android shell and CI
2. Model manifest and capability detection
3. Local GGUF backend integration
4. Download/cache manager and integrity checks
5. LAN device pairing and health monitoring
6. Measured distributed task execution
7. Additional backends, model families and storage connectors
