package org.openmaptiles.layers;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Guards {@link org.openmaptiles.addons.layers.LmPark}, which adds the IUCN-aligned {@code protect_class} (ZTM 522) to
 * the features the upstream {@code park} layer emitted rather than emitting any of its own.
 * <p>
 * It lives in this package only because {@code AbstractLayerTest}'s members are package-private; the Lm prefix keeps it
 * from ever colliding with a file of the same name arriving from upstream.
 */
class LmParkTest extends AbstractLayerTest {

  @Test
  void protectClassLandsOnTheUpstreamOutline() {
    // z5 rather than z14: paired with the withheld case at z4 it pins PROTECT_CLASS_MIN_ZOOM
    // to exactly 5, where asserting at z14 would leave any gate up to 14 passing
    assertFeatures(5, List.of(Map.of(
      "_layer", "park",
      "_type", "polygon",
      "class", "protected_area",
      "protect_class", 4
    )), process(polygonFeature(Map.of(
      "boundary", "protected_area",
      "protect_class", "4"
    ))));
  }

  @Test
  void iucnSubCategoriesKeepTheirNumber() {
    // IUCN writes the strict reserve as Ia and Ib; both are protection class 1
    assertFeatures(14, List.of(Map.of(
      "_layer", "park",
      "protect_class", 1
    )), process(polygonFeature(Map.of(
      "boundary", "protected_area",
      "protect_class", "1a"
    ))));
  }

  @Test
  void aProtectionTitleInTheWrongKeyIsDroppedRatherThanGuessedAt() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "park",
      "class", "nature_reserve",
      "protect_class", "<null>"
    )), process(polygonFeature(Map.of(
      "leisure", "nature_reserve",
      "protect_class", "nature_reserve"
    ))));
  }

  @Test
  void bothTheOutlineAndItsLabelCarryIt() {
    // a named area gets two features out of upstream, and either can be the one a style reaches for
    assertFeatures(14, List.of(Map.of(
      "_layer", "park",
      "_type", "polygon",
      "protect_class", 2
    ), Map.of(
      "_layer", "park",
      "_type", "point",
      "protect_class", 2
    )), process(polygonFeature(Map.of(
      "boundary", "national_park",
      "name", "Krkonossky narodni park",
      "protect_class", "2"
    ))));
  }

  @Test
  void itIsWithheldWhereUpstreamWithholdsItsOwnClass() {
    assertFeatures(4, List.of(Map.of(
      "_layer", "park",
      "class", "<null>",
      "protect_class", "<null>"
    )), process(polygonFeature(Map.of(
      "boundary", "protected_area",
      "protect_class", "4"
    ))));
  }

  @Test
  void anAreaWithoutTheTagCostsNothing() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "park",
      "protect_class", "<null>"
    )), process(polygonFeature(Map.of(
      "boundary", "protected_area"
    ))));
  }
}
