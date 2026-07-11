# AI Provider Comparison

## Overview
The HRRE module supports four AI providers through a common abstraction interface.

## Providers

### Mock AI Provider
- Always available
- Returns deterministic JSON
- Use case: Offline development, testing
- No costs, no latency

### OpenAI Provider
- Requires `OPENAI_API_KEY` environment variable
- GPT model integration
- Use case: Production-grade analysis
- Latency: ~2-5 seconds per request
- Cost: Per-token pricing

### Ollama Provider
- Local LLM hosting
- Requires `OLLAMA_BASE_URL` environment variable
- Use case: Privacy-sensitive analysis
- Latency: Depends on local hardware
- Cost: Free (self-hosted)

### OpenRouter Provider (Primary)
- Unified API across multiple models
- Requires `OPENROUTER_API_KEY` environment variable
- Use case: Multi-model comparison
- Latency: ~1-3 seconds per request
- Cost: Per-token, provider-dependent

## Comparison
| Feature | Mock | OpenAI | Ollama | OpenRouter |
|---------|------|--------|--------|------------|
| Deterministic | Yes | No | No | No |
| Cost | Free | Paid | Free | Paid |
| Requires API Key | No | Yes | No (URL) | Yes |
| Models | N/A | GPT | Any local | Multiple |
| Latency | Instant | 2-5s | Variable | 1-3s |
| Privacy | Full | External | Local | External |
