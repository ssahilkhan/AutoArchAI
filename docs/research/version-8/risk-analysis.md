# Risk Assessment

## Overview

The Risk Assessor evaluates architecture models against 8 risk categories. It identifies potential risks based on structural characteristics of the architecture, computes risk scores, and provides mitigation strategies. All analysis is deterministic.

## Architecture

```
RiskAssessor (interface)
    └── DefaultRiskAssessor
            └── ValidationKnowledgeBase (RiskRule entries)
```

## Risk Categories (8)

| # | Category | Default Impact | Description |
|---|----------|---------------|-------------|
| 1 | `PERFORMANCE` | 6.0 | No cache layer, slow data access paths |
| 2 | `SCALABILITY` | 7.0 | Insufficient services for horizontal scaling |
| 3 | `SECURITY` | 9.0 | No security boundary defined |
| 4 | `AVAILABILITY` | 7.0 | No redundancy or failover mechanisms |
| 5 | `MAINTAINABILITY` | 6.0 | High coupling, complex dependency structure |
| 6 | `TECHNICAL_DEBT` | 5.0 | Missing interfaces, no explicit contracts |
| 7 | `RELIABILITY` | 5.0 | No async communication, no circuit breakers |
| 8 | `COMPLIANCE` | 4.0 | No bounded contexts, no audit trail |

## Risk Score Calculation

```
riskScore = impact * likelihood
```

| Field | Range | Description |
|-------|-------|-------------|
| `impact` | 0.0 - 9.0 | Severity of the risk if it materializes |
| `likelihood` | 0.0 - 9.0 | Probability of the risk materializing |
| `riskScore` | 0.0 - 81.0 | Composite risk score |

## Impact Severity Mapping

For knowledge-base rules, the `FindingSeverity` is mapped to impact:

| Severity | Impact |
|----------|--------|
| `CRITICAL` | 9.0 |
| `ERROR` | 7.0 |
| `WARNING` | 5.0 |
| `INFO` | 2.0 |

## Built-in Risk Detection

### Performance (No Cache)

```
if no CACHE element exists AND elements is not empty:
    impact = 6.0, likelihood = 7.0
    riskScore = 42.0
```

### Scalability (Monolithic)

```
if serviceCount <= 1 AND totalElements > 5:
    impact = 7.0, likelihood = 6.0
    riskScore = 42.0
```

### Security (No Boundary)

```
if no SECURITY_BOUNDARY element exists AND elements is not empty:
    impact = 9.0, likelihood = 7.0
    riskScore = 63.0
```

### Availability (No Redundancy)

```
if no ElementType appears more than once AND totalElements > 1:
    impact = 7.0, likelihood = 5.0
    riskScore = 35.0
```

### Maintainability (High Coupling)

```
averageDependencies = sum(dependencyCounts) / elementCount
if averageDependencies > 5 AND elements is not empty:
    impact = 6.0, likelihood = 6.0
    riskScore = 36.0
```

### Technical Debt (No Interfaces)

```
if no INTERFACE element exists AND elements is not empty:
    impact = 5.0, likelihood = 5.0
    riskScore = 25.0
```

### Reliability (No Async)

```
if no EVENT or MESSAGE_QUEUE element exists AND elements is not empty:
    impact = 5.0, likelihood = 4.0
    riskScore = 20.0
```

### Compliance (No Bounded Context)

```
if no BOUNDED_CONTEXT element exists AND elements is not empty:
    impact = 4.0, likelihood = 5.0
    riskScore = 20.0
```

## Knowledge Base Rules

Additional rules are loaded from `ValidationKnowledgeBase` and evaluated against the same conditions:

| Rule ID | Category | Name | Severity |
|---------|----------|------|----------|
| RISK-001 | PERFORMANCE | No Caching Layer | WARNING |
| RISK-002 | SCALABILITY | Monolithic Architecture | WARNING |
| RISK-003 | SECURITY | No Security Boundary | ERROR |
| RISK-004 | AVAILABILITY | No Redundancy | WARNING |
| RISK-005 | MAINTAINABILITY | High Coupling | WARNING |
| RISK-006 | TECHNICAL_DEBT | Missing Documentation | INFO |
| RISK-007 | RELIABILITY | No Circuit Breaker | INFO |
| RISK-008 | COMPLIANCE | No Audit Trail | WARNING |

## Mitigation Strategies

| Risk Category | Mitigation |
|---------------|-----------|
| PERFORMANCE | Add a CACHE element for frequently accessed data to improve response times |
| SCALABILITY | Consider extracting modules into independent services for horizontal scalability |
| SECURITY | Define SECURITY_BOUNDARY elements to establish authentication and authorization zones |
| AVAILABILITY | Add redundant instances and health check mechanisms for critical services |
| MAINTAINABILITY | Reduce coupling through abstraction layers and dependency inversion |
| TECHNICAL_DEBT | Define INTERFACE elements to formalize component contracts and reduce coupling |
| RELIABILITY | Add EVENT or MESSAGE_QUEUE elements for asynchronous communication patterns |
| COMPLIANCE | Define BOUNDED_CONTEXT elements to establish clear domain boundaries |

## Redundancy Detection

```
hasRedundancy = any ElementType appears more than once in the element list
```

Used by: AVAILABILITY risk category.

## Dependency Count Analysis

```
dependencyCounts = map of element ID -> count of outgoing DEPENDS_ON/CALLS relationships
averageDependencies = average of all dependency counts
```

Used by: MAINTAINABILITY risk category (threshold: average > 5).
