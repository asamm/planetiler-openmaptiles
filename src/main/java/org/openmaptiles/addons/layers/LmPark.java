package org.openmaptiles.addons.layers;

import com.onthegomap.planetiler.FeatureCollector;
import com.onthegomap.planetiler.config.PlanetilerConfig;
import com.onthegomap.planetiler.stats.Stats;
import com.onthegomap.planetiler.util.Translations;
import org.openmaptiles.Layer;
import org.openmaptiles.addons.LmOutdoorSchema;
import org.openmaptiles.generated.OpenMapTilesSchema;
import org.openmaptiles.generated.Tables;

/**
 * Adds {@code protect_class} to the upstream {@code park} layer (ZTM 522).
 * <p>
 * This gap is not a missing feature but a missing normalisation. {@code park.class} is the raw lower-cased
 * {@code protection_title}, so the same kind of reserve reads as {@code prirodni_rezervace_(pr)} in Czechia,
 * {@code naturschutzgebiet} in Germany and {@code national_park} in English, and a style can only draw the lot
 * identically. {@code protect_class} is the IUCN-aligned number that says the same thing in every country.
 * <p>
 * Like {@link LmBuilding} it emits nothing of its own. Upstream makes up to two features here -- the outline and, for a
 * named area, a label point -- and both get the attribute, because either can be the one a style reaches for.
 */
public class LmPark implements
  Layer,
  LmOutdoorSchema.LmParkSchema,
  Tables.OsmParkPolygon.Handler {

  /** The upstream layer this one decorates. */
  private static final String LAYER_NAME = OpenMapTilesSchema.Park.LAYER_NAME;

  /** Matches the zoom upstream withholds its own {@code class} until; below it the attribute has no partner. */
  private static final int PROTECT_CLASS_MIN_ZOOM = 5;

  public LmPark(Translations translations, PlanetilerConfig config, Stats stats) {}

  @Override
  public String name() {
    return LAYER_NAME;
  }

  @Override
  public void process(Tables.OsmParkPolygon element, FeatureCollector features) {

    Integer protectClass = protectClass(element.source().getString("protect_class"));
    if (protectClass == null) {
      return;
    }

    for (var feature : features) {
      if (LAYER_NAME.equals(feature.getLayer())) {
        feature.setAttrWithMinzoom(Fields.PROTECT_CLASS, protectClass, PROTECT_CLASS_MIN_ZOOM);
      }
    }
  }

  /**
   * The IUCN-aligned protection class 1-99, or null when the tag holds something else. A strict reserve is written both
   * as {@code 1} and, following the IUCN's own Ia/Ib sub-categories, as {@code 1a}; the number is the same either way,
   * so a single trailing letter is accepted and ignored. Anything further -- a protection title that ended up in the
   * wrong key, a range, a list -- is dropped rather than guessed at.
   */
  private static Integer protectClass(String raw) {
    if (raw == null) {
      return null;
    }
    String value = raw.trim();
    if (!value.isEmpty() && Character.isLetter(value.charAt(value.length() - 1))) {
      value = value.substring(0, value.length() - 1);
    }
    try {
      int protectClass = Integer.parseInt(value);
      return protectClass >= 1 && protectClass <= 99 ? protectClass : null;
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
