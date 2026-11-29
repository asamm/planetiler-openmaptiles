package org.openmaptiles.addons.layers;

import com.onthegomap.planetiler.FeatureCollector;
import com.onthegomap.planetiler.config.PlanetilerConfig;
import com.onthegomap.planetiler.expression.MultiExpression;
import com.onthegomap.planetiler.stats.Stats;
import com.onthegomap.planetiler.util.Translations;
import org.openmaptiles.Layer;
import org.openmaptiles.addons.LmOutdoorSchema;
import org.openmaptiles.generated.OpenMapTilesSchema;
import org.openmaptiles.generated.Tables;

/**
 * Adds the building function (ZTM 101) to the upstream {@code building} layer.
 * <p>
 * Unlike the other {@code Lm*} layers this one emits <b>no layer of its own</b>. It subscribes to the same imposm3
 * table as {@link org.openmaptiles.layers.Building}; because {@code OpenMapTilesProfile} concatenates the upstream
 * layers before {@code ExtraLayers} and {@code Tables.generateDispatchMap} keeps that order, this handler runs after
 * the upstream one and sees the very feature it emitted in the shared {@link FeatureCollector}. So the attribute is
 * added to the existing building polygon instead of a second one being emitted -- no duplicated geometry, and not one
 * upstream line touched.
 * <p>
 * That ordering is an upstream implementation detail, so {@code LmBuildingTest} is what guards it: if an upstream merge
 * ever reverses it, the test fails instead of the data quietly going wrong.
 */
public class LmBuilding implements
  Layer,
  LmOutdoorSchema.LmBuildingSchema,
  Tables.OsmBuildingPolygon.Handler {

  /** The upstream layer this one decorates. */
  private static final String LAYER_NAME = OpenMapTilesSchema.Building.LAYER_NAME;

  /**
   * Upstream merges nearby building polygons at z13 and the merged feature keeps one input's attributes, so the class
   * would be arbitrary there. Emit it from z14 only.
   */
  private static final int CLASS_MIN_ZOOM = 14;

  private final MultiExpression.Index<String> buildingClassMapping;

  public LmBuilding(Translations translations, PlanetilerConfig config, Stats stats) {
    this.buildingClassMapping = BUILDING_CLASS_MAPPING.index();
  }

  @Override
  public String name() {
    return LAYER_NAME;
  }

  @Override
  public void process(Tables.OsmBuildingPolygon element, FeatureCollector features) {

    String classValue = buildingClassMapping.getOrElse(element.source(), null);
    if (classValue == null) {
      // building=yes/house/residential and the like -- the overwhelming majority. planetiler
      // omits the key entirely, so those features cost no extra bytes.
      return;
    }

    for (var feature : features) {
      if (LAYER_NAME.equals(feature.getLayer())) {
        feature.setAttrWithMinzoom(Fields.CLASS, classValue, CLASS_MIN_ZOOM);
      }
    }
  }
}
