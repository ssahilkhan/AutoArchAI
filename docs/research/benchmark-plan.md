# Benchmark Plan

**Status:** Planning — Not yet implemented
**Target:** v12.0.0 (Performance Optimization) or earlier
**Last updated: v8.1.0**

---

## Purpose

This document defines the benchmarking strategy for AutoArchAI. Benchmarks will measure pipeline performance, resource usage, and scalability characteristics. Results will support IEEE publication and guide optimization decisions.

---

## Benchmark Categories

### 1. Parsing Performance (RIM)

| Metric | Description | Unit |
|--------|-------------|------|
| Text extraction time | Time to extract text from PDF/DOCX/TXT | ms |
| Section detection time | Time to detect document sections | ms |
| Requirement detection time | Time to detect requirement sentences | ms |
| Classification time | Time to classify all requirements | ms |
| Confidence scoring time | Time to score all requirements | ms |
| Keyword extraction time | Time to extract keywords | ms |
| Relationship building time | Time to detect relationships | ms |
| **Total parse time** | End-to-end document parsing | ms |
| Parse throughput | Documents parsed per second | docs/sec |
| Memory peak during parse | Maximum heap usage during parsing | MB |

**Test Data:**
- Small SRS: 10 pages, ~50 requirements
- Medium SRS: 50 pages, ~200 requirements
- Large SRS: 100 pages, ~500 requirements
- XL SRS: 200+ pages, ~1000 requirements

### 2. Reasoning Performance (HRRE)

| Metric | Description | Unit |
|--------|-------------|------|
| Context building time | Time to assemble context from requirements | ms |
| Prompt rendering time | Time to render prompt template | ms |
| AI provider latency | Time for AI provider to respond | ms |
| Observation parsing time | Time to parse AI response into observations | ms |
| Validation time | Time to validate observations | ms |
| **Total reasoning time** | End-to-end reasoning | ms |
| Token usage | Tokens consumed per reasoning session | tokens |
| Reasoning throughput | Documents reasoned per second | docs/sec |

**Test Variants:**
- Mock provider (baseline)
- Ollama local (llama3)
- OpenAI API (gpt-4)
- OpenRouter API (gpt-4o)

### 3. Decision Performance (ESADE)

| Metric | Description | Unit |
|--------|-------------|------|
| Rule evaluation time | Time to evaluate all rules against context | ms |
| Knowledge base lookup time | Time for pattern lookups | ms |
| Conflict resolution time | Time to resolve rule vs AI conflicts | ms |
| Explanation generation time | Time to generate explanations | ms |
| **Total decision time** | End-to-end decision generation | ms |
| Decision throughput | Projects decided per second | projects/sec |

### 4. Modeling Performance (IAME)

| Metric | Description | Unit |
|--------|-------------|------|
| Model build time | Time to build architecture model from decisions | ms |
| Consistency validation time | Time to run all consistency checks | ms |
| Graph construction time | Time to build adjacency lists | ms |
| BFS pathfinding time | Time to find shortest path | ms |
| DFS cycle detection time | Time to detect cycles | ms |
| SCC computation time | Time for Kosaraju's algorithm | ms |
| Serialization time | Time to serialize model to JSON/YAML | ms |
| **Total modeling time** | End-to-end model building | ms |

### 5. Validation Performance (AVCE)

| Metric | Description | Unit |
|--------|-------------|------|
| Compliance evaluation time | Time to evaluate all compliance principles | ms |
| Smell detection time | Time to detect all smell types | ms |
| Risk assessment time | Time to assess all risk categories | ms |
| Coverage analysis time | Time to analyze requirement coverage | ms |
| Technology validation time | Time to check technology compatibility | ms |
| Report assembly time | Time to assemble final report | ms |
| **Total validation time** | End-to-end validation | ms |
| Validation throughput | Models validated per second | models/sec |

### 6. End-to-End Pipeline Performance

| Metric | Description | Unit |
|--------|-------------|------|
| Full pipeline time | Upload to validation report | ms |
| Pipeline throughput | Full pipelines per second | pipelines/sec |
| Time per stage | Average time per pipeline stage | ms |
| Bottleneck identification | Which stage takes the most time | stage name |

