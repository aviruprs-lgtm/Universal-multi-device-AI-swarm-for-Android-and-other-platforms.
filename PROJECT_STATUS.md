# Project Status

## Current milestone
Android foundation (0.1.0).

## Implemented in source
- Kotlin + Jetpack Compose Android application shell.
- Overview, Models, Devices, Storage and Guide screens.
- Runtime device capability reporting: ABI, processor count, total RAM and available internal storage.
- GitHub Actions workflow to compile and publish a debug APK artifact.

## Not implemented yet
- Local LLM and inference backend.
- Model import, metadata inspection and compatibility resolver.
- Peer discovery, encrypted swarm transport and distributed inference.
- USB/cloud storage integrations.
- Automatic dependency installation, adapter generation or kernel compilation.

## Verification
Pending GitHub Actions build. Do not treat source commits as a successful APK build until the workflow completes and the artifact is present.
