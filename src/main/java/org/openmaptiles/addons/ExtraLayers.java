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

  public static List<Layer> create(Translations translations, PlanetilerConfig config, Stats stats) {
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
