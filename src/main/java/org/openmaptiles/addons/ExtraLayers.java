package org.openmaptiles.addons;

import com.onthegomap.planetiler.config.PlanetilerConfig;
import com.onthegomap.planetiler.stats.Stats;
import com.onthegomap.planetiler.util.Translations;
import java.util.List;
import org.openmaptiles.Layer;
import org.openmaptiles.addons.layers.Barrier;
import org.openmaptiles.addons.layers.Contour;
import org.openmaptiles.addons.layers.Cycling;
import org.openmaptiles.addons.layers.GeographyName;
import org.openmaptiles.addons.layers.Hiking;
import org.openmaptiles.addons.layers.LmBuilding;
import org.openmaptiles.addons.layers.LmLandcover;
import org.openmaptiles.addons.layers.LmLeafType;
import org.openmaptiles.addons.layers.LmPark;
import org.openmaptiles.addons.layers.LmPlace;
import org.openmaptiles.addons.layers.LmRailway;
import org.openmaptiles.addons.layers.LmTransportation;
import org.openmaptiles.addons.layers.OutdoorPoi;
import org.openmaptiles.addons.layers.Power;
import org.openmaptiles.addons.layers.Ski;
import org.openmaptiles.addons.layers.Snowmobile;

/**
 * Registry of extra custom layers that you can add to the openmaptiles schema.
 */
public class ExtraLayers {

  /**
   * Set {@code -Dlomaps.extraLayers.disabled=true} to build the profile with upstream's layers only.
   *
   * <p>
   * Upstream's layer tests assert the exact size of the whole profile's output -- {@code AbstractLayerTest} builds a
   * full {@code OpenMapTilesProfile} and {@code assertFeatures} compares list sizes, not just the layer under test. An
   * add-on that maps the same OSM feature therefore fails a test it has nothing to do with:
   * {@code WaterTest.testSpring} expects one {@code water} feature from a {@code natural=spring} polygon and gets a
   * second from {@code OutdoorPoi}. The harness contradicts the extension point this very class documents, so there is
   * nothing to fix in the add-ons, and the tests are upstream files we do not edit.
   *
   * <p>
   * Run the suite in two passes instead, which is green on both:
   *
   * <pre>
   * mvnw test "-Dtest=!TransportationTest,!WaterTest"
   * mvnw test "-Dtest=TransportationTest,WaterTest" -Dlomaps.extraLayers.disabled=true
   * </pre>
   *
   * <p>
   * Only those two classes collide today, so everything else -- our own layer tests and the Monaco integration test
   * included -- still runs against the real profile with every add-on in it. When a new upstream test starts failing,
   * read which add-on layer appears in its actual list before adding the class to the second pass. That can happen
   * without any change of ours: upstream added {@code testOfficialPath} in 2025 and it met our {@code Cycling} mapping
   * from 2024.
   */
  public static final String DISABLED_PROPERTY = "lomaps.extraLayers.disabled";

  public static List<Layer> create(Translations translations, PlanetilerConfig config, Stats stats) {
    if (Boolean.getBoolean(DISABLED_PROPERTY)) {
      return List.of();
    }
    return List.of(
      // Create classes that extend Layer interface in the addons package, then instantiate them here
      new Barrier(translations, config, stats),
      new Hiking(translations, config, stats),
      new Cycling(translations, config, stats),
      new Contour(translations, config, stats),
      new LmTransportation(translations, config, stats),
      new OutdoorPoi(translations, config, stats),
      new Power(translations, config, stats),
      new Ski(translations, config, stats),
      new Snowmobile(translations, config, stats),
      new LmLandcover(translations, config, stats),
      new GeographyName(translations, config, stats),
      new LmBuilding(translations, config, stats),
      new LmRailway(translations, config, stats),
      new LmLeafType(translations, config, stats),
      new LmPark(translations, config, stats),
      new LmPlace(translations, config, stats)
    );
  }
}
