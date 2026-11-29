package org.openmaptiles.layers;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Guards the classes added to {@code OUTDOOR_POI_CLASS_MAPPING} for the ZTM structures the tileset was missing, and the
 * entry ORDER two of them depend on: MultiExpression returns the first matching entry, so a chateau or a transmitter
 * mast is only reported correctly while its entry stays above the broader one.
 * <p>
 * It lives in this package only because {@code AbstractLayerTest}'s members are package-private; the Lm prefix keeps it
 * from ever colliding with a file of the same name arriving from upstream.
 */
class LmOutdoorPoiTest extends AbstractLayerTest {

  @Test
  void chimneyBecomesAPoi() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "_type", "point",
      "class", "chimney"
    )), process(pointFeature(Map.of(
      "man_made", "chimney"
    ))));
  }

  @Test
  void aStructureDrawnAsAnOpenLineIsNotAPoi() {
    // upstream's TransportationTest feeds exactly this -- a storage tank along a driveway --
    // and planetiler would otherwise hand the layer a centroid for it
    assertFeatures(14, List.of(), process(lineFeature(Map.of(
      "man_made", "storage_tank",
      "service", "driveway"
    ))));
  }

  @Test
  void anAreaMappedStructureIsStillAPoi() {
    // the accepting half of the same guard, and the half that carries the data: tanks, silos,
    // chimneys and water towers are mapped as closed ways far more often than as nodes. It has to
    // be closedWayFeature rather than polygonFeature -- the latter hands planetiler a ready-made
    // JTS polygon, for which canBePolygon() is true before the guard's logic is reached at all.
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "_type", "point",
      "class", "storage_tank"
    )), process(closedWayFeature(Map.of(
      "man_made", "storage_tank"
    ))));
  }

  @Test
  void aRuinedChateauIsDrawnAsARuin() {
    // the castle_type entries sit above "ruins" because they have to sit above "castle", so without
    // an explicit exception a zricenina zamku would have acquired the intact ZTM 146 symbol
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "ruins"
    ), Map.of(
      // upstream's own poi layer reports historic=ruins as well; it is not ours to change
      "_layer", "poi",
      "subclass", "ruins"
    )), process(pointFeature(Map.of(
      "historic", "ruins",
      "castle_type", "stately"
    ))));
  }

  @Test
  void aRuinedFortressIsDrawnAsARuinToo() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "ruins"
    ), Map.of(
      // upstream's own poi layer reports historic=ruins as well; it is not ours to change
      "_layer", "poi",
      "subclass", "ruins"
    )), process(pointFeature(Map.of(
      "historic", "ruins",
      "castle_type", "fortress"
    ))));
  }

  @Test
  void aRuinedWindmillIsDrawnAsARuin() {
    // "ruins" precedes "windmill" in the mapping and that is deliberate: the same rule as the two
    // tests above, reached here by entry order rather than by an exception
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "ruins"
    ), Map.of(
      // upstream's own poi layer reports historic=ruins as well; it is not ours to change
      "_layer", "poi",
      "subclass", "ruins"
    )), process(pointFeature(Map.of(
      "man_made", "windmill",
      "historic", "ruins"
    ))));
  }

  @Test
  void waysideCrossBecomesAPoi() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "wayside_cross"
    )), process(pointFeature(Map.of(
      "historic", "wayside_cross"
    ))));
  }

  @Test
  void aTransmitterMastReadsAsTheTransmitter() {
    // both entries match; communication_tower is declared first and must win
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "communication_tower"
    )), process(pointFeature(Map.of(
      "man_made", "mast",
      "tower:type", "communication"
    ))));
  }

  @Test
  void aPlainMastIsStillAMast() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "mast"
    )), process(pointFeature(Map.of(
      "man_made", "mast"
    ))));
  }

  @Test
  void chateauIsToldApartFromCastle() {
    // ZTM 146 zamek. A chateau is tagged historic=castle too, so this only holds while the
    // castle_type entry stays above the plain castle one.
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "chateau"
    ), Map.of(
      // upstream's own poi layer emits the castle as well, and always has
      "_layer", "poi",
      "class", "castle"
    )), process(pointFeature(Map.of(
      "historic", "castle",
      "castle_type", "stately"
    ))));
  }

  @Test
  void fortressIsNoLongerShadowedByCastle() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "fortress"
    ), Map.of(
      // upstream's own poi layer emits the castle as well, and always has
      "_layer", "poi",
      "class", "castle"
    )), process(pointFeature(Map.of(
      "historic", "castle",
      "castle_type", "fortress"
    ))));
  }

  @Test
  void anUntypedCastleStaysACastle() {
    assertFeatures(14, List.of(Map.of(
      "_layer", "outdoor_poi",
      "class", "castle"
    ), Map.of(
      // upstream's own poi layer emits the castle as well, and always has
      "_layer", "poi",
      "class", "castle"
    )), process(pointFeature(Map.of(
      "historic", "castle"
    ))));
  }
}
