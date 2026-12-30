import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.Test;

import ddf.minim.AudioPlayer;
import ddf.minim.AudioListener;
import ddf.minim.AudioEffect;
import ddf.minim.spi.AudioOut;
import ddf.minim.spi.AudioStream;

import processing.awt.PGraphicsJava2D;
import processing.core.PApplet;
import processing.core.PImage;

/// The test of each requirement of Black Box, see docs/requirements.md
public class black_box_test
{
  private static final String TEST_FILE = "tests/black_box_test.java";
  private static final String REPO_URL = "https://github.com/richelbilderbeek/black_box";

  /// The requirements that cannot be tested by code, for example because these are
  /// a matter of taste. These have another kind of proof, such as a screenshot
  private static final Set<String> UNTESTABLE_REQUIREMENTS = Set.of("R2.4");

  /// A row in a table of requirements
  private record requirement(String id, String text, String status, String proof) {}

  // Reading files

  private static String read(final String filename) throws IOException
  {
    return Files.readString(Path.of(filename));
  }

  /// All first captures of a regular expression in a text
  private static List<String> find_all(final String text, final String pattern)
  {
    final List<String> found = new ArrayList<>();
    final Matcher matcher = Pattern.compile(pattern, Pattern.MULTILINE).matcher(text);
    while (matcher.find()) found.add(matcher.group(1));
    return found;
  }

  private static List<requirement> read_requirements() throws IOException
  {
    final List<requirement> requirements = new ArrayList<>();
    final Matcher row = Pattern.compile(
      "^\\| (R\\d\\S*) \\| (.*) \\| ([^|]*) \\| ([^|]*) \\|$", Pattern.MULTILINE
    ).matcher(read("docs/requirements.md"));
    while (row.find())
    {
      requirements.add(new requirement(row.group(1), row.group(2), row.group(3), row.group(4)));
    }
    return requirements;
  }

  /// The section headings, without '## '
  private static List<String> read_headings() throws IOException
  {
    return find_all(read("docs/requirements.md"), "^## (.*)$");
  }

  /// The number of the line at which each requirement is tested.
  private static TreeMap<String, List<Integer>> find_requirement_tests() throws IOException
  {
    final TreeMap<String, List<Integer>> tests = new TreeMap<>();
    final Pattern documentation = Pattern.compile("^ */// Tests (R[\\d.]*\\d): .*");
    int line_number = 0;
    for (final String line: read(TEST_FILE).split("\n"))
    {
      ++line_number;
      final Matcher matcher = documentation.matcher(line);
      if (matcher.matches())
      {
        tests.computeIfAbsent(matcher.group(1), id -> new ArrayList<>()).add(line_number);
      }
    }
    return tests;
  }

  private static void assert_contains(final String filename, final String... texts) throws IOException
  {
    for (final String text: texts)
    {
      assertTrue("No '" + text + "' in " + filename, read(filename).contains(text));
    }
  }

  // Playing the game

  private static final int WIDTH = 1200;
  private static final int HEIGHT = 800;
  private static final int BLACK = 0xff000000;
  private static final int WHITE = 0xffffffff;

  /// The duration of one step, in milliseconds
  private static final int STEP = 17;

  /// The time at which the box is shown, in milliseconds
  private static final int START = 2301;

  /// The game, of which the test sets the time and counts the sounds
  private static class silent_game extends black_box
  {
    int m_time = 0;
    final counting_player m_roll = new counting_player();
    final counting_player m_pock = new counting_player();
    @Override public int millis() { return m_time; }
  }

  /// Counts how often a sound is played
  private static class counting_player extends AudioPlayer
  {
    int m_n_played = 0;
    counting_player() { super(null, new no_output()); }
    @Override public void play() { ++m_n_played; }
    @Override public void rewind() {}
  }

