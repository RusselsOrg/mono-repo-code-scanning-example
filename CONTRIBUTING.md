# Contributing

Thank you for your interest in this demo repository! This repository is
primarily used for showcasing GitHub Advanced Security (GHAS) features with
the [monorepo-code-scanning-action](https://github.com/advanced-security/monorepo-code-scanning-action).

## Reporting Issues

Please use [GitHub Issues](../../issues) to report bugs, suggest improvements,
or request additional vulnerability examples.

## Submitting Changes

1. Fork the repository and create a feature branch from `main`.
2. Make your changes and ensure the PR description explains what was changed and why.
3. Open a pull request against `main`. The CodeQL PR workflow will automatically
   scan any changed sub-projects.

## Adding Vulnerability Examples

If you want to add a new intentional vulnerability example:

- Place code in the appropriate sub-project under `services/`.
- Add a comment explaining the vulnerability type and the CWE identifier.
- Update the sub-project `README.md` with the new entry in the vulnerability table.

## Code of Conduct

This project follows the [Contributor Covenant Code of Conduct](CODE_OF_CONDUCT.md).
By participating you agree to abide by its terms.

## License

By contributing you agree that your contributions will be licensed under the
[MIT License](LICENSE).
