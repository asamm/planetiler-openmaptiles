package org.openmaptiles.layers;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Guards the {@code voltage} attribute of {@link org.openmaptiles.addons.layers.Power}, which carries the ZTM 129
 * distinction between 400 kV, 220 kV and 110 kV lines.
 * <p>
 * It lives in this package only because {@code AbstractLayerTest}'s members are package-private; the Lm prefix keeps it
 * from ever colliding with a file of the same name arriving from upstream.
 */
class LmPowerTest extends AbstractLayerTest {

  @Test
  void voltageReachesThePowerLine() {
    assertFeatures(12, List.of(Map.of(
      "_layer", "power",
      "class", "line",
      "voltage", 400000
    )), process(lineFeature(Map.of(
      "power", "line",
      "voltage", "400000"
    ))));
  }

  @Test
  void sharedPylonsReportTheHighestCircuit() {
    // a line carrying both a transmission and a distribution circuit draws as the stronger one
    assertFeatures(12, List.of(Map.of(
      "_layer", "power",
      "voltage", 400000
    )), process(lineFeature(Map.of(
      "power", "line",
      "voltage", "110000;400000"
    ))));
  }

  @Test
  void unparseableVoltageIsDroppedRatherThanGuessed() {
    assertFeatures(12, List.of(Map.of(
      "_layer", "power",
      "class", "line",
      "voltage", "<null>"
    )), process(lineFeature(Map.of(
      "power", "line",
      "voltage", "110 kV"
    ))));
  }

  @Test
  void aDeEnergisedLineReportsNoVoltageRatherThanZero() {
    // voltage=0 is how a disconnected line is tagged; reported as 0 it would read as a measured
    // value and land in whichever bucket a style puts its lowest step
    assertFeatures(12, List.of(Map.of(
      "_layer", "power",
      "voltage", "<null>"
    )), process(lineFeature(Map.of(
      "power", "line",
      "voltage", "0"
    ))));
  }

  @Test
  void aPoleReportsNoVoltageEvenWhenItIsTagged() {
    // ZTM 129 is a distinction between lines; poles carry the tag too, outnumber everything else
    // in this layer, and nothing draws them by voltage
    assertFeatures(14, List.of(Map.of(
      "_layer", "power",
      "class", "pole",
      "voltage", "<null>"
    )), process(pointFeature(Map.of(
      "power", "pole",
      "voltage", "110000"
    ))));
  }

  @Test
  void linesWithoutTheTagCostNothing() {
    assertFeatures(12, List.of(Map.of(
      "_layer", "power",
      "class", "line",
      "voltage", "<null>"
    )), process(lineFeature(Map.of(
      "power", "line"
    ))));
  }
}