  /// A computer without sound
  private static class no_output implements AudioOut
  {
    @Override public void open() {}
    @Override public void close() {}
    @Override public javax.sound.sampled.Control[] getControls() { return new javax.sound.sampled.Control[0]; }
    @Override public javax.sound.sampled.AudioFormat getFormat() { return new javax.sound.sampled.AudioFormat(44100.0f, 16, 2, true, false); }
    @Override public int bufferSize() { return 1024; }
    @Override public void setAudioStream(final AudioStream stream) {}
    @Override @SuppressWarnings("deprecation") public void setAudioSignal(final ddf.minim.AudioSignal signal) {}
    @Override @SuppressWarnings("deprecation") public void setAudioEffect(final AudioEffect effect) {}
    @Override public void setAudioListener(final AudioListener listener) {}
  }

  /// Start the game, without showing it on a screen
  private static silent_game create_game()
  {
    final silent_game g = new silent_game();
    final PGraphicsJava2D screen = new PGraphicsJava2D();
    screen.setParent(g);
    screen.setPrimary(true);
    screen.setSize(WIDTH, HEIGHT);
    g.g = screen;
    g.width = WIDTH;
    g.height = HEIGHT;
    try
    {
      // Processing sets this when it shows a game: it has the folder 'data'
      final var folder = PApplet.class.getDeclaredField("sketchPath");
      folder.setAccessible(true);
      folder.set(g, Path.of("docs/game").toAbsolutePath().toString());
    }
    catch (final ReflectiveOperationException e)
    {
      throw new IllegalStateException(e);
    }
    screen.beginDraw();
    g.setup();
    g.roll = g.m_roll;
    g.pock = g.m_pock;
    return g;
  }

  /// Start the game and wait until the box is shown at the mouse
  private static silent_game create_started_game()
  {
    final silent_game g = create_game();
    g.m_time = START;
    g.draw();
    move_mouse(g, 600, 400);
    for (int i = 0; i != 200; ++i) wait_a_step(g);
    g.m_roll.m_n_played = 0;
    g.m_pock.m_n_played = 0;
    return g;
  }

  /// Move the mouse in one step
  private static void move_mouse(final silent_game g, final int x, final int y)
  {
    g.pmouseX = g.mouseX;
    g.pmouseY = g.mouseY;
    g.mouseX = x;
    g.mouseY = y;
    g.m_time += STEP;
    g.draw();
  }

  private static void wait_a_step(final silent_game g) { move_mouse(g, g.mouseX, g.mouseY); }

  /// Wait until a sound is played, get after how many milliseconds
  private static int wait_for(final silent_game g, final counting_player sound)
  {
    final int start = g.m_time;
    while (sound.m_n_played == 0 && g.m_time < start + 5000) wait_a_step(g);
    return g.m_time - start;
  }

  private static PImage take_screenshot(final silent_game g)
  {
    g.draw();
    return g.g.get();
  }

  private static int count_pixels(final PImage image, final int color)
  {
    image.loadPixels();
    return (int)Arrays.stream(image.pixels).filter(p -> p == color).count();
  }

  // Tests

  /// Tests R1.1: All requirements are kept in `docs/requirements.md`, in a table for each section
  @Test
  public void requirements_are_in_a_table_per_section() throws IOException
  {
    assertFalse(read_requirements().isEmpty());
    assertEquals(read_headings().size(), find_all(read("docs/requirements.md"), "^(\\| ID \\|.*)$").size());
  }

  /// Tests R1.1.1: A table of requirements has the columns 'ID' (such as `R1.1`), 'Requirement' (its text), 'Status' and 'Proof'
  @Test
  public void requirements_tables_have_the_same_columns() throws IOException
  {
    for (final String header: find_all(read("docs/requirements.md"), "^(\\| ID \\|.*)$"))
    {
      assertEquals("| ID | Requirement | Status | Proof |", header);
    }
  }

  /// Tests R1.1.2: The status of a requirement is 'Done' or 'To do'
  @Test
  public void requirements_have_a_valid_status() throws IOException
  {
    for (final requirement r: read_requirements())
    {
      assertTrue(r.id(), Set.of("Done", "To do").contains(r.status()));
    }
  }

