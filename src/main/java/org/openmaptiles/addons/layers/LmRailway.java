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
 * Adds railway equipment (ZTM 201-204) to the upstream {@code transportation} layer.
 * <p>
 * The reference key draws four separate railway symbols -- single and multiple track, each electrified or not -- and
 * the tileset carried nothing to tell them apart: {@code transportation} exposes {@code class}, {@code subclass} and
 * {@code service} for a railway and no more. It also already reads {@code usage} to decide a railway's minzoom without
 * ever emitting it, so the main/branch distinction was being computed and then thrown away.
 * <p>
 * Like {@link LmBuilding} this layer emits <b>nothing of its own</b>. It subscribes to the same imposm3 table as
 * {@link org.openmaptiles.layers.Transportation} and, because add-on handlers run after upstream ones, finds the line
 * upstream emitted in the shared {@link FeatureCollector} and adds the attributes to it. No duplicated geometry, and
 * not one upstream line touched. {@code LmRailwayTest} guards that ordering.
 */
public class LmRailway implements
  Layer,
  LmOutdoorSchema.LmRailwaySchema,
  Tables.OsmRailwayLinestring.Handler {

  /** The upstream layer this one decorates. */
  private static final String LAYER_NAME = OpenMapTilesSchema.Transportation.LAYER_NAME;

  /**
   * Only the heavy-rail subclasses. Trams, subways, monorails and light rail share this imposm3 table but not the
   * question: they are electrified almost by definition, nobody counts their tracks, and ZTM draws them from a
   * different part of the key. Tagging them here would cost bytes in exactly the dense urban tiles that can least
   * afford it.
   */
  private static final Set<String> RAIL_SUBCLASSES = Set.of(
    OpenMapTilesSchema.Transportation.FieldValues.SUBCLASS_RAIL,
    OpenMapTilesSchema.Transportation.FieldValues.SUBCLASS_NARROW_GAUGE,
    OpenMapTilesSchema.Transportation.FieldValues.SUBCLASS_PRESERVED,
    OpenMapTilesSchema.Transportation.FieldValues.SUBCLASS_FUNICULAR);

  /**
   * Electrification and track count are drawn as tie density and line doubling, which need the line to be a few pixels
   * wide before either reads. Below this they would only split merges that upstream's post-processing would otherwise
   * make.
   */
  private static final int EQUIPMENT_MIN_ZOOM = 12;

  /**
   * {@code usage} earns its place earlier: it is the main/branch distinction, which is a width, and consecutive
   * segments of one line share it and so still merge. z10 is the first zoom where it says anything -- upstream gives a
   * railway minzoom 8 only when {@code usage=main} and 10 otherwise (Transportation.process), so below z10 every
   * railway in the layer is a main line and the attribute would be a constant.
   */
  private static final int USAGE_MIN_ZOOM = 10;

  public LmRailway(Translations translations, PlanetilerConfig config, Stats stats) {}

  @Override
  public String name() {
    return LAYER_NAME;
  }

  @Override
  public void process(Tables.OsmRailwayLinestring element, FeatureCollector features) {

    if (!RAIL_SUBCLASSES.contains(element.railway())) {
      return;
    }

    Integer electrified = isElectrified(element.source().getString("electrified")) ? 1 : null;
    Integer tracks = trackCount(element.source().getString("tracks"));
    String usage = usage(element.usage());
    if (electrified == null && tracks == null && usage == null) {
      // the common case on minor lines: nothing is tagged, so nothing is emitted and the
      // feature stays byte-for-byte what upstream produced
      return;
    }

    var line = lineUpstreamJustEmitted(features);
    if (line == null) {
      return;
    }
    if (electrified != null) {
      line.setAttrWithMinzoom(Fields.ELECTRIFIED, electrified, EQUIPMENT_MIN_ZOOM);
    }
    if (tracks != null) {
      line.setAttrWithMinzoom(Fields.TRACKS, tracks, EQUIPMENT_MIN_ZOOM);
    }
    if (usage != null) {
      line.setAttrWithMinzoom(Fields.USAGE, usage, USAGE_MIN_ZOOM);
    }
  }

  /**
   * The {@code transportation} line upstream emitted for the row being processed, or null if it emitted none.
   * <p>
   * Taking the LAST one is what makes this the right line rather than merely a line in the right layer.
   * {@code transportation} is fed by five imposm3 tables and one way can match several: a way carrying both
   * {@code railway=rail} and {@code man_made=pier} produces a pier line and a railway line, both in this layer and both
   * in the shared collector. Handlers for one row run back to back and upstream's railway handler is the one
   * immediately before this, so the line it just added is the last in the collector.
   * <p>
   * Telling the two apart by reading their attributes instead is the obvious alternative and is a trap:
   * {@code getAttrsAtZoom} memoises per zoom, so asking before writing freezes that zoom without our attributes.
   */
  private static FeatureCollector.Feature lineUpstreamJustEmitted(FeatureCollector features) {
    FeatureCollector.Feature last = null;
    for (var feature : features) {
      if (LAYER_NAME.equals(feature.getLayer())) {
        last = feature;
      }
    }
    return last;
  }

  /**
   * The railway's role, or null when it is absent or not a value the key defines. Unlike its siblings this one used to
   * reach the tiles raw, which is the one place a mapper's typo could add an unbounded number of merge groups:
   * {@code transportation} merges its lines at EVERY zoom, and only lines with identical attributes merge.
   */
  private static String usage(String raw) {
    String usage = raw == null ? null : raw.trim();
    return usage != null && USAGE_VALUES.contains(usage) ? usage : null;
  }

  /**
   * Whether the tag says the line is under power. A line that changes system mid-way is tagged with both
   * ("contact_line;rail"), and either is enough.
   */
  private static boolean isElectrified(String raw) {
    if (raw == null) {
      return false;
    }
    for (String part : raw.split(";")) {
      if (ELECTRIFIED_VALUES.contains(part.trim())) {
        return true;
      }
    }
    return false;
  }

  /**
   * The number of tracks, or null when the tag is absent or holds no plausible count. An absent tag is not the same as
   * one track -- single track is simply the default a style draws when nothing says otherwise -- so 1 is emitted only
   * where it was actually mapped. The upper bound keeps a mistyped yard width out of the tiles.
   */
  private static Integer trackCount(String raw) {
    if (raw == null) {
      return null;
    }
    try {
      int tracks = Integer.parseInt(raw.trim());
      return tracks >= 1 && tracks <= 20 ? tracks : null;
    } catch (NumberFormatException e) {
      // "2;1", "two", an empty value -- a count nobody can draw
      return null;
    }
  }
}
