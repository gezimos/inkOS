# Contributing to inkOS

Thanks for taking the time to contribute to the project.

All PRs and feature requests will be considered, but not everything will be accepted. This doesn't mean your idea is not good, it just means it's out of the scope of the project. So please don't feel bad if it's not accepted.

## Supported devices

inkOS was primarily made for E-ink devices, but it's meant to support D-pad, QWERTY and other devices as well. Keep in mind that features need to work on as many devices as possible, so something that only works by touch might not be accepted or even considered.

## Feature requests

- Check the open and closed issues first, someone may have asked already.
- One idea per issue.

## Pull requests

- For anything bigger than a small fix, open an issue first, so you don't spend time on something that may not be accepted.
- Open your PR against the newest development branch (for example `v0.8-development`), not `main`.
- One fix or feature per PR.
- Test it on a real device if you can, and say which one.
- Make sure it works with a D-pad and physical keys, not only by touch.
- Keep it fast, and avoid animations and extra redraws, they look bad on E-ink.