  /// Tests R1.1.3: The proof is a test, a screenshot or a GitHub issue
  @Test
  public void requirements_have_valid_proof() throws IOException
  {
    final Pattern valid = Pattern.compile(
      Pattern.quote(REPO_URL) + "/(blob/main/" + Pattern.quote(TEST_FILE) + "#L\\d+|issues/\\d+)|(screenshots|pics)/\\w+\\.png"
    );
    for (final requirement r: read_requirements())
    {
      final List<String> links = find_all(r.proof(), "\\[\\d+\\]\\(([^)]*)\\)");
      assertFalse(r.id(), links.isEmpty());
      for (final String link: links)
      {
        assertTrue(r.id(), valid.matcher(link).matches());
        if (link.endsWith(".png")) assertTrue(link, Files.exists(Path.of("docs", link)));
      }
    }
  }

  /// Tests R1.1.4: The pieces of proof are numbered, e.g. '1, 2, 3'
  @Test
  public void requirements_proof_is_numbered() throws IOException
  {
    for (final requirement r: read_requirements())
    {
      int expected = 0;
      for (final String number: find_all(r.proof(), "\\[([^\\]]*)\\]"))
      {
        assertEquals(r.id(), String.valueOf(++expected), number);
      }
    }
  }

  /// Tests R1.1.5: The proof for a requirement with the 'To do' status always links to a GitHub issue
  @Test
  public void requirements_to_do_have_an_issue() throws IOException
  {
    for (final requirement r: read_requirements())
    {
      assertTrue(r.id(), r.status().equals("Done") || r.proof().contains("/issues/"));
    }
  }

  /// Tests R1.2: Each requirement has a number, `Ra.b` or `Ra.b.c`
  @Test
  public void requirements_have_a_number() throws IOException
  {
    for (final requirement r: read_requirements())
    {
      assertTrue(r.id(), r.id().matches("R\\d+\\.\\d+(\\.\\d+)?"));
    }
  }

  /// Tests R1.2.1: Each requirement that is done, and can be tested by code, is tested by one test
  @Test
  public void requirements_are_tested_by_one_test() throws IOException
  {
    final TreeMap<String, List<Integer>> tests = find_requirement_tests();
    final Set<String> ids = new HashSet<>();
    for (final requirement r: read_requirements())
    {
      ids.add(r.id());
      if (!r.status().equals("Done")) continue;
      final int n_tests = UNTESTABLE_REQUIREMENTS.contains(r.id()) ? 0 : 1;
      assertEquals(r.id(), n_tests, tests.getOrDefault(r.id(), List.of()).size());
    }
    for (final String id: tests.keySet()) assertTrue(id, ids.contains(id));
  }

  /// Tests R1.3: The sections, requirements and their parts are numbered successively
  @Test
  public void requirements_are_numbered_successively() throws IOException
  {
    int section = 0;
    int place = 0;
    int part = 0;
    for (final String line: read("docs/requirements.md").split("\n"))
    {
      if (line.startsWith("## "))
      {
        ++section;
        place = 0;
        assertTrue(line, line.startsWith("## " + section + ". "));
      }
      final List<String> ids = find_all(line, "^\\| (R\\d\\S*) \\|");
      if (ids.isEmpty()) continue;
      final boolean is_part = ids.get(0).chars().filter(c -> c == '.').count() == 2;
      part = is_part ? part + 1 : 0;
      if (!is_part) ++place;
      assertEquals("R" + section + "." + place + (is_part ? "." + part : ""), ids.get(0));
    }
  }

  /// Tests R1.4: When a requirement mentions another section, it links to that section
  @Test
  public void requirements_link_to_other_sections() throws IOException
  {
    final List<String> anchors = read_headings().stream()
      .map(h -> h.toLowerCase().replaceAll("[^a-z0-9 ]", "").replace(' ', '-'))
      .collect(Collectors.toList());
    for (final requirement r: read_requirements())
    {
      for (final String anchor: find_all(r.text(), "\\]\\(#([^)]*)\\)"))
      {
        assertTrue(r.id() + ": " + anchor, anchors.contains(anchor));
      }
      final String without_links = r.text().toLowerCase().replaceAll("\\[[^\\]]*\\]\\(#[^)]*\\)", "");
      assertTrue(r.id(), r.id().startsWith("R4.") || !without_links.contains("the screen"));
      assertTrue(r.id(), r.id().startsWith("R8.") || !without_links.contains("the website"));
    }
  }

