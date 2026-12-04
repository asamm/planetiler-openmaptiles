package org.openmaptiles.layers;

import static org.openmaptiles.addons.layers.LmPlace.getSortKey;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Guards {@link org.openmaptiles.addons.layers.LmPlace}, which carries the four {@code place=*} values upstream's
 * {@code Place} drops -- {@code locality}, {@code farm}, {@code square} and {@code allotments} -- into the same
 * {@code place} layer the settlements go to.
 * <p>
 * It lives in this package only because {@code AbstractLayerTest}'s members are package-private; the Lm prefix keeps it
 * from ever colliding with a file of the same name arriving from upstream.
 */
class LmPlaceTest extends AbstractLayerTest {

  @Test
  void aLocalityReachesTheTile() {
    // the whole point of the layer: nearly two million worldwide, 37 253 named ones in Czechia, and upstream's
    // mapping drops every one of them
    assertFeatures(13, List.of(Map.of(
      "_layer", "place",
      "_type", "point",
      "_minzoom", 13,
      "class", "locality",
      "name", "Na Vyhlídce"
    )), process(pointFeature(Map.of(
      "place", "locality",
      "name", "Na Vyhlídce"
    ))));
  }

  @Test
  void aSquareMappedAsAnAreaStillGetsItsLabel() {
    // the test that earns the design. 90% of place=square is a way or a relation, so the points-only mapping that
    // upstream uses - and that the schema audit proposed copying - would drop nine squares in ten.
    //
    // closedWayFeature, not polygonFeature: the latter hands planetiler a ready-made JTS polygon, so the geometry
    // guard is never exercised.
    assertFeatures(14, List.of(Map.of(
      "_layer", "place",
      "_type", "point",
      "_minzoom", 14,
      "class", "square",
      "name", "Václavské náměstí"
    )), process(closedWayFeature(Map.of(
      "place", "square",
      "name", "Václavské náměstí"
    ))));
  }

  @Test
  void anAllotmentColonyMappedAsAnAreaGetsItsLabel() {
    // same shape, same reason: 89% of place=allotments is not a node. The area itself already arrives from
    // landcover; only the name was missing.
    assertFeatures(14, List.of(Map.of(
      "_layer", "place",
      "_type", "point",
      "_minzoom", 14,
      "class", "allotments",
      "name", "Zahrádky Jarov"
    )), process(closedWayFeature(Map.of(
      "place", "allotments",
      "name", "Zahrádky Jarov"
    ))));
  }

  @Test
  void aFarmWaitsUntilThirteen() {
    // a named farmstead is a settlement, but a much smaller one than the hamlet, which upstream brings in at z11 --
    // z13 is late enough for a single farm and is where the style's hamlet-class layer begins
    assertFeatures(13, List.of(Map.of(
      "_layer", "place",
      "_type", "point",
      "_minzoom", 13,
      "class", "farm",
      "name", "Dvůr Rychnov"
    )), process(pointFeature(Map.of(
      "place", "farm",
      "name", "Dvůr Rychnov"
    ))));
  }

  @Test
  void anUnnamedPlaceIsDropped() {
    // mirrors the matchField("name") in every upstream place mapping - this layer exists to carry a name, so
    // without one there is nothing to emit
    assertFeatures(14, List.of(), process(pointFeature(Map.of(
      "place", "locality"
    ))));
  }

  @Test
  void anOpenWayIsBrokenDataNotAPlace() {
    assertFeatures(14, List.of(), process(lineFeature(Map.of(
      "place", "farm",
      "name", "Dvůr Rychnov"
    ))));
  }

  @Test
  void upstreamSettlementsAreNotEmittedTwice() {
    // this layer writes into the upstream place layer, so the one thing that could go badly wrong is claiming a
    // class upstream already handles. Exactly one feature must come back.
    assertFeatures(8, List.of(Map.of(
      "_layer", "place",
      "_minzoom", 8,
      "class", "village",
      "name", "Chotěboř"
    )), process(pointFeature(Map.of(
      "place", "village",
      "name", "Chotěboř"
    ))));
  }

  @Test
  void theBufferIsAQuarterTileNotAWholeOne() {
    // upstream's 256 is a full tile, which writes every point into a 3x3 block -- measured at 9.00x duplication on
    // an Austrian build. 64 is twice the overhang the widest of these labels needs, and is the floor: the label
    // grid is 64 and FeatureCollector asserts the grid is no larger than the buffer.
    assertFeatures(13, List.of(Map.of(
      "_buffer", 64d
    )), process(pointFeature(Map.<String, Object>of(
      "place", "locality",
      "name", "Na Vyhlídce"
    ))));
  }

  @Test
  void theGridThinsLocalitiesWhereTheyAreThickest() {
    // without this the layer is unusable: a Vysočina tile at z13 would carry every field name in it. Four per
    // 64-pixel cell at z13, eight at z14, then the grid is off and the style decides.
    var tags = Map.<String, Object>of(
      "place", "locality",
      "name", "Na Vyhlídce"
    );

    assertFeatures(13, List.of(Map.of(
      "_labelgrid_limit", 4,
      "_labelgrid_size", 64d
    )), process(pointFeature(tags)));

    assertFeatures(14, List.of(Map.of(
      "_labelgrid_limit", 8,
      "_labelgrid_size", 64d
    )), process(pointFeature(tags)));

    assertFeatures(15, List.of(Map.of(
      "_labelgrid_limit", 0,
      "_labelgrid_size", 0d
    )), process(pointFeature(tags)));
  }

  @Test
  void aFarmOutranksALocalityInAFullCell() {
    // the sort key decides who survives the grid limit. A place somebody lives in beats the name of a field.
    assertAscending(
      getSortKey("farm", "Dvůr Rychnov"),
      getSortKey("square", "Václavské náměstí"),
      getSortKey("allotments", "Zahrádky Jarov"),
      getSortKey("locality", "Na Vyhlídce")
    );
  }
}
