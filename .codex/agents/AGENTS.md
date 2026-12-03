# Store Repository Agent Guidelines

This repository is a hub for multiple services and projects. These instructions apply across the repository; do not assume a particular service, language, framework, architecture, build tool, or database. Inspect the target project and follow its local documentation, conventions, and configuration.

## Working across projects

- Identify the target service or project before making changes. Inspect its source, tests, build files, and local guidance.
- Keep changes scoped to the requested project and behavior. Avoid applying one service's conventions to another without evidence.
- Identify external prerequisites before adding or running tests. Check whether required services, tools, and configuration are available. If a prerequisite is missing, explain the impact and do not claim the test was run or validated. Confirm outcomes from command output and generated reports; report failures and their cause when known.
- Do not run tests or other verification commands unless the user or task instructions request verification. When requested, state the exact command and result.
- Follow the active task's approval requirements and workspace permissions. Ask before materially expanding scope or making externally visible, destructive, or irreversible changes.

## Skills and usage record

- Inspect available skills and apply a skill when its stated purpose matches the task. Do not claim a skill was used unless its instructions were actually consulted and applied.
- Whenever one or more skills are used for a task, append one concise entry to `.codex/agents/skill-usage.md` with the date, task or project, and skill names. Do not add an entry when no skill was used. Never record credentials, private data, or sensitive task details.
- Keep agent profiles and reusable skills in `.codex/agents/`. Keep this root `AGENTS.md` as the repository-level discovery entry point and place reusable, cross-project guidance in the central agent directory.

## Git and commits

- The AI must not create commits, amend commits, or otherwise commit changes to this repository. Leave changes in the working tree for the user to review and commit.
- Do not discard or overwrite unrelated user changes. Inspect the working tree before editing when practical.

## Reporting

Summarize what changed, which files were affected, what verification was or was not run, and any remaining blockers. Do not report an unexecuted check as passed.