  /// Tests R2.1: The player is asked to shake a marble out of a black box, by using the ears
  @Test
  public void player_is_asked_to_shake() throws IOException
  {
    assert_contains("docs/game/game.pde", "Shake the marble out of the black box", "Use your ears well!");
  }

  /// Tests R2.2: The black box follows the mouse
  @Test
  public void box_follows_the_mouse()
  {
    final silent_game g = create_started_game();
    for (final int[] place: new int[][] { {500, 350}, {700, 450}, {650, 300} })
    {
      move_mouse(g, place[0], place[1]);
      for (int i = 0; i != 200; ++i) wait_a_step(g);
      assertEquals(place[0], g.x, 0.1);
      assertEquals(place[1], g.y, 0.1);
    }
  }

  /// Tests R2.3: See the requirement
  @Test
  public void requirement_2_3_is_true() throws IOException
  {
    // The only place at which the code has the word
    assertEquals(1, find_all(read("docs/game/game.pde"), "(maze)").size());

    // It is only shared at one place
    final Pattern shared = Pattern.compile("jo" + "ke|no ma" + "ze|not a ma" + "ze", Pattern.CASE_INSENSITIVE);
    int n_shared = 0;
    try (var files = Files.walk(Path.of(".")))
    {
      for (final Path file: files.filter(Files::isRegularFile).collect(Collectors.toList()))
      {
        final String name = file.toString();
        if (name.matches("\\./(\\.git|build|processing-4\\.3|minim|site|itch_build)/.*")) continue;
        if (!name.matches(".*\\.(md|pde|java|html|toml|css|sh|py|yaml|desktop|6)")
          && !name.startsWith("./debian/")) continue;
        for (final String line: read(name).split("\n"))
        {
          if (!shared.matcher(line).find()) continue;
          assertTrue(name + ": " + line, name.equals("./docs/requirements.md") && line.startsWith("| R2.3 |"));
          ++n_shared;
        }
      }
    }
    assertEquals(1, n_shared);
  }

  /// Tests R3.1: When the player moves the box only sideways, the marble is heard rolling within 0.05 seconds
  @Test
  public void marble_rolls()
  {
    for (final int distance: new int[] { -20, -2, 2, 20 })
    {
      final silent_game g = create_started_game();
      move_mouse(g, g.mouseX + distance, g.mouseY);
      assertEquals(0, g.m_roll.m_n_played);
      assertTrue(wait_for(g, g.m_roll) <= 50 + STEP);
      assertEquals(1, g.m_roll.m_n_played);
    }
    // Not when also moving up or down, nor when hardly moving
    for (final int[] distance: new int[][] { {20, 1}, {20, -1}, {1, 0}, {-1, 0} })
    {
      final silent_game g = create_started_game();
      move_mouse(g, g.mouseX + distance[0], g.mouseY + distance[1]);
      wait_for(g, g.m_roll);
      assertEquals(0, g.m_roll.m_n_played);
    }
  }

  /// Tests R3.2: After it has rolled, the marble is heard hitting something within 0.5 seconds
  @Test
  public void marble_hits_something_after_rolling()
  {
    for (int i = 0; i != 100; ++i)
    {
      final silent_game g = create_game();
      g.m_time = START;
      g.draw();
      move_mouse(g, 20, 0);
      wait_for(g, g.m_roll);
      assertEquals(1, g.m_roll.m_n_played);
      assertEquals(0, g.m_pock.m_n_played);
      assertTrue(wait_for(g, g.m_pock) <= 500 + STEP);
      assertEquals(1, g.m_pock.m_n_played);
    }
  }

