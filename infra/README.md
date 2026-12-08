# HerdPulse Terraform infrastructure

The infrastructure is organized into reusable modules under `modules/` and environment compositions under `environments/`.

- Environment roots compose modules with explicit project, environment, network, and service inputs.
- Modules expose small, typed outputs for downstream modules.
- State uses the remote-state bootstrap and S3 backend configuration under `bootstrap/` and `environments/dev/`.
- Provider lock files are retained in initialized roots where they provide reproducible provider selections.
