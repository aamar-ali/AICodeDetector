# AI Code Detector — IntelliJ Plugin (Skeleton)

This is a skeleton IntelliJ Platform plugin project (compatible with IntelliJ IDEA Ultimate / Community).

## How to open

1. Open the `AiCodeDetector` root folder in IntelliJ IDEA.
2. Ensure your Gradle JDK is set to **JDK 17+**.
3. If you don't have the Gradle wrapper, run with a local Gradle 8.3 installation, or generate the wrapper.
4. Build the plugin with Gradle task: `:plugin:buildPlugin`.
5. Run the IDE sandbox with: `:plugin:runIde`.

## Notes

- The detection logic is a prototype. Replace heuristics/local model with a trained classifier or remote service.
- Remote transmission is disabled by default; consent is required.
