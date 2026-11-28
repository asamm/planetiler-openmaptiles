package org.openmaptiles.addons.layers;

import com.onthegomap.planetiler.FeatureCollector;
import com.onthegomap.planetiler.config.PlanetilerConfig;
import com.onthegomap.planetiler.stats.Stats;
import com.onthegomap.planetiler.util.Translations;
import java.util.Set;
import org.openmaptiles.Layer;
import org.openmaptiles.addons.LmOutdoorSchema;
import org.openmaptiles.generated.OpenMapTilesSchema;
import org.openmaptiles.generated.Tables;

/**
 * Adds the forest type (ZTM 404) to the upstream {@code landcover} layer.
 * <p>
 * Woodland is the largest single thing on a topographic map and both references draw coniferous and broadleaf stands
 * differently. The tileset could not: {@code landcover.subclass} is {@code wood} or {@code forest}, which records which
 * OSM key the mapper reached for, not what grows there.
 * <p>
 * Named for what it adds rather than for the layer it decorates, because {@link LmLandcover} is already taken by an
 * unrelated add-on layer of Natural Earth polygons. Like {@link LmBuilding} it emits nothing of its own; it adds the
 * attribute to the polygon upstream already emitted, and {@code LmLeafTypeTest} guards that handler ordering.
 */
public class LmLeafType implements
  Layer,
  LmOutdoorSchema.LmLeafTypeSchema,
  Tables.OsmLandcoverPolygon.Handler {

  /** The upstream layer this one decorates. */
  private static final String LAYER_NAME = OpenMapTilesSchema.Landcover.LAYER_NAME;

  /**
   * Only woodland. {@code leaf_type} is occasionally tagged on an orchard or a hedge as well, but ZTM 404 is about
   * forest, and every value emitted elsewhere would be a merge paid for with nothing drawn in return.
   */
  private static final Set<String> WOOD_SUBCLASSES = Set.of(
    OpenMapTilesSchema.Landcover.FieldValues.SUBCLASS_WOOD,
    OpenMapTilesSchema.Landcover.FieldValues.SUBCLASS_FOREST);

  /**
   * z14 only. Between z7 and z13 upstream merges touching wood polygons, and only polygons carrying identical
   * attributes merge, so a leaf type present there would leave a broadleaf stand beside a conifer stand as two features
   * instead of one. At z14 nothing merges and the only cost is the attribute itself. Both halves of that were measured
   * before the zoom was chosen; the figures are in the commit that introduced this constant.
   */
  private static final int LEAF_TYPE_MIN_ZOOM = 14;

  public LmLeafType(Translations translations, PlanetilerConfig config, Stats stats) {}

  @Override
  public String name() {
    return LAYER_NAME;
  }

  @Override
  public void process(Tables.OsmLandcoverPolygon element, FeatureCollector features) {

    if (!WOOD_SUBCLASSES.contains(element.subclass())) {
      return;
    }

    String raw = element.source().getString("leaf_type");
    String leafType = raw == null ? null : raw.trim();
    if (leafType == null || !LEAF_TYPE_VALUES.contains(leafType)) {
      // untagged woodland, or a value no style can draw -- the feature stays what upstream made it
      return;
    }

    for (var feature : features) {
      if (LAYER_NAME.equals(feature.getLayer())) {
        feature.setAttrWithMinzoom(Fields.LEAF_TYPE, leafType, LEAF_TYPE_MIN_ZOOM);
      }
    }
  }
}