  /// Tests R3.3: When the player shakes the box, the marble is heard hitting something within 0.41 seconds
  @Test
  public void marble_hits_something_when_shaking()
  {
    for (final int[] distance: new int[][] { {31, 5}, {-31, 5}, {0, 31} })
    {
      final silent_game g = create_started_game();
      move_mouse(g, g.mouseX + distance[0], g.mouseY + distance[1]);
      assertTrue(wait_for(g, g.m_pock) <= 410 + STEP);
      assertEquals(1, g.m_pock.m_n_played);
      assertEquals(0, g.m_roll.m_n_played);
    }
    // Not when moving slower or up
    for (final int[] distance: new int[][] { {30, 5}, {-30, 5}, {0, 30}, {0, -100} })
    {
      final silent_game g = create_started_game();
      move_mouse(g, g.mouseX + distance[0], g.mouseY + distance[1]);
      wait_for(g, g.m_pock);
      assertEquals(0, g.m_pock.m_n_played);
    }
  }

  /// Tests R3.4: When the player does not move the box, the marble is silent
  @Test
  public void marble_is_silent_without_moving()
  {
    final silent_game g = create_started_game();
    for (int i = 0; i != 1000; ++i) wait_a_step(g);
    assertEquals(0, g.m_roll.m_n_played);
    assertEquals(0, g.m_pock.m_n_played);
  }

  /// Tests R3.5: On a computer without sound, the game can still be played
  @Test
  public void game_can_be_played_without_sound()
  {
    final silent_game g = create_started_game();
    g.roll = null;
    g.pock = null;
    move_mouse(g, g.mouseX + 100, g.mouseY);
    for (int i = 0; i != 200; ++i) wait_a_step(g);
    move_mouse(g, g.mouseX, g.mouseY + 100);
    for (int i = 0; i != 200; ++i) wait_a_step(g);
    assertEquals(700, g.x, 0.1);
    assertEquals(500, g.y, 0.1);
  }

  /// Tests R3.6: All sounds are in the public domain and their makers are acknowledged on the website
  @Test
  public void sounds_are_acknowledged() throws IOException
  {
    try (var files = Files.list(Path.of("docs/game/data")))
    {
      for (final Path file: files.collect(Collectors.toList()))
      {
        // Named by Freesound: '[number]__[maker]__[title].wav'
        final String[] parts = file.getFileName().toString().split("__");
        assertEquals(3, parts.length);
        final List<String> rows = find_all(read("docs/README.md"), "^(\\| `" + Pattern.quote(file.getFileName().toString()) + "`.*)$");
        assertEquals(parts[2], 1, rows.size());
        assertTrue(rows.get(0).contains("https://freesound.org/people/" + parts[1] + "/sounds/" + parts[0] + "/"));
        assertTrue(rows.get(0).contains("https://creativecommons.org/publicdomain/zero/1.0/"));
      }
    }
    for (final String sound: find_all(read("docs/game/game.pde"), "loadFile\\(\"(.*?)\"\\)"))
    {
      assertTrue(sound, Files.exists(Path.of("docs/game/data", sound)));
      assert_contains("debian/copyright", "docs/game/data/" + sound);
      assert_contains("build.sh", sound);
    }
  }

  /// Tests R4.1: The game starts with showing the text 'Generating maze' for 2.3 seconds
  @Test
  public void game_starts_with_loading() throws IOException
  {
    assert_contains("docs/game/game.pde", "text(\"Generating maze\", width / 2, height / 2);");
    final silent_game g = create_game();
    final Set<Integer> n_blacks = new HashSet<>();
    for (g.m_time = 0; g.m_time <= 2300; g.m_time += 100) n_blacks.add(count_pixels(take_screenshot(g), BLACK));
    // The same text all the time, no box
    assertEquals(1, n_blacks.size());
    final int n_black = n_blacks.iterator().next();
    assertTrue(n_black > 50 && n_black < 5000);
    g.m_time = 2301;
    g.draw();
    assertTrue(count_pixels(take_screenshot(g), BLACK) > 5000);
  }

  /// Tests R4.2: The screen shows a black box, with a white opening in the middle of its bottom
  @Test
  public void box_has_an_opening()
  {
    final PImage image = take_screenshot(create_started_game());
    for (final int[] place: new int[][] { {600, 400}, {310, 110}, {890, 110}, {310, 690}, {890, 690}, {600, 690} })
    {
      assertEquals(BLACK, image.get(place[0], place[1]));
    }
    for (final int[] place: new int[][] { {290, 400}, {910, 400}, {600, 90}, {600, 710}, {600, 698} })
    {
      assertEquals(WHITE, image.get(place[0], place[1]));
    }
  }