### 7. Resource Usage

| Metric | Description | Unit |
|--------|-------------|------|
| Heap memory usage | Peak heap during each stage | MB |
| Non-heap memory | Metaspace and code cache | MB |
| CPU utilization | Average CPU during processing | % |
| GC pause time | Time spent in garbage collection | ms |
| GC frequency | Number of GC events | count |
| Thread count | Active threads during processing | count |
| Database connections | Connection pool utilization | count |

### 8. Scalability Characteristics

| Metric | Description | Unit |
|--------|-------------|------|
| Concurrent users | Requests handled simultaneously | users |
| Throughput vs concurrency | Requests/sec at various concurrency levels | req/sec |
| Response time vs concurrency | P50, P95, P99 latency at various levels | ms |
| Database throughput | Queries per second under load | qps |
| Memory vs input size | Memory usage as document size increases | MB/req |

---

## Implementation Strategy

### Phase 1: JMH Microbenchmarks (v12.0.0)

```java
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class RimBenchmark {
    @Benchmark
    public void benchmarkParsing(Blackhole blackhole) {
        // Parse a 50-page SRS document
    }
}
```

**Benchmarks:**
- `RimBenchmark` — Parsing performance
- `EsdaleBenchmark` — Decision performance
- `IameBenchmark` — Modeling performance
- `AvceBenchmark` — Validation performance

### Phase 2: Integration Benchmarks (v12.0.0)

- Full pipeline benchmark with real SRS documents
- Concurrent request benchmark (Gatling or JMeter)
- Database load benchmark

### Phase 3: Resource Profiling (v12.1.0)

- JFR (Java Flight Recorder) profiling
- Memory allocation profiling
- GC analysis
- Thread contention analysis

### Phase 4: Scalability Testing (v12.1.0)

- Load testing with increasing concurrency
- Stress testing to find breaking points
- Endurance testing for memory leaks

---

## Test Data Sets

### Synthetic SRS Documents

| Name | Pages | Requirements | Sections | Type |
|------|-------|--------------|----------|------|
| tiny-srs.txt | 1 | 5 | 2 | TXT |
| small-srs.pdf | 10 | 50 | 10 | PDF |
| medium-srs.pdf | 50 | 200 | 30 | PDF |
| large-srs.pdf | 100 | 500 | 60 | PDF |
| xl-srs.docx | 200 | 1000 | 100 | DOCX |

### Real-World SRS Documents (Future)

- IEEE sample SRS documents
- Open-source project requirements
- Industry-provided SRS documents (with permission)

---

## Reporting

### Benchmark Report Format

```markdown
# Benchmark Report — AutoArchAI v{version}

## Environment
- Java: {version}
- OS: {os}
- CPU: {cpu}
- Memory: {memory}
- Database: {db}

## Results

### Parsing Performance
| Document Size | P50 | P95 | P99 | Throughput |
|---------------|-----|-----|-----|------------|
| Small (10p)   | Xms | Xms | Xms | X docs/sec |
| Medium (50p)  | Xms | Xms | Xms | X docs/sec |
| Large (100p)  | Xms | Xms | Xms | X docs/sec |

### Resource Usage
| Stage | Heap Peak | CPU Avg | GC Time |
|-------|-----------|---------|---------|
| RIM   | X MB      | X%      | X ms    |
| ...   | ...       | ...     | ...     |
```

---

## Success Criteria

| Metric | Target |
|--------|--------|
| Small SRS parse time | < 2 seconds |
| Medium SRS parse time | < 10 seconds |
| Large SRS parse time | < 30 seconds |
| Full pipeline (Mock AI) | < 60 seconds |
| Memory peak (100-page SRS) | < 512 MB |
| P95 latency (single user) | < 120 seconds |
| Zero memory leaks | Pass 1-hour endurance test |

---

## Dependencies

- JMH (Java Microbenchmark Harness)
- Gatling or JMeter (load testing)
- JFR (Java Flight Recorder) — built into JDK
- Testcontainers (for database benchmarks)
- Realistic test SRS documents

---

*This document defines the benchmarking strategy. Implementation will begin in v12.0.0 or earlier.*
