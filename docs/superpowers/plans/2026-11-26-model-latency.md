# Model Latency Implementation Plan

> **For agentic workers:** Use executing-plans to implement this plan task-by-task in the current workspace. Existing uncommitted work is the baseline; do not commit or discard unrelated work.

**Goal:** Reduce repeated model output and identify slow streaming phases without changing command routing.
**Architecture:** Normalize a strict changes contract into a complete state, retain existing invariant checks and legacy responses. Track streaming milestones including failures; collect optional usage and redact command logs.
**Tech Stack:** Java 21, Spring Boot, Jackson, JDK HttpClient, JUnit/AssertJ/local HttpServer.
**Spec:** ../specs/2026-11-26-model-latency-design.md

## Global Constraints

- Preserve pending changes, existing API result shape, provider/model and command routing.
- No live model calls required for contract tests; no passwords in perf logs.
- Missing changes fields preserve state. Explicit deletion never deletes physical ports or model-owned secrets.

## Review Focus

- Rejected password commands do not bind a new password.
- Patch type errors, unknown fields and duplicate interface updates fail rather than silently corrupting state.
- Empty output still has first/last content and finish metrics.
- EOF without normal finish, length/content_filter finish cannot commit valid-looking JSON.
- Token-only tail frames and providers without usage remain supported.

## Task 1: State changes contract

- [ ] Add HTTP contract tests in LabAiSimulatorTest for patch retention, port merge/removal, settings deletion, collection clearing and rejected/invalid patches. Run focused tests and observe failure.
- [ ] Add LabStateChanges, integrate in LabAiSimulator.parse, preserve legacy state and deterministic secret/route binding for accepted commands only.
- [ ] Update LabSimPrompt to request changes and short explanations; run focused tests.

## Task 2: Streaming diagnostics

- [ ] Add SSE tests for usage tails, absent output, incomplete finish/EOF, log redaction and failure metrics. Observe failures.
- [ ] Add bounded structured metrics to simulateStream, close response streams, validate normal finish; configure include_usage with a provider opt-out.
- [ ] Share command log redaction across retriever/service/simulator. Run focused tests.

## Task 3: Validation and review

- [ ] Run full backend suite, inspect failure reports and diff; review patch semantics and error paths.
- [ ] Document metric interpretation/configuration and validated limits; obtain independent review, resolve findings.

## Progress / rulings

- User approved implementation after the proposed optimization. Continue without another design approval cycle.
- Work in the current dirty workspace because the implementation being changed is largely untracked; moving to HEAD would lose the baseline. No unrelated files staged or committed.
