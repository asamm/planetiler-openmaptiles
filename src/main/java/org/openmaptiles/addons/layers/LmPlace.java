package org.openmaptiles.addons.layers;

import static org.openmaptiles.addons.LmOutdoorSchema.LmPlaceSchema.LM_PLACE_CLASS_MAPPING;
import static org.openmaptiles.addons.LmOutdoorSchema.LmPlaceSchema.LM_PLACE_CLASS_PRECEDENCE;
import static org.openmaptiles.addons.LmOutdoorSchema.LmPlaceSchema.LM_PLACE_MIN_ZOOM_BY_CLASS;
import static org.openmaptiles.util.Utils.nullOrEmpty;

import com.onthegomap.planetiler.FeatureCollector;
import com.onthegomap.planetiler.config.PlanetilerConfig;
import com.onthegomap.planetiler.expression.MultiExpression;
import com.onthegomap.planetiler.reader.SourceFeature;
import com.onthegomap.planetiler.stats.Stats;
import com.onthegomap.planetiler.util.SortKey;
import com.onthegomap.planetiler.util.Translations;
import com.onthegomap.planetiler.util.ZoomFunction;
import java.util.Map;
import org.openmaptiles.Layer;
import org.openmaptiles.OpenMapTilesProfile;
import org.openmaptiles.addons.LmOutdoorSchema;
import org.openmaptiles.generated.OpenMapTilesSchema;
import org.openmaptiles.util.OmtLanguageUtils;

/**
 * The {@code place=*} values upstream drops -- {@code locality}, {@code farm}, {@code square} and {@code allotments}.
 * See {@link LmOutdoorSchema.LmPlaceSchema} for why they are worth having.
 * <p>
 * <b>This layer emits into the upstream {@code place} layer, not one of its own.</b> That is a deliberate choice and
 * the reasoning is worth keeping, because it looks like a violation and is not:
 * <ul>
 * <li>It costs no upstream change. A layer name is a string handed to the collector; every line of this feature lives
 * in {@code addons/} plus one in {@code ExtraLayers}. Nothing under {@code layers/} or {@code generated/} is touched,
 * so nothing conflicts on the next merge from upstream.</li>
 * <li>The style needs no change either. {@code topo/place.glug} already filters
 * {@code class in (hamlet, isolated_dwelling, farm, locality)} over the {@code place} layer, so two of these four
 * values were dead filters waiting for data.</li>
 * <li>Nothing collides. {@code ForwardingProfile} registers handlers into lists, not a map keyed by layer name, and the
 * {@code vector_layers} metadata is built from the features actually emitted, so two emitters into {@code place} merge
 * into one entry with the union of their fields.</li>
 * <li>Upstream's {@code Place.postProcess} will run over these features too, and that is the reward rather than the
 * price: it fills {@code rank} where absent, so these get one by the same rule as the rest of the layer, and it never
 * overwrites a rank that is already there.</li>
 * </ul>
 * What it costs: a feature in the tile no longer says which code emitted it, and if upstream ever adds one of these
 * values to {@code OsmCityPoint.MAPPING} the element would be emitted twice. Both are cheap to live with, and moving to
 * a layer of its own is a one-string change.
 */