  /// Tests R4.3: In each step, the box moves 10% of the distance to the mouse
  @Test
  public void box_moves_smoothly()
  {
    final silent_game g = create_started_game();
    move_mouse(g, 700, 500);
    assertEquals(610.0, g.x, 0.1);
    assertEquals(410.0, g.y, 0.1);
    wait_a_step(g);
    assertEquals(619.0, g.x, 0.1);
    assertEquals(419.0, g.y, 0.1);
  }

  /// Tests R4.4: The screen shows what the player has to do
  @Test
  public void screen_shows_what_to_do()
  {
    final PImage image = take_screenshot(create_started_game());
    // Two lines of text
    assertTrue(count_pixels(image.get(0, 0, 290, 28), BLACK) > 50);
    assertTrue(count_pixels(image.get(0, 32, 290, 28), BLACK) > 50);
  }

  /// Tests R4.5: The desktop version is 1200 x 800 pixels, the browser version is 640 x 400 pixels
  @Test
  public void game_has_a_fixed_size() throws Exception
  {
    // This shows the game on the screen
    final black_box g = new black_box();
    PApplet.runSketch(new String[] { "black_box" }, g);
    final long timeout = System.nanoTime() + 60_000_000_000L;
    while (g.frameCount < 5 && System.nanoTime() < timeout) Thread.sleep(1);
    g.noLoop();
    g.getSurface().setVisible(false);
    assertTrue(g.frameCount >= 5);
    assertEquals(1200, g.width);
    assertEquals(800, g.height);
    assert_contains("docs/game_without_libraries/game_without_libraries.pde", "size(640,400);");
  }

  /// Tests R4.6: All that can be seen is drawn by the game itself
  @Test
  public void game_has_no_images() throws IOException
  {
    assertFalse(read("docs/game/game.pde").contains("loadImage"));
    try (var files = Files.list(Path.of("docs/game/data")))
    {
      assertTrue(files.allMatch(f -> f.toString().endsWith(".wav")));
    }
  }

  /// Tests R5.1: The code is at <https://github.com/richelbilderbeek/black_box>
  @Test
  public void code_is_on_github() throws IOException
  {
    assert_contains("zensical.toml", "repo_url = \"" + REPO_URL + "\"");
  }

  /// Tests R5.2: Written in Processing 4
  @Test
  public void code_is_processing_4() throws IOException
  {
    assertTrue(PApplet.class.isAssignableFrom(black_box.class));
    assert_contains("build.sh", "./processing-4.3/processing-java", "docs/game/game.pde");
  }

  /// Tests R5.3: The browser version is the same code, run by Processing.js
  @Test
  public void browser_version_is_the_same_code() throws IOException
  {
    // Without the lines about sound and with the size of the browser version
    final String browser_code = Arrays.stream(read("docs/game/game.pde").split("\n"))
      .filter(line -> line.matches(".*t_(pock|roll).*") || !line.matches(".*([Mm]inim|AudioPlayer|pock\\.|roll\\.).*"))
      .map(line -> line.matches("final int player_.*") ? line.replace("600", "200") : line)
      .map(line -> line.replace("size(1200,800);", "size(640,400);"))
      .collect(Collectors.joining("\n"));
    // If this fails, run 'scripts/create_game_no_libraries.sh'
    assertEquals(browser_code, read("docs/game_without_libraries/game_without_libraries.pde").stripTrailing());
    assert_contains("zensical.toml", "processing.js/1.6.6");
  }

  /// Tests R5.4: The game is free software, with the GPL 3.0 license
  @Test
  public void license_is_gpl3() throws IOException
  {
    assert_contains("LICENSE", "GNU GENERAL PUBLIC LICENSE", "Version 3");
  }

