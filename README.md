# Black Box

<!-- markdownlint-disable MD013 --><!-- Badges cannot be split up over lines, hence will break 80 characters per line -->

[![Check build](https://github.com/richelbilderbeek/black_box/actions/workflows/check_build.yaml/badge.svg?branch=main)](https://github.com/richelbilderbeek/black_box/actions/workflows/check_build.yaml)
[![check_links](https://github.com/richelbilderbeek/black_box/actions/workflows/check_links.yaml/badge.svg?branch=main)](https://github.com/richelbilderbeek/black_box/actions/workflows/check_links.yaml)
[![Check markdown](https://github.com/richelbilderbeek/black_box/actions/workflows/check_markdown.yaml/badge.svg?branch=main)](https://github.com/richelbilderbeek/black_box/actions/workflows/check_markdown.yaml)
[![Check spelling](https://github.com/richelbilderbeek/black_box/actions/workflows/check_spelling.yaml/badge.svg?branch=main)](https://github.com/richelbilderbeek/black_box/actions/workflows/check_spelling.yaml)
[![codecov](https://codecov.io/gh/richelbilderbeek/black_box/branch/main/graph/badge.svg)](https://app.codecov.io/gh/richelbilderbeek/black_box/tree/main)
[![Create Zensical website](https://github.com/richelbilderbeek/black_box/actions/workflows/create_zensical_website.yaml/badge.svg?branch=main)](https://github.com/richelbilderbeek/black_box/actions/workflows/create_zensical_website.yaml)

<!-- markdownlint-enable MD013 -->

[Go to the nicely rendered website](https://richelbilderbeek.github.io/black_box/)
or [play the game online](https://richelbilderbeek.github.io/black_box/game_without_libraries/).

Black Box is written in Processing.

![Black Box](docs/pics/game.png)

The code of the game can be found in the folder [docs/game](docs/game).

Thanks to D.S.G. (greenvwbeetle), jradcoolness and Ayliffe for
[the sounds](docs/README.md#sounds), that they put in the public domain.

## Building

On Debian or Ubuntu, build and run the game with:

```bash
sudo apt install default-jdk
./download_processing.sh
./download_minim.sh
./build.sh
java -cp "build/*" black_box
```

To also run the tests and measure the code coverage:

```bash
sudo apt install junit4 libjacoco-java xauth xvfb
./test.sh
```

To build the Debian package, after building the game:

```bash
sudo apt install build-essential debhelper
dpkg-buildpackage --build=binary --no-sign
```

## Files used by continuous integration scripts

<!-- markdownlint-disable MD013 --><!-- Tables cannot be split up over lines, hence will break 80 characters per line -->

Filename                                  |Descriptions
------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------
[mlc_config.json](mlc_config.json)        |Configuration of the link checker, use `markdown-link-check --config mlc_config.json --quiet docs/**/*.md` to do link checking locally
[.spellcheck.yml](.spellcheck.yml)        |Configuration of the spell checker, use `pyspelling -c .spellcheck.yml` to do spellcheck locally
[.wordlist.txt](.wordlist.txt)            |Whitelisted words for the spell checker, use `pyspelling -c .spellcheck.yml` to do spellcheck locally
[.markdownlint.jsonc](.markdownlint.jsonc)|Configuration of the markdown linter, use `markdownlint "**/*.md"` to do markdown linting locally. The name of this file is a default name.
[.markdownlintignore](.markdownlintignore)|Files ignored by the markdown linter, use `markdownlint "**/*.md"` to do markdown linting locally. The name of this file is a default name.

<!-- markdownlint-enable MD013 -->
