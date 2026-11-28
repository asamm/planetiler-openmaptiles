package org.openmaptiles.layers;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Guards {@link org.openmaptiles.addons.layers.LmRailway}, which adds the ZTM 201-204 equipment attributes to the
 * feature the upstream {@code transportation} layer emitted rather than emitting one of its own. Every test here
 * asserts a single feature, which is the point: a second one would mean the decoration had turned into duplicated
 * geometry.
 * <p>
 * It lives in this package only because {@code AbstractLayerTest}'s members are package-private; the Lm prefix keeps it
 * from ever colliding with a file of the same name arriving from upstream.
 */
class LmRailwayTest extends AbstractLayerTest {

  @Test
  void equipmentLandsOnTheUpstreamRailwayFeature() {
    // one feature, not two, and it still carries upstream's own class and subclass
    assertFeatures(14, List.of(Map.of(
      "_layer", "transportation",
      "_type", "line",
      "class", "rail",
      "subclass", "rail",
      "electrified", 1,
      "tracks", 2,
      "usage", "main"
    )), process(lineFeature(Map.of(
      "railway", "rail",
      "electrified", "contact_line",
      "tracks", "2",
      "usage", "main"
    ))));
  }

  @Test
  void anUnelectrifiedLineSaysNothing() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "transportation",
      "electrified", "<null>",
      "usage", "branch"
    )), process(lineFeature(Map.of(
      "railway", "rail",
      "electrified", "no",
      "usage", "branch"
    ))));
  }

  @Test
  void aLineThatChangesSystemMidWayIsStillElectrified() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "transportation",
      "electrified", 1
    )), process(lineFeature(Map.of(
      "railway", "rail",
      "electrified", "contact_line;rail"
    ))));
  }

  @Test
  void anUncountableTrackCountIsDroppedRatherThanGuessed() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "transportation",
      "tracks", "<null>",
      "electrified", 1
    )), process(lineFeature(Map.of(
      "railway", "rail",
      "electrified", "yes",
      "tracks", "2;1"
    ))));
  }

  @Test
  void aMistypedYardWidthDoesNotReachTheTiles() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "transportation",
      "tracks", "<null>"
    )), process(lineFeature(Map.of(
      "railway", "rail",
      "tracks", "40"
    ))));
  }

  @Test
  void equipmentIsWithheldBelowTheZoomThatCouldDrawIt() {
    // z11: the line is a hairline, so the ties and the doubling have nowhere to go,
    // but usage is a width and is already worth having
    assertFeatures(11, List.of(Map.of(
      "_layer", "transportation",
      "electrified", "<null>",
      "tracks", "<null>",
      "usage", "main"
    )), process(lineFeature(Map.of(
      "railway", "rail",
      "electrified", "contact_line",
      "tracks", "2",
      "usage", "main"
    ))));
  }

  @Test
  void usageIsWithheldAtTheZoomWhereEveryVisibleLineIsAMainLine() {
    assertFeatures(8, List.of(Map.of(
      "_layer", "transportation",
      "usage", "<null>"
    )), process(lineFeature(Map.of(
      "railway", "rail",
      "usage", "main"
    ))));
  }

  @Test
  void narrowGaugeIsEquippedToo() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "transportation",
      "subclass", "narrow_gauge",
      "electrified", 1,
      "tracks", 1
    )), process(lineFeature(Map.of(
      "railway", "narrow_gauge",
      "electrified", "contact_line",
      "tracks", "1"
    ))));
  }

  @Test
  void tramsAreLeftAlone() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "transportation",
      "class", "transit",
      "subclass", "tram",
      "electrified", "<null>"
    )), process(lineFeature(Map.of(
      "railway", "tram",
      "electrified", "contact_line"
    ))));
  }

  @Test
  void anUntaggedLineCostsNothing() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "transportation",
      "electrified", "<null>",
      "tracks", "<null>",
      "usage", "<null>"
    )), process(lineFeature(Map.of(
      "railway", "rail"
    ))));
  }
}
