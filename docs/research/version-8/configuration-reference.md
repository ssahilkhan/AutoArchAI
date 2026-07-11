# Configuration Reference

All validation properties are under the `app.avce` prefix in `application.yml`.

## Smell Thresholds (`app.avce.smell-thresholds`)

| Property | Purpose | Default | Range | Example |
|----------|---------|---------|-------|---------|
| `god-component-percentage` | Max percentage of total elements a single type can represent before flagging as God Component | 50 | 10-100 | `god-component-percentage: 50` |
| `high-coupling-threshold` | Max outgoing DEPENDS_ON/CALLS relationships before flagging high coupling | 7 | 3-20 | `high-coupling-threshold: 7` |
| `low-cohesion-type-count` | Min distinct element types connected to a single element indicating low cohesion | 3 | 2-10 | `low-cohesion-type-count: 3` |
| `excessive-dependencies-multiplier` | Multiplier of average dependencies to flag excessive | 2 | 1-5 | `excessive-dependencies-multiplier: 2` |
| `missing-interface-incoming-count` | Min incoming DEPENDS_ON relationships before requiring an interface | 3 | 1-10 | `missing-interface-incoming-count: 3` |

## Risk Weights (`app.avce.risk-weights`)

| Property | Purpose | Default | Range | Example |
|----------|---------|---------|-------|---------|
| `performance-weight` | Weight for performance risk assessment | 1.0 | 0.0-5.0 | `performance-weight: 1.0` |
| `scalability-weight` | Weight for scalability risk assessment | 1.0 | 0.0-5.0 | `scalability-weight: 1.0` |
| `security-weight` | Weight for security risk assessment | 1.5 | 0.0-5.0 | `security-weight: 1.5` |
| `availability-weight` | Weight for availability risk assessment | 1.2 | 0.0-5.0 | `availability-weight: 1.2` |
| `maintainability-weight` | Weight for maintainability risk assessment | 1.0 | 0.0-5.0 | `maintainability-weight: 1.0` |
| `technical-debt-weight` | Weight for technical debt risk assessment | 0.8 | 0.0-5.0 | `technical-debt-weight: 0.8` |
| `reliability-weight` | Weight for reliability risk assessment | 1.0 | 0.0-5.0 | `reliability-weight: 1.0` |
| `compliance-weight` | Weight for compliance risk assessment | 0.9 | 0.0-5.0 | `compliance-weight: 0.9` |

## Validation Limits (`app.avce.validation-limits`)

| Property | Purpose | Default | Range | Example |
|----------|---------|---------|-------|---------|
| `max-findings-per-report` | Maximum findings allowed in a single report | 1000 | 100-10000 | `max-findings-per-report: 1000` |
| `max-elements-analyzed` | Maximum architecture elements to analyze | 500 | 10-5000 | `max-elements-analyzed: 500` |
| `cache-enabled` | Enable validation result caching | true | true/false | `cache-enabled: true` |
| `cache-ttl-ms` | Cache time-to-live in milliseconds | 300000 | 60000-3600000 | `cache-ttl-ms: 300000` |

## Compliance Thresholds (`app.avce.compliance-thresholds`)

| Property | Purpose | Default | Range | Example |
|----------|---------|---------|-------|---------|
| `srp-type-dominance-percentage` | Max percentage of total elements a single type can represent (SRP rule) | 40.0 | 10.0-80.0 | `srp-type-dominance-percentage: 40.0` |
| `kiss-max-outgoing-dependencies` | Max outgoing dependencies before flagging KISS violation | 7 | 3-20 | `kiss-max-outgoing-dependencies: 7` |
| `soc-max-connected-types` | Max distinct element types connected to a single element (SOC rule) | 5 | 2-15 | `soc-max-connected-types: 5` |
| `isp-max-incoming-without-interface` | Max incoming dependencies before requiring an interface (ISP rule) | 2 | 1-10 | `isp-max-incoming-without-interface: 2` |
| `god-component-dependency-percentage` | Percentage of total dependencies a single element holds | 50.0 | 10.0-90.0 | `god-component-dependency-percentage: 50.0` |
| `min-clean-architecture-layers` | Minimum Clean Architecture layers that must be present | 4 | 1-4 | `min-clean-architecture-layers: 4` |

## Example application.yml

```yaml
app:
  avce:
    smell-thresholds:
      god-component-percentage: 50
      high-coupling-threshold: 7
      low-cohesion-type-count: 3
      excessive-dependencies-multiplier: 2
      missing-interface-incoming-count: 3
    risk-weights:
      performance-weight: 1.0
      scalability-weight: 1.0
      security-weight: 1.5
      availability-weight: 1.2
      maintainability-weight: 1.0
      technical-debt-weight: 0.8
      reliability-weight: 1.0
      compliance-weight: 0.9
    validation-limits:
      max-findings-per-report: 1000
      max-elements-analyzed: 500
      cache-enabled: true
      cache-ttl-ms: 300000
    compliance-thresholds:
      srp-type-dominance-percentage: 40.0
      kiss-max-outgoing-dependencies: 7
      soc-max-connected-types: 5
      isp-max-incoming-without-interface: 2
      god-component-dependency-percentage: 50.0
      min-clean-architecture-layers: 4
```
