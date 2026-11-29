package org.openmaptiles.layers;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Guards {@link org.openmaptiles.addons.layers.LmLeafType}, which adds the ZTM 404 forest type to the polygon the
 * upstream {@code landcover} layer emitted rather than emitting one of its own. Every test asserts a single feature: a
 * second one would mean the decoration had turned into duplicated geometry.
 * <p>
 * It lives in this package only because {@code AbstractLayerTest}'s members are package-private; the Lm prefix keeps it
 * from ever colliding with a file of the same name arriving from upstream.
 */
class LmLeafTypeTest extends AbstractLayerTest {

  @Test
  void leafTypeLandsOnTheUpstreamWoodPolygon() {
    // one feature, not two, and it still carries upstream's own class and subclass
    assertFeatures(14, List.of(Map.of(
      "_layer", "landcover",
      "_type", "polygon",
      "class", "wood",
      "subclass", "forest",
      "leaf_type", "needleleaved"
    )), process(polygonFeature(Map.of(
      "landuse", "forest",
      "leaf_type", "needleleaved"
    ))));
  }

  @Test
  void naturalWoodWorksTheSameWay() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "landcover",
      "subclass", "wood",
      "leaf_type", "broadleaved"
    )), process(polygonFeature(Map.of(
      "natural", "wood",
      "leaf_type", "broadleaved"
    ))));
  }

  @Test
  void itIsWithheldAtTheZoomsWhereUpstreamMergesWoodland() {
    // z13 is the top of the z7-13 band where touching wood polygons are merged, and merging only
    // joins features with identical attributes -- a leaf type here would split those merges and
    // cost far more than the attribute is worth at a zoom that cannot draw the distinction
    assertFeatures(13, List.of(Map.of(
      "_layer", "landcover",
      "class", "wood",
      "leaf_type", "<null>"
    )), process(polygonFeature(Map.of(
      "landuse", "forest",
      "leaf_type", "mixed"
    ))));
  }

  @Test
  void aValueNoStyleCanDrawIsDropped() {
    // "coniferous" is the common mistake for needleleaved; it is leaf_cycle vocabulary
    assertFeatures(14, List.of(Map.of(
      "_layer", "landcover",
      "class", "wood",
      "leaf_type", "<null>"
    )), process(polygonFeature(Map.of(
      "landuse", "forest",
      "leaf_type", "coniferous"
    ))));
  }

  @Test
  void anOrchardIsLeftAlone() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "landcover",
      "subclass", "orchard",
      "leaf_type", "<null>"
    )), process(polygonFeature(Map.of(
      "landuse", "orchard",
      "leaf_type", "broadleaved"
    ))));
  }

  @Test
  void untaggedWoodlandCostsNothing() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "landcover",
      "class", "wood",
      "leaf_type", "<null>"
    )), process(polygonFeature(Map.of(
      "natural", "wood"
    ))));
  }
}
