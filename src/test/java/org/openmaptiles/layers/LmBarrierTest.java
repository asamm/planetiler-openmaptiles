package org.openmaptiles.layers;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Guards the two classes added to {@link org.openmaptiles.addons.layers.Barrier} for ZTM 312 (hraz) and ZTM 414 (lesni
 * prusek), together with the embankment they sit beside.
 * <p>
 * It lives in this package only because {@code AbstractLayerTest}'s members are package-private; the Lm prefix keeps it
 * from ever colliding with a file of the same name arriving from upstream.
 */
class LmBarrierTest extends AbstractLayerTest {

  @Test
  void dykeIsItsOwnClass() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "barrier",
      "_type", "line",
      "class", "dyke"
    )), process(lineFeature(Map.of(
      "man_made", "dyke"
    ))));
  }

  @Test
  void cutlineIsItsOwnClass() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "barrier",
      "_type", "line",
      "class", "cutline"
    )), process(lineFeature(Map.of(
      "man_made", "cutline"
    ))));
  }

  @Test
  void theEmbankmentItSitsBesideStillWorks() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "barrier",
      "class", "embankment"
    )), process(lineFeature(Map.of(
      "man_made", "embankment"
    ))));
  }
}
