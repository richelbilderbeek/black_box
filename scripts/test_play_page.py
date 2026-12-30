#!/usr/bin/env python3
"""Play the browser version of the game on the 'Play' page of a built website.

Usage: test_play_page.py <URL of the play page>

Waits for the black box to show up and checks that it follows the mouse.
"""
import sys
import time

import cv2
import numpy
from playwright.sync_api import sync_playwright

START_TIMEOUT_SECS = 60
# The size of the black box in pixels
BOX_SIZE = 200


def main():
    url = sys.argv[1]
    errors = []
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch()
        page = browser.new_page(viewport={"width": 1280, "height": 900})
        page.on("pageerror", lambda error: errors.append(str(error)))
        page.goto(url)
        game = page.locator("canvas.pde")

        def is_black():
            data = numpy.frombuffer(game.screenshot(), numpy.uint8)
            black = cv2.imdecode(data, cv2.IMREAD_COLOR).max(axis=2) < 50
            # Ignore the border around the game
            black[:3, :] = black[-3:, :] = black[:, :3] = black[:, -3:] = False
            return black

        def find_box():
            """Get the edges of the box: left, top, right, bottom."""
            black = is_black()
            # The text and the box are both black: the box is the widest
            columns = numpy.flatnonzero(black.sum(axis=0) > BOX_SIZE // 2)
            rows = numpy.flatnonzero(black.sum(axis=1) > BOX_SIZE // 2)
            if len(columns) == 0 or len(rows) == 0:
                return None
            return columns[0], rows[0], columns[-1], rows[-1]

        print("Waiting for the text to show up")
        deadline = time.time() + START_TIMEOUT_SECS
        while time.time() < deadline and not is_black().any():
            time.sleep(0.1)
        assert is_black().any(), "Nothing to be seen"

        for x, y in ((400, 250), (250, 150)):
            print(f"Moving the mouse to ({x}, {y})")
            game.hover(position={"x": x, "y": y})
            expected = numpy.array([x - 100, y - 100, x + 100, y + 100])
            while time.time() < deadline:
                box = find_box()
                if box and abs(numpy.array(box) - expected).max() < 6:
                    break
                time.sleep(0.1)
            print(f"The box is at {[int(i) for i in box or []]}")
            assert box and abs(numpy.array(box) - expected).max() < 6, \
                "The box does not follow the mouse"
            black = is_black()
            assert black[y, x], "The box is not black"
            assert not black[y + 98, x], "The box has no opening"
        assert not errors, errors
        browser.close()
    print("OK: the game can be played")


if __name__ == "__main__":
    main()
