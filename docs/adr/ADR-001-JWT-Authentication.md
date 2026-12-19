# ADR-001: JWT Authentication

## Context
AutoArchAI requires secure, stateless authentication for REST API access. The system must support user registration, login, and role-based access without maintaining server-side sessions.

## Decision
Adopt JWT (JSON Web Token) with access + refresh token pattern.
- Access token: short-lived (15 minutes default), carries user claims
- Refresh token: long-lived (7 days), stored in database for revocation
- Tokens signed with HMAC-SHA256 using configurable secrets

## Alternatives Considered
1. **Session-based authentication**: Rejected due to scalability concerns and stateful server requirements
2. **OAuth2 + OIDC**: Deferred to future version — adds unnecessary complexity for v1.0
3. **API Keys**: Rejected — no user identity or role information
4. **Basic Auth**: Rejected — credentials sent with every request

## Consequences
- Stateless authentication simplifies horizontal scaling
- Refresh token revocation possible via database lookup
- JWT size impacts request headers (mitigated by keeping claims minimal)
- Secret key management is critical — compromised keys allow token forgery

## Reason for Selection
JWT provides the best balance of security, scalability, and simplicity for a research project that needs to evolve through multiple versions.
