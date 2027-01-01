<!-- markdownlint-disable MD013 --><!-- Tables cannot be split up over lines, hence will break 80 characters per line -->

# Requirements

These are the requirements of Black Box.
The status of a requirement is 'Done' or 'To do'.
Its proof links to the proof that it is done, or to its GitHub issue.

## 1. Requirements

The requirements of these requirements.

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R1.1 | All requirements are kept in `docs/requirements.md`, in a table for each section | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L227) |
| R1.1.1 | A table of requirements has the columns 'ID' (such as `R1.1`), 'Requirement' (its text), 'Status' and 'Proof' | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L235) |
| R1.1.2 | The status of a requirement is 'Done' or 'To do' | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L245) |
| R1.1.3 | The 'Proof' column links to one or more pieces of proof that the requirement is done: a test in the code, a screenshot or a GitHub issue that has been closed with success | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L255) |
| R1.1.4 | The pieces of proof are numbered, e.g. '1, 2, 3' | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L274) |
| R1.1.5 | The proof for a requirement with the 'To do' status always links to a GitHub issue | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L288) |
| R1.2 | Each requirement has a number, `Ra.b`, where `a` is its section and `b` its place in the section (and `Ra.b.c` for a part of a requirement) | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L298) |
| R1.2.1 | Each requirement that is done, and can be tested by code, is tested by one minimal test, of which the documentation says which requirement it tests, such as `/// Tests R1.2: ...` | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L308) |
| R1.3 | The section headings are numbered successively, starting at 1, such as '1. Requirements'. The requirements of a section start with the number of their section, such as `R1.`, and are numbered successively, as are their parts | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L324) |
| R1.4 | When a requirement mentions another section, such as [the screen](#4-screen) or [the website](#8-website), it links to that section | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L348) |

## 2. Game

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R2.1 | Black Box is a game in which the player is asked to shake a marble out of a black box, by using the ears | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L367) |
| R2.2 | The game is played by moving the mouse: the black box follows it | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L374) |
| R2.3 | There is no maze: this is the joke of the game. This joke is only shared in this requirement | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L388) |
| R2.4 | The goal of the game is to be simple and fun and not too serious | Done | [1](pics/game.png) |

## 3. Sound

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R3.1 | When the player moves the box only sideways, the marble is heard rolling within 0.05 seconds | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L417) |
| R3.2 | After it has rolled, the marble is heard hitting something within 0.5 seconds | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L439) |
| R3.3 | When the player shakes the box, by moving it more than 30 pixels per step sideways or down, the marble is heard hitting something within 0.41 seconds | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L457) |
| R3.4 | When the player does not move the box, the marble is silent | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L479) |
| R3.5 | On a computer without sound, the game can still be played | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L489) |
| R3.6 | All sounds are in the public domain, to prevent copyright issues. Their makers are acknowledged on [the website](#8-website) | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L504) |

## 4. Screen

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R4.1 | The game starts with showing the text 'Generating maze' for 2.3 seconds | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L529), [2](pics/loading_screen.png) |
| R4.2 | The screen shows a black box, with a white opening in the middle of its bottom, on a white background | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L546), [2](pics/game.png) |
| R4.3 | The box follows the mouse smoothly: in each step, it moves 10% of the distance to the mouse | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L561) |
| R4.4 | The screen shows what the player has to do | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L574), [2](pics/game.png) |
| R4.5 | The desktop version is 1200 x 800 pixels, the browser version is 640 x 400 pixels | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L584) |
| R4.6 | All that can be seen is drawn by the game itself, to prevent copyright issues | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L601) |

## 5. Technical

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R5.1 | The code is at <https://github.com/richelbilderbeek/black_box> | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L612) |
| R5.2 | Written in Processing 4 | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L619) |
| R5.3 | The browser version is made from the same code, run by Processing.js, without the sound | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L627) |
| R5.4 | The game is free software, with the GPL 3.0 license | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L642) |
| R5.5 | Black Box has a 100% code coverage | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L649) |
| R5.6 | Each requirement that can be tested by code, must be tested by code. Such requirements provide proof by a direct link to the test with which the requirement is tested | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L663) |

## 6. Platforms and release

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R6.1 | The game is cross-platform: it runs on Linux and Windows | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L677) |
| R6.2 | The Windows version can be downloaded and runs without installing Java or Processing | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L684) |
| R6.3 | The game can be played in a web browser | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L692) |
| R6.4 | The game can be played on [itch.io](https://richelbilderbeek.itch.io/black-box) | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L699) |
| R6.5 | Every change to the game is uploaded to itch.io automatically | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L706) |
| R6.6 | The game can be downloaded as a Debian package, for Debian 13 and Ubuntu 24.04 or newer | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L714) |

## 7. Continuous integration

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R7.1 | A CI script checks that the game builds and that its tests pass | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L723) |
| R7.2 | A CI script checks that the code coverage is 100% | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L731) |
| R7.3 | A CI script checks that the desktop versions start and keep running | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L738) |
| R7.4 | A CI script checks that the browser version works, by playing it in a browser | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L746) |
| R7.5 | A CI script checks the style of all Markdown files | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L753) |
| R7.6 | A CI script checks the spelling of all Markdown files | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L760) |
| R7.7 | A CI script checks for broken links | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L767) |
| R7.8 | A CI script checks that the Debian package installs, runs and uninstalls on clean Debian and Ubuntu systems | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L774) |
| R7.9 | The game's code coverage is displayed as a badge in the root `README.md` file | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L782) |

## 8. Website

| ID | Requirement | Status | Proof |
| ---- | ------------- | -------- | ------- |
| R8.1 | There is a Zensical website about the game, that is updated by a CI script | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L791) |
| R8.2 | The 'Play' page has the game, playable in the browser | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L798) |
| R8.3 | The 'Devlog' page has the posts of the devlog on itch.io, newest first | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L806) |
| R8.4 | The visitors of each page are counted with GoatCounter, without using cookies | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L817) |
| R8.5 | The website has a page called 'Screenshots', which shows screenshots of new features in later releases | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L825), [2](pics/game.png) |
| R8.6 | The website of the game matches the theme of the game and uses in-game sprites as elements of that theme | Done | [1](https://github.com/richelbilderbeek/black_box/blob/main/tests/black_box_test.java#L843), [2](screenshots/website.png) |
| R8.7 | Upon a new release, the devlog post is posted to LinkedIn | To do | [1](https://github.com/richelbilderbeek/black_box/issues/1) |

<!-- markdownlint-enable MD013 -->
