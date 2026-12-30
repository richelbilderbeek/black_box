# Black Box

Black Box is a game in which you have to move a marble
through a randomly generated maze, using sounds only.
It is one of [Richèl Bilderbeek's games](https://richelbilderbeek.github.io/games).

It is a big maze ...

![Loading screen](pics/loading_screen.png)

And you have to use your ears ...

![Game](pics/game.png)

- [Download the Windows version](https://richelbilderbeek.github.io/black_box/black_box_windows.zip): unzip it and run `black_box.exe`
- [Download the Debian package](https://richelbilderbeek.github.io/black_box/black_box.deb), for Debian 13 and Ubuntu 24.04 or newer:
  see [how to install it](#install-on-debian-and-ubuntu)
- [Play the version without sound in your browser](game_without_libraries/README.md)
  or at [itch.io](https://richelbilderbeek.itch.io/black-box)

Black Box is written in Processing.

## How to play

Move the mouse to shake the black box.
Press Escape to quit, in the desktop version.

## Install on Debian and Ubuntu

Download and install the package:

```bash
wget https://richelbilderbeek.github.io/black_box/black_box.deb
sudo apt install ./black_box.deb
```

Then start Black Box from the menu, or run `black_box`.
To remove it again, run `sudo apt remove black-box`.

## Sounds

Thanks to the makers of the sounds, which are all from [Freesound](https://freesound.org)
and which they put in the public domain:

| File | Sound | License | Played in the game |
| ---- | ----- | ------- | ------------------ |
| `240313__greenvwbeetle__marble-drop.wav` | [marble drop](https://freesound.org/people/greenvwbeetle/sounds/240313/) by D.S.G. (greenvwbeetle) | [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/) | Yes |
| `334223__jradcoolness__marble-rolling.wav` | [marble rolling](https://freesound.org/people/jradcoolness/sounds/334223/) by jradcoolness | [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/) | Yes |
| `334222__jradcoolness__marble.wav` | [marble](https://freesound.org/people/jradcoolness/sounds/334222/) by jradcoolness | [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/) | No |
| `69919__ayliffe__marble-short-1.wav` | [marble short 1](https://freesound.org/people/ayliffe/sounds/69919/) by Ayliffe | [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/) | No |

## Libraries used

- [Minim](https://github.com/ddf/Minim) plays the sounds