  /// Tests R5.5: Black Box has a 100% code coverage
  @Test
  public void code_coverage_is_complete() throws IOException
  {
    // This fails if the code coverage is below 100%
    assert_contains("test.sh", "java -cp \"build/tests:${jacoco}\" coverage_report", "docs/game/game.pde");
    assert_contains(".github/workflows/check_build.yaml", "./test.sh");
    // The only other code is made from this
    try (var files = Files.walk(Path.of("docs")))
    {
      assertEquals(2, files.filter(f -> f.toString().endsWith(".pde")).count());
    }
  }

  /// Tests R5.6: The proof of a requirement that is tested by code is a direct link to its test
  @Test
  public void requirements_link_to_their_test() throws IOException
  {
    final TreeMap<String, List<Integer>> tests = find_requirement_tests();
    for (final requirement r: read_requirements())
    {
      if (!r.status().equals("Done") || UNTESTABLE_REQUIREMENTS.contains(r.id())) continue;
      // If this fails, run 'scripts/update_requirements_proof.py'
      final String link = REPO_URL + "/blob/main/" + TEST_FILE + "#L" + tests.get(r.id()).get(0) + ")";
      assertTrue(r.id(), r.proof().contains(link));
    }
  }

  /// Tests R6.1: The game is cross-platform: it runs on Linux and Windows
  @Test
  public void game_runs_on_linux_and_windows() throws IOException
  {
    assert_contains(".github/workflows/build_game.yaml", "build_linux:", "build_windows:");
  }

  /// Tests R6.2: The Windows version can be downloaded and runs without installing Java or Processing
  @Test
  public void windows_version_is_self_contained() throws IOException
  {
    assert_contains("docs/README.md", "black_box_windows.zip");
    assert_contains(".github/workflows/build_game.yaml", "keep running without Java or Processing being installed");
  }

  /// Tests R6.3: The game can be played in a web browser
  @Test
  public void game_can_be_played_in_a_browser() throws IOException
  {
    assert_contains("docs/game_without_libraries/README.md", "data-src=\"game_without_libraries.pde\"");
  }

  /// Tests R6.4: The game can be played on itch.io
  @Test
  public void game_is_on_itch() throws IOException
  {
    assert_contains("docs/README.md", "https://richelbilderbeek.itch.io/black-box");
  }

  /// Tests R6.5: Every change to the game is uploaded to itch.io automatically
  @Test
  public void game_is_uploaded_to_itch() throws IOException
  {
    assert_contains(".github/workflows/release_itch.yaml",
      "- docs/game_without_libraries/game_without_libraries.pde", "butler push");
  }

  /// Tests R6.6: The game can be downloaded as a Debian package
  @Test
  public void game_is_a_debian_package() throws IOException
  {
    assert_contains("docs/README.md", "https://richelbilderbeek.github.io/black_box/black_box.deb");
    assert_contains("debian/control", "Package: black-box");
    assert_contains(".github/workflows/create_zensical_website.yaml", "name: black_box_debian");
  }

  /// Tests R7.1: A CI script checks that the game builds and that its tests pass
  @Test
  public void ci_builds_and_tests() throws IOException
  {
    assert_contains(".github/workflows/check_build.yaml", "run: ./test.sh");
    assert_contains("test.sh", "./build.sh", "org.junit.runner.JUnitCore black_box_test");
  }

  /// Tests R7.2: A CI script checks that the code coverage is 100%
  @Test
  public void ci_checks_coverage() throws IOException
  {
    assert_contains(".github/workflows/check_build.yaml", "fail if a test fails or if the code coverage is below 100%");
  }

  /// Tests R7.3: A CI script checks that the desktop versions start and keep running
  @Test
  public void ci_starts_the_desktop_versions() throws IOException
  {
    final String script = read(".github/workflows/build_game.yaml");
    assertEquals(2, find_all(script, "(The game must start and keep running)").size());
  }

  /// Tests R7.4: A CI script checks that the browser version works, by playing it in a browser
  @Test
  public void ci_plays_the_browser_version() throws IOException
  {
    assert_contains(".github/workflows/build_game.yaml", "python scripts/test_play_page.py");
  }

  /// Tests R7.5: A CI script checks the style of all Markdown files
  @Test
  public void ci_checks_markdown() throws IOException
  {
    assert_contains(".github/workflows/check_markdown.yaml", "markdownlint");
  }

