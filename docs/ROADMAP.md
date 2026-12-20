# Development Roadmap

## Phase 0 — Repository baseline
- [x] Create project repository
- [x] Add project overview and architecture baseline
- [ ] Add Android application scaffold
- [ ] Add reproducible CI build
- [ ] Record dependency and license inventory

## Phase 1 — Local Android foundation
- [ ] Android app launches on a real ARM64 device
- [ ] Capability report: ABI, RAM, storage, Android version and thermal/battery signals
- [ ] Model import and manifest inspection
- [ ] Download manager with resume and SHA-256 verification
- [ ] First tested local inference backend

## Phase 2 — Compatibility resolver
- [ ] Backend/architecture adapter registry
- [ ] Dependency resolver with version and provenance checks
- [ ] Model/backend smoke-test harness
- [ ] Compatibility report and truthful fallback states

## Phase 3 — Swarm networking
- [ ] Authenticated device pairing
- [ ] LAN discovery and encrypted transport
- [ ] Heartbeat, coordinator lease and failover
- [ ] Capability and network benchmarking
- [ ] Small, verifiable distributed inference experiment

## Phase 4 — Storage and assistant
- [ ] USB/OTG storage support
- [ ] OAuth-based cloud provider integrations
- [ ] Bundled lightweight assistant
- [ ] Predictive prefetch and cache policy

## Phase 5 — Expansion
- [ ] Additional inference backends and model families
- [ ] Desktop worker/runtime
- [ ] Multimodal model support where backend and device tests pass
- [ ] Performance, thermal and reliability qualification

## Acceptance rule
A roadmap item is complete only when code exists, the relevant build/test ran, and observable evidence is recorded. A planned feature is not an implemented feature.
