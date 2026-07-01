# 09. Prompt Library & Coding Instructions

Engineered prompts, strict coding constraints, and development tips tailored specifically for AI Coding Agents and Engineers on the Achaari Brothers project.

## General AI Directives
*   **Preserve Design System:** Use only the authorized palette (Deep Orange, Mustard Yellow, Dark Brown) in `Theme.kt`. Never use raw hex strings in new layout items.
*   **Rule of MVVM:** Do not execute business calculations directly in Composables. All data, validation, and states must originate from the `ViewModel` via observable states.
*   **No Code Splitting Deletions:** When making modifications, preserve structural logic and import lines carefully.
*   **Keep Icons Relevant:** Prioritize material icons and existing custom vector graphics under `/app/src/main/java/com/example/ui/components/AchaariDrawables.kt`.