  /// Tests R7.6: A CI script checks the spelling of all Markdown files
  @Test
  public void ci_checks_spelling() throws IOException
  {
    assert_contains(".github/workflows/check_spelling.yaml", "pyspelling");
  }

  /// Tests R7.7: A CI script checks for broken links
  @Test
  public void ci_checks_links() throws IOException
  {
    assert_contains(".github/workflows/check_links.yaml", "link-check");
  }

  /// Tests R7.8: A CI script checks that the Debian package installs, runs and uninstalls
  @Test
  public void ci_checks_the_debian_package() throws IOException
  {
    assert_contains(".github/workflows/build_game.yaml", "\"debian:13\"", "\"ubuntu:24.04\"",
      "The package must install", "The installed game must run on a screen", "The package must uninstall");
  }

  /// Tests R7.9: The game's code coverage is displayed as a badge in the root `README.md` file
  @Test
  public void readme_shows_code_coverage_badge() throws IOException
  {
    final String readme = read("README.md");
    assertTrue(readme.contains("codecov.io/gh/richelbilderbeek/"));
    assertTrue(readme.contains("badge.svg"));
  }

  /// Tests R8.1: There is a Zensical website about the game, that is updated by a CI script
  @Test
  public void website_is_updated_by_ci() throws IOException
  {
    assert_contains(".github/workflows/create_zensical_website.yaml", "zensical build", "actions/deploy-pages");
  }

  /// Tests R8.2: The 'Play' page has the game, playable in the browser
  @Test
  public void play_page_has_the_game() throws IOException
  {
    assert_contains("zensical.toml", "{ \"Play\" = \"game_without_libraries/README.md\" }");
    assert_contains("docs/game_without_libraries/README.md", "<canvas class=\"pde\"");
  }

  /// Tests R8.3: The 'Devlog' page has the posts of the devlog on itch.io, newest first
  @Test
  public void devlog_is_newest_first() throws IOException
  {
    final List<String> dates = find_all(read("docs/devlog.md"), "^(\\d{4}-\\d{2}-\\d{2})\\. ");
    assertFalse(dates.isEmpty());
    final List<String> sorted = new ArrayList<>(dates);
    sorted.sort(Collections.reverseOrder());
    assertEquals(sorted, dates);
  }

  /// Tests R8.4: The visitors of each page are counted with GoatCounter, without using cookies
  @Test
  public void visitors_are_counted() throws IOException
  {
    assert_contains("zensical.toml", "javascripts/goatcounter.js");
    assert_contains("docs/javascripts/goatcounter.js", "goatcounter.com");
  }

  /// Tests R8.5: The 'Screenshots' page shows screenshots of new features in later releases
  @Test
  public void screenshots_page_shows_new_features() throws IOException
  {
    assert_contains("zensical.toml", "{ \"Screenshots\" = \"screenshots.md\" }");
    final String page = read("docs/screenshots.md");
    assertTrue(find_all(page, "^## (Version \\d+\\.\\d+)$").size() > 1);
    // Each version says what is new and shows it
    final String[] sections = page.split("\n## ");
    for (int i = 1; i != sections.length; ++i)
    {
      assertTrue(sections[i], sections[i].contains("\nNew: "));
      final List<String> pictures = find_all(sections[i], "!\\[[^\\]]+\\]\\(([^)]+)\\)");
      assertFalse(sections[i], pictures.isEmpty());
      for (final String picture: pictures) assertTrue(picture, Files.exists(Path.of("docs", picture)));
    }
  }

  /// Tests R8.6: The website matches the theme of the game and uses in-game sprites
  @Test
  public void website_uses_in_game_sprites() throws IOException
  {
    assert_contains("zensical.toml", "\"stylesheets/black_box.css\"");
    assert_contains("docs/stylesheets/black_box.css", "url(\"../black_box.svg\")");
    // A black box with a white opening, as in the game
    assert_contains("docs/black_box.svg", "fill=\"#000\"", "fill=\"#fff\"");
  }
}
