package org.openmaptiles.layers;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Guards {@link org.openmaptiles.addons.layers.LmBuilding}, which adds its attribute to the feature the upstream
 * {@code building} layer emitted rather than emitting one of its own. That relies on add-on handlers running after
 * upstream ones, which is an upstream implementation detail -- these tests are what turns a change in it into a failure
 * instead of quietly wrong data.
 * <p>
 * It lives in this package only because {@code AbstractLayerTest}'s members are package-private; the Lm prefix keeps it
 * from ever colliding with a file of the same name arriving from upstream.
 */
class LmBuildingTest extends AbstractLayerTest {

  @Test
  void classIsAddedToTheUpstreamBuildingFeature() {
    // one feature, not two, and it carries upstream's render_height as well as our class:
    // the attribute landed on the polygon upstream had already emitted
    assertFeatures(14, List.of(Map.of(
      "_layer", "building",
      "_type", "polygon",
      "class", "religious",
      "render_height", 5
    )), process(polygonFeature(Map.of(
      "building", "church"
    ))));
  }

  @Test
  void groupedValuesShareOneClass() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "building",
      "class", "industrial"
    )), process(polygonFeature(Map.of(
      "building", "warehouse"
    ))));
  }

  @Test
  void plainBuildingsCarryNoClass() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "building",
      "class", "<null>"
    )), process(polygonFeature(Map.of(
      "building", "yes"
    ))));
  }

  @Test
  void tagsOutsideTheBuildingKeyAreReachableToo() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "building",
      "class", "cooling_tower"
    )), process(polygonFeature(Map.of(
      // building=industrial, not building=yes: a cooling tower is routinely tagged both ways, and
      // with a value that matches nothing this test would pass whatever order the entries are in
      "building", "industrial",
      "man_made", "cooling_tower"
    ))));
  }

  @Test
  void classIsWithheldAtTheZoomWhereUpstreamMergesPolygons() {
    assertFeatures(13, List.of(Map.of(
      "_layer", "building",
      "class", "<null>"
    )), process(polygonFeature(Map.of(
      "building", "church"
    ))));
  }
}
