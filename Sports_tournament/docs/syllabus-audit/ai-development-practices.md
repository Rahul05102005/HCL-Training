# AI-assisted development practices

## Concepts

- **LLM:** a language model trained to predict and generate text; it can summarize or draft code but can produce plausible errors.
- **NLP:** methods for processing and generating human language; LLMs are one family of NLP systems.
- **Generative AI in the SDLC:** can help with requirements, test ideas, code drafts, documentation and review, while humans remain accountable for correctness, security and licensing decisions.
- **AI assistant, agent and agentic workflow:** an assistant responds to requests; an agent can use tools toward a bounded task; an agentic workflow plans and performs multiple steps with feedback. More autonomy needs stronger permissions and review.

## Responsible use

Do not submit credentials, personal data, private source or production records to unapproved tools. Give bounded context and expected behavior. Ask for a small change, tests and explanation. Verify APIs against actual source, run checks, inspect diffs, and reject unnecessary dependencies or unsupported claims. Treat generated code as untrusted input; review authentication, authorization, validation, error paths, concurrency and data handling.

## Prompting and context

- **Persona-based:** state a useful role and skill level (for example, Java reviewer mentoring a trainee).
- **Few-shot:** provide one or two examples of expected format or code conventions.
- **Iterative refinement:** request a small first pass, inspect it, then clarify the concrete failing requirement.
- **Context management:** include relevant files, constraints, test output and decisions; omit unrelated history and secrets.
- **Secure prompting:** explicitly exclude secrets and request least-privilege changes, but remember a prompt cannot guarantee safety.

## Copilot and coding-agent workflow

Copilot Chat modes, coding agents and code-review features can vary by product version and organization configuration. Learn the distinctions from the current interface: chat for explanation/drafting, agent workflows for multi-file tasks with tool access, and review for proposed issue discovery. None replaces CI or human review. For SportX, review proposed changes against Java 21/Spring Boot, React/TypeScript/Tailwind, the existing domain boundaries and test evidence.

## Review checklist for generated JavaScript/TypeScript

Check that each awaited operation is awaited in the right scope; errors are surfaced to the UI; effects clean up timers/subscriptions; callbacks do not capture stale values; state updates do not mutate Redux data; request retries cannot loop; and types describe real API payloads instead of `any`. The existing API client uses Axios although the project brief prefers Fetch; it should be reviewed as a deliberate follow-up, not silently swapped without exercising refresh behavior.
