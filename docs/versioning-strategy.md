# Versioning Strategy

**Established: v8.1.0 — Platform Stabilization**

---

## Overview

AutoArchAI uses a dual-versioning approach that separates the Maven artifact version from the release version.

---

## Maven Artifact Version

- **Current value:** `1.0.0-SNAPSHOT`
- **Location:** `pom.xml` `<version>` tag
- **Behavior:** Stays at `1.0.0-SNAPSHOT` until the platform is complete (after v14.0.0)
- **Rationale:** The Maven artifact represents the development build. The SNAPSHOT suffix indicates ongoing development. The version does not change with each release because the artifact is not published to a Maven repository.

```xml
<groupId>com.autoarchai</groupId>
<artifactId>autoarchai</artifactId>
<version>1.0.0-SNAPSHOT</version>
```

---

## Release Version (Git Tags)

- **Source of truth:** Git tags
- **Format:** `v<MAJOR>.<MINOR>.<PATCH>`
- **Examples:** v1.0.0, v3.0.0, v4.0.0, v5.0.0, v7.1.0, v8.0.0, v8.1.0
- **Behavior:** A new tag is created for every milestone release
- **Scope:** Major versions (v1.0.0 through v14.0.0) represent completed modules

### Release Cadence

| Version | Module | Type |
|---------|--------|------|
| v1.0.0 | Authentication & Workspace | Major |
| v2.0.0 | Document Pipeline | Major |
| v3.0.0 | Requirement Intelligence Module | Major |
| v4.0.0 | Hybrid Requirement Reasoning Engine | Major |
| v5.0.0 | Enterprise Software Architecture Decision Engine | Major |
| v6.0.0 | Intelligent Architecture Modeling Engine | Major |
| v7.0.0 | Intelligent Technology Recommendation Engine | Major |
| v7.1.0 | Architecture Refinement | Patch |
| v8.0.0 | Architecture Validation & Compliance Engine | Major |
| v8.1.0 | Platform Stabilization | Patch |
| v9.0.0 | Architecture Quality Scoring Engine | Major |
| v10.0.0 | Interactive Architecture Studio | Major |
| v11.0.0 | Research Dashboard | Major |
| v12.0.0 | Performance Optimization | Major |
| v13.0.0 | Production Deployment | Major |
| v14.0.0 | IEEE Publication Package | Major |

### Version Number Rules

- **Major (X.0.0):** New module or significant feature addition
- **Minor (X.Y.0):** New functionality within an existing module (rare)
- **Patch (X.Y.Z):** Bug fixes, stabilization, documentation, refactoring

---

## Health Endpoint Version

- **Location:** `HealthController.java`
- **Value:** Current release version (e.g., `"8.1.0"`)
- **Behavior:** Updated manually when a new release is created
- **Note:** This is the version displayed to API consumers

---

## Module-Specific Versions

Some modules track their own internal version:

| Module | Field | Current Value |
|--------|-------|---------------|
| AVCE | `validationEngineVersion` | `"8.0.0"` |
| HRRE | Prompt template version | `"2.0.0"` |
| IAME | Model serializer format version | `"1.0.0"` |

These versions track the internal version of the module's output format, not the overall project version.

---

## Rules

1. **Never change the Maven artifact version** until the platform is complete
2. **Always create a Git tag** for every release
3. **Update the Health endpoint** to reflect the latest release version
4. **Document module-specific versions** in their respective research docs
5. **Tag naming is consistent:** `v<MAJOR>.<MINOR>.<PATCH>`

---

*This strategy is effective from v8.1.0 onward.*
