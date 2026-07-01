# 07. Testing Framework & Verification

Quality assurance processes and test configurations for verifying business logic and screen layouts.

## Unit Testing
*   **Framework:** JUnit 4 / Kotlin Test
*   **ViewModel Tests:** Verified using custom Coroutine rules (`TestDispatcher`) to mock asynchronous state modifications.
*   **Repository Tests:** Simulated using mock network endpoints and memory-locked databases.

## Integration & Screenshot Verification
*   **Robolectric:** Enables fast, robust JVM tests for complex user flows without needing an emulator.
*   **Roborazzi:** Utilized to capture visual snapshots of composables and detect visual regressions during code modifications.

## Automated Checks
*   **Linter:** Strict static analysis via Android Lint and Ktlint.
*   **Build Check:** Mandatory compilation validation (`compile_applet`) prior to pull-request approvals.