public class LmPlace implements
  Layer,
  LmOutdoorSchema.LmPlaceSchema,
  OpenMapTilesProfile.OsmAllProcessor {

  private static final String LAYER_NAME = OpenMapTilesSchema.Place.LAYER_NAME;

  /**
   * Deliberately not {@code OpenMapTilesSchema.Place.BUFFER_SIZE}, which is 256. 256 px is a whole tile, so
   * {@code TiledGeometry.slicePoint} writes every point into a 3x3 block of tiles -- measured at exactly 9.00x
   * duplication on both z13 and z14 of an Austrian build. Replaying the slice over those real point positions gives
   * 2.25x here, a fourfold saving, and 64 px is still twice the overhang the widest of these labels needs: ~16.5 px at
   * 8 em is ~132 CSS px wide, so +-66 against the 128 CSS px a 64 px buffer buys at tile size 512. It is also the floor
   * -- the label grid below is 64 and {@code FeatureCollector} asserts the grid is no larger than the buffer. The
   * sibling {@code OutdoorPoi} already pairs this buffer with the same 64 px grid. Upstream {@code place} features keep
   * their own 256: the buffer is per feature, not per layer.
   */
  private static final double BUFFER_SIZE = 64;

  /**
   * How many of these labels survive per grid cell. The grid is not optional: 37 253 named localities in Czechia alone,
   * all starting at z13, is the very reason upstream leaves {@code locality} out. The limit keeps the lowest sort keys,
   * which is why {@link #getSortKey} exists -- without one the grid would thin at random.
   */
  private static final ZoomFunction<Number> LABEL_GRID_LIMITS = ZoomFunction.fromMaxZoomThresholds(Map.of(
    13, 4,
    14, 8
  ), 0);

  private static final int LABEL_GRID_MAX_ZOOM = 14;

  /** Must stay at or below {@link #BUFFER_SIZE} -- {@code FeatureCollector} asserts it. */
  private static final double LABEL_GRID_PIXEL_SIZE = 64;

  private final MultiExpression.Index<String> classMapping;

  private final Translations translations;

  public LmPlace(Translations translations, PlanetilerConfig config, Stats stats) {
    this.classMapping = LM_PLACE_CLASS_MAPPING.index();
    this.translations = translations;
  }

  @Override
  public String name() {
    return LAYER_NAME;
  }

  @Override
  public void processAllOsm(SourceFeature sourceFeature, FeatureCollector collector) {

    String classValue = classMapping.getOrElse(sourceFeature, null);
    if (classValue == null) {
      return;
    }

    // mirrors the matchField("name") in every upstream place mapping: an unnamed place has nothing to label, and
    // this layer exists only to carry the name
    String name = sourceFeature.getString("name");
    if (nullOrEmpty(name)) {
      return;
    }

    if (!sourceFeature.isPoint() && !sourceFeature.canBePolygon()) {
      // a place drawn as an open line is broken data, not a place
      return;
    }

    // THE line this layer turns on. Upstream takes places only from nodes, and that is exactly wrong for two of
    // these four: 90% of place=square and 89% of place=allotments are ways or relations, so a points-only mapping
    // would drop nine squares in ten. centroidIfConvex emits a point for a node and for an area alike.
    var feat = collector.centroidIfConvex(LAYER_NAME);
    feat.setBufferPixels(BUFFER_SIZE);
    feat.setMinZoom(LM_PLACE_MIN_ZOOM_BY_CLASS.get(classValue));
    feat.setAttr(OpenMapTilesSchema.Place.Fields.CLASS, classValue);
    feat.putAttrs(OmtLanguageUtils.getNames(sourceFeature.tags(), translations));
    feat.setSortKey(getSortKey(classValue, name));
    feat.setPointLabelGridPixelSize(LABEL_GRID_MAX_ZOOM, LABEL_GRID_PIXEL_SIZE);
    feat.setPointLabelGridLimit(LABEL_GRID_LIMITS);
    // no rank is set here on purpose - upstream Place.postProcess fills it from the grid order, the same way it
    // does for every other feature in this layer
  }

  /**
   * Orders the labels within one grid cell: class precedence first, then the shorter name. Shaped after
   * {@code Place.getSortKey}, minus the terms there is no data for -- these places carry no population and no Natural
   * Earth rank.
   */
  public static int getSortKey(String classValue, String name) {
    return SortKey
      .orderByInt(LM_PLACE_CLASS_PRECEDENCE.indexOf(classValue), 0, 15)
      .thenByInt(name == null ? 0 : name.length(), 0, 31)
      .get();
  }
}
