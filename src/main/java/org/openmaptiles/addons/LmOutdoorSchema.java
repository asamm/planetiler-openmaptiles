package org.openmaptiles.addons;

import static com.onthegomap.planetiler.expression.Expression.*;

import com.onthegomap.planetiler.expression.Expression;
import com.onthegomap.planetiler.expression.MultiExpression;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LmOutdoorSchema {

  static class SchemaFields {

    public static final String CLASS = "class";
    public static final String SUBCLASS = "subclass";
  }

  public interface LmTrasportationSchema {

    final class Fields extends SchemaFields {

      public static final String ONEWAY = "oneway";
      public static final String ACCESS = "access";
      public static final String TRACKTYPE = "tracktype";
      public static final String BRUNNEL = "brunnel";
      public static final String VIA_FERRATA_SCALE = "via_ferrata_scale";
      public static final String LAYER = "layer";
      public static final String TRAIL_VISIBILITY = "trail_visibility";
      public static final String ASSISTED_TRAIL = "assisted_trail";
      public static final String SAC_SCALE = "sac_scale";
    }

    final class FieldValues {

      public static final String CLASS_TRACK = "track";
      public static final String BRUNNEL_BRIDGE = "bridge";
      public static final String BRUNNEL_TUNNEL = "tunnel";
      public static final String BRUNNEL_FORD = "ford";
      public static final Set<String> BRUNNEL_VALUES = Set.of("bridge", "tunnel", "ford");
    }

    Expression IS_TRACK_EXPRESSION = Expression.matchAny("highway", "track");

    Expression IS_VIA_FERRATA_EXPRESSION = Expression.matchAny("highway", "via_ferrata");

    Expression IS_PATH_EXPRESSION = Expression.matchAny("highway", "path");

    MultiExpression<String> ASSISTED_TRAIL_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("yes", Expression.matchAny("assisted_trail", "yes")),
      MultiExpression.entry("rope",
        or(
          Expression.matchAny("assisted_trail", "ropes", "iron_ropes", "rope", "iron_cable"),
          Expression.matchField("safety_rope")
        )),
      MultiExpression.entry("ladder",
        or(
          Expression.matchAny("assisted_trail", "ladder"),
          Expression.matchField("ladder")
        )),
      MultiExpression.entry("rungs", Expression.matchField("rungs"))
    ));
  }

  public interface OutdoorPoiSchema {

    final class Fields extends SchemaFields {

      public static final String ELE = "ele";
    }

    // ORDER MATTERS: MultiExpression returns the FIRST matching entry, so an entry placed below a broader one
    // can never fire. Read the entry you are about to add against every entry above it.
    MultiExpression<String> OUTDOOR_POI_CLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("board", Expression.matchAny("information", "board")),
      MultiExpression.entry("map", Expression.matchAny("information", "map")),
      MultiExpression.entry("info_office", Expression.matchAny("information", "office")),
      MultiExpression.entry("guidepost", Expression.matchAny("information", "guidepost")),
      MultiExpression.entry("observation_tower", Expression.matchAny("tower:type", "observation")),
      MultiExpression.entry("shelter", Expression.matchAny("amenity", "shelter")),
      MultiExpression.entry("hut", Expression.matchAny("tourism", "alpine_hut", "wilderness_hut")),
      MultiExpression.entry("camp_site", Expression.matchAny("tourism", "camp_site")),
      MultiExpression.entry("picnic_site", Expression.matchAny("tourism", "picnic_site")),
      MultiExpression.entry("viewpoint", Expression.matchAny("tourism", "viewpoint")),
      MultiExpression.entry("waterfall", Expression.matchAny("waterway", "waterfall")),
      MultiExpression.entry("cave_entrance", Expression.matchAny("natural", "cave_entrance")),
      MultiExpression.entry("spring", Expression.matchAny("natural", "spring")),
      MultiExpression.entry("drinking_water", Expression.matchAny("amenity", "drinking_water")),
      MultiExpression.entry("bench", Expression.matchAny("amenity", "bench")),
      MultiExpression.entry("fireplace", Expression.matchAny("fireplace", "yes")),
      MultiExpression.entry("mountain_rescue", Expression.matchAny("emergency", "mountain_rescue")),
      MultiExpression.entry("first_aid", Expression.matchAny("emergency", "first_aid")),
      MultiExpression.entry("ski_school", Expression.matchAny("amenity", "ski_school")),
      MultiExpression.entry("rental",
        Expression.matchAny("rental", "bicycle", "canoe", "kayak", "ski", "surfboard")),
      MultiExpression.entry("ice_rink", Expression.matchAny("leisure", "ice_rink")),
      MultiExpression.entry("ski_playground", Expression.matchAny("leisure", "ski_playground")),
      MultiExpression.entry("snow_cannon", Expression.matchAny("man_made", "snow_cannon")),
      MultiExpression.entry("biathlon", Expression.matchAny("sport", "biathlon")),
      MultiExpression.entry("bobsleigh", Expression.matchAny("sport", "bobsleigh")),
      MultiExpression.entry("curling", Expression.matchAny("sport", "curling")),
      MultiExpression.entry("ice_hockey", Expression.matchAny("sport", "ice_hockey")),
      MultiExpression.entry("ice_skating", Expression.matchAny("sport", "ice_skating")),
      MultiExpression.entry("skiing", Expression.matchAny("sport", "skiing")),
      MultiExpression.entry("ski_jumping", Expression.matchAny("sport", "ski_jumping")),
      // ZTM 145 hrad vs ZTM 146 zamek. The castle_type entries must come before the plain castle one:
      // MultiExpression returns the FIRST matching entry, and a chateau carries historic=castle as well, so a
      // later entry would never be reached. They sit above "ruins" for the same reason, which is why both carry
      // an explicit exception for it -- a ruined chateau is drawn as a ruin, not as an intact one.
      MultiExpression.entry("chateau", and(
        Expression.matchAny("castle_type", "stately", "palace", "manor"),
        not(Expression.matchAny("historic", "ruins")))),
      MultiExpression.entry("fortress", and(
        Expression.matchAny("castle_type", "fortress"),
        not(Expression.matchAny("historic", "ruins")))),
      MultiExpression.entry("castle", Expression.matchAny("historic", "castle")),
      MultiExpression.entry("ruins", Expression.matchAny("historic", "ruins")),
      MultiExpression.entry("memorial", Expression.matchAny("historic", "memorial")),
      MultiExpression.entry("monument", Expression.matchAny("historic", "monument")),

      // ASAMM ADDITIONAL TO MAPTILER OUTDOOR
      MultiExpression.entry("caravan_site", Expression.matchAny("tourism", "caravan_site")),
      MultiExpression.entry("bunker", Expression.matchAny("military", "bunker")),
      MultiExpression.entry("stone", Expression.matchAny("natural", "stone")),
      MultiExpression.entry("rock", Expression.matchAny("natural", "rock")),

      // Technical and sacral structures -- ZTM 107, 117-120, 126, 150/151, 327/328, 335/336
      MultiExpression.entry("chimney", Expression.matchAny("man_made", "chimney")),
      MultiExpression.entry("water_tower", Expression.matchAny("man_made", "water_tower")),
      MultiExpression.entry("water_reservoir", Expression.matchAny("man_made", "reservoir_covered")),
      // before "mast": a transmitter mast carries both tags and should read as the transmitter
      MultiExpression.entry("communication_tower", or(
        Expression.matchAny("man_made", "communications_tower"),
        Expression.matchAny("tower:type", "communication"))),
      MultiExpression.entry("mast", Expression.matchAny("man_made", "mast")),
      MultiExpression.entry("windmill", or(
        Expression.matchAny("man_made", "windmill"),
        Expression.matchAny("historic", "windmill"))),
      MultiExpression.entry("silo", Expression.matchAny("man_made", "silo")),
      MultiExpression.entry("storage_tank", Expression.matchAny("man_made", "storage_tank")),
      MultiExpression.entry("wayside_cross", Expression.matchAny("historic", "wayside_cross")),
      MultiExpression.entry("wayside_shrine", Expression.matchAny("historic", "wayside_shrine")),
      MultiExpression.entry("water_well", Expression.matchAny("man_made", "water_well")),
      MultiExpression.entry("fountain", Expression.matchAny("amenity", "fountain")),
      MultiExpression.entry(OutdoorBarrierSchema.Fields.CLASS_BARRIER, Expression.matchAny("barrier",
        "bollard", "cycle_barrier", "gate", "kissing_gate", "lift_gate", "swing_gate", "stile", "turnstile",
        "full-height_turnstile"))
    ));

    /**
     * Structures that exist as a node or as an outline. An OPEN way carrying one of these tags is broken data --
     * planetiler would still hand the layer a centroid for it, which is how a storage tank ends up sitting on a
     * driveway.
     * <p>
     * This mirrors the structure entries above BY HAND. Add a class there and it belongs here too; nothing will fail if
     * you forget, which is why the two sit together.
     */
    Set<String> STRUCTURE_CLASSES = new HashSet<>(Set.of(
      "chimney", "water_tower", "water_reservoir", "communication_tower", "mast", "windmill",
      "silo", "storage_tank", "wayside_cross", "wayside_shrine", "water_well", "fountain"));

    MultiExpression<String> OUTDOOR_POI_SUBCLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("shelter_lean_to", Expression.matchAny("shelter_type", "lean_to")),
      MultiExpression.entry("picnic_shelter", Expression.matchAny("shelter_type", "picnic_shelter")),
      MultiExpression.entry("rock_shelter", Expression.matchAny("shelter_type", "rock_shelter")),
      MultiExpression.entry("weather_shelter", Expression.matchAny("shelter_type", "weather_shelter")),
      MultiExpression.entry("basic_hut", Expression.matchAny("shelter_type", "basic_hut")),
      MultiExpression.entry("alpine_hut", Expression.matchAny("tourism", "alpine_hut")),
      MultiExpression.entry("wilderness_hut", Expression.matchAny("tourism", "wilderness_hut")),
      MultiExpression.entry("spring", Expression.matchAny("natural", "spring")),
      MultiExpression.entry("ski", Expression.matchAny("amenity", "ski_rental")),
      MultiExpression.entry("sled", Expression.matchAny("amenity", "sled_rental")),
      // TODO MapTiler scheme defines probably rental skates need to find the key/value for such sub-class

      // ASAMM ADDITIONAL TO MAPTILER OUTDOOR
      MultiExpression.entry("shelter_public_transport", Expression.matchAny("shelter_type", "public_transport")),
      MultiExpression.entry("caravan_site", Expression.matchAny("tourism", "caravan_site")),
      MultiExpression.entry("pillbox", Expression.matchAny("bunker_type", "pillbox"))
    ));

    // these classes have sub-classes that should be included in the output
    Set<String> CLASSES_WITH_SUBCLASSES = new HashSet<>(
      Set.of("shelter", "hut", "spring", "tourism", "rental", "bunker"));
  }

  public interface OutdoorSkiSchema {

    final class Fields extends SchemaFields {

      public static final String REF = "ref";
      public static final String DIFFICULTY = "difficulty";
      public static final String GROOMING = "grooming";
      public static final String LIT = "lit";
    }

    MultiExpression<String> SKI_CLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("ski_resort", or(
        Expression.matchAny("landuse", "winter_sports"),
        and(Expression.matchAny("leisure", "sports_centre"), Expression.matchAny("sport", "ski")))),
      MultiExpression.entry("station", Expression.matchAny("aerialway", "station", "halt")),
      MultiExpression.entry("pylon", Expression.matchAny("aerialway", "pylon")),
      MultiExpression.entry("lift",
        Expression.matchAny("aerialway", "chair_lift", "drag_lift", "gondola", "cable_car", "mixed_lift",
          "mixed-lift", "t-bar", "j-bar", "platter", "rope_tow", "magic_carpet")),
      MultiExpression.entry("avalanche", or(Expression.matchAny("man_made", "snow_fence", "snow_net"),
        Expression.matchField("avalanche_protection"))),
      MultiExpression.entry("downhill", Expression.matchAny("piste:type", "downhill")),
      MultiExpression.entry("nordic", Expression.matchAny("piste:type", "nordic", "nordic;hike")),
      MultiExpression.entry("skitour", Expression.matchAny("piste:type", "skitour")),
      MultiExpression.entry("playground", Expression.matchAny("piste:type", "playground")),
      MultiExpression.entry("snow_park", Expression.matchAny("piste:type", "snow_park")),
      MultiExpression.entry("ski_jump", Expression.matchAny("piste:type", "ski_jump")),
      MultiExpression.entry("ski_jump_landing", Expression.matchAny("piste:type", "ski_jump_landing")),
      MultiExpression.entry("hike", Expression.matchAny("piste:type", "hike")),
      MultiExpression.entry("sled", Expression.matchAny("piste:type", "sled")),
      MultiExpression.entry("sleigh", Expression.matchAny("piste:type", "sleigh")),
      MultiExpression.entry("ice_skate", Expression.matchAny("piste:type", "ice_skate")),
      MultiExpression.entry("fatbike", Expression.matchAny("piste:type", "fatbike")),
      MultiExpression.entry("snowkite", Expression.matchAny("piste:type", "snowkite")),
      MultiExpression.entry("connection", Expression.matchAny("piste:type", "path", "track", "service")),
      MultiExpression.entry("snowshoe", Expression.matchAny("snowshoe", "snowshoe"))
    ));

    MultiExpression<String> SKI_SUBCLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("avalanche_dam", Expression.matchAny("avalanche_protection", "dam")),
      MultiExpression.entry("fence", Expression.matchAny("man_made", "snow_fence")),
      MultiExpression.entry("net", (Expression.matchAny("man_made", "snow_net")))
    ));

    // these classes have sub-classes that should be included in the output
    Set<String> CLASSES_WITH_SUBCLASSES = new HashSet<>(Set.of("lift", "avalanche"));

  }

  public interface SnowmobileSchema {

    final class Fields extends SchemaFields {

      public static final String ICE_ROAD = "ice_road";
    }

    MultiExpression<String> SNOWMOBILE_CLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("snowmobile", Expression.matchAny("snowmobile", "designated", "permissive", "yes"))
    ));
  }

  public interface OutdoorHikeSchema {

    final class Fields extends SchemaFields {

      public static final String REF = "ref";
      public static final String NETWORK = "network";
      public static final String HIGHWAY = "highway";
      public static final String NAME = "name";
      public static final String OSMC_COLOR = "osmc_color";
      public static final String OSMC_ORDER = "osmc_order";
      public static final String OSMC_FOREGROUND = "osmc_foreground";
      public static final String ROUTE_SPEC = "route_spec";

      public static final String RWN_REF = "rwn_ref";
    }

    // Accepts features where "route" is "hiking" or "foot", and either "osmc:symbol" or "network" field is defined.
    Expression IS_HIKE_EXPRESSION = and(
      matchAny("route", "hiking", "foot"),
      or(matchField("osmc:symbol"), matchField("network"))
    );

    Expression IS_EDUCATIONAL_EXPRESSION = or(
      Expression.matchAny("educational", "yes", "1"),
      Expression.matchAny("osmc:symbol", "green:white:green_backslash"));
    Expression IS_PARKING_EXPRESSION = Expression.matchAny("amenity", "parking");

    MultiExpression<String> LM_HIGHWAY_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("motorway", or(
        matchAny("lm_highway", "motorway", "motorway_link"),
        matchAny("highway", "motorway", "motorway_link"))),
      MultiExpression.entry("trunk", or(
        matchAny("lm_highway", "trunk", "trunk_link"),
        matchAny("highway", "trunk", "trunk_link"))),
      MultiExpression.entry("primary", or(
        matchAny("lm_highway", "primary", "primary_link"),
        matchAny("highway", "primary", "primary_link"))),
      MultiExpression.entry("secondary", or(
        matchAny("lm_highway", "secondary", "secondary_link"),
        matchAny("highway", "secondary", "secondary_link"))),
      MultiExpression.entry("tertiary", or(
        matchAny("lm_highway", "tertiary", "tertiary_link"),
        matchAny("highway", "tertiary", "tertiary_link"))),
      MultiExpression.entry("minor", or(
        matchAny("lm_highway", "unclassified", "residential", "living_street", "road", "service"),
        matchAny("highway", "unclassified", "residential", "living_street", "road", "service"))),
      MultiExpression.entry("track", or(
        matchAny("lm_highway", "track"),
        matchAny("highway", "track"))),
      MultiExpression.entry("path", or(
        matchAny("lm_highway", "pedestrian", "path", "footway", "cycleway", "steps", "bridleway", "corridor",
          "via_ferrata"),
        matchAny("highway", "pedestrian", "path", "footway", "cycleway", "steps", "bridleway", "corridor",
          "via_ferrata"))),
      MultiExpression.entry("parking", IS_PARKING_EXPRESSION)
    ));
  }

  public interface OutdoorCyclingSchema {

    final class Fields extends SchemaFields {

      public static final String MTB_SCALE = "mtb_scale";

      public static final String RCN_REF = "rcn_ref";
    }

    // Cycling from relation
    Expression IS_CYCLING_ROUTE_EXPRESSION = Expression.matchAny("route", "bicycle");

    // Simple cycleway from highway tag
    Expression IS_CYCLING_SIMPLE_EXPRESSION = and(
      or(
        Expression.not(Expression.matchField("smoothness")),
        Expression.matchAny("smoothness", "excellent", "good", "intermediate")
      ),
      or(
        Expression.matchAny("highway", "cycleway"),
        Expression.matchAny("bicycle", "designated", "official")
      )
    );

    Expression IS_MTB_ROUTE_EXPRESSION = Expression.matchAny("route", "mtb");

    Expression IS_MTB_SIMPLE_EXPRESSION = or(
      Expression.matchAny("bicycle", "mtb"),
      Expression.matchAny("mtb", "designated", "official")
    );

    Expression IS_NODE_NETWORK = Expression.matchAny("network:type", "node_network");

  }

  // POWER
  public interface OutdoorPowerSchema {

    final class Fields extends SchemaFields {

      public static final String NAME = "name";
      public static final String VOLTAGE = "voltage";
    }

    MultiExpression<String> POWER_CLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("line", Expression.matchAny("power", "line")),
      MultiExpression.entry("minor_line", Expression.matchAny("power", "minor_line")),
      MultiExpression.entry("pole", Expression.matchAny("power", "pole")),
      MultiExpression.entry("tower", Expression.matchAny("power", "tower")),
      MultiExpression.entry("transformer", Expression.matchAny("power", "transformer", "switch", "substation")),
      MultiExpression.entry("generator", Expression.matchAny("power", "generator")),
      MultiExpression.entry("plant", Expression.matchAny("power", "plant"))
    ));

    /**
     * The classes {@code voltage} is emitted for. ZTM 129 is a distinction between LINES; a pole or a tower carries the
     * same tag but nothing draws it, and poles are by far the most numerous power feature in the tiles.
     */
    Set<String> CLASSES_WITH_VOLTAGE = Set.of("line", "minor_line");

    // create expression to recognize power generator
    Expression IS_POWER_GENERATOR_EXPRESSION = Expression.matchAny("power", "generator", "plant", "substation");

    Expression IS_MINOR_LINE_POLE_EXPRESSION = Expression.matchAny("power", "minor_line", "pole");
  }


  /**
   * The {@code barrier} layer. Despite the name, only its {@code barrier} class is an OSM barrier -- pipeline,
   * goods_conveyor, embankment, dyke and cutline are not. The layer is the fork's container for LINEAR FEATURES OUTSIDE
   * the road, rail and water networks, carrying {@code class}, {@code subclass} and {@code brunnel} from z14. The style
   * reads it that way too: barriers.glug opens {@code source_layer: 'barrier'} once per class.
   */
  public interface OutdoorBarrierSchema {

    final class Fields extends SchemaFields {

      public static final String CLASS_BARRIER = "barrier";
      public static final String CLASS_PIPELINE = "pipeline";
      public static final String GOODS_CONVEYOR = "goods_conveyor";
      public static final String CLASS_EMBANKMENT = "embankment";
      public static final String CLASS_DYKE = "dyke";
      public static final String CLASS_CUTLINE = "cutline";
    }

    MultiExpression<String> BARRIER_CLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry(Fields.CLASS_BARRIER, Expression.matchAny("barrier",
        "city_wall", "chain", "ditch", "fence", "hedge", "retaining_wall", "wall")),
      MultiExpression.entry(Fields.CLASS_PIPELINE,
        and(
          Expression.matchAny("man_made", "pipeline"),
          Expression.matchAny("location", "overground", "overhead")
        )),
      MultiExpression.entry(Fields.GOODS_CONVEYOR, Expression.matchAny("man_made", "goods_conveyor")),
      MultiExpression.entry(Fields.CLASS_EMBANKMENT, Expression.matchAny("man_made", "embankment")),
      // ZTM 312 hraz -- the same earthwork family as the embankment above
      MultiExpression.entry(Fields.CLASS_DYKE, Expression.matchAny("man_made", "dyke")),
      // ZTM 414 lesni prusek -- a gap in the forest, not a barrier; see the javadoc above
      MultiExpression.entry(Fields.CLASS_CUTLINE, Expression.matchAny("man_made", "cutline"))
    ));
  }

  // LM LANDCOVER

  public interface OutdoorLmLandcoverSchema {

    final class Fields extends SchemaFields {

      public static final String CLASS = "class";
    }

    Expression IS_LANDTYPE_EXPRESSION = and(Expression.matchField("ne_landtype"),
      not(Expression.matchAny("ne_landtype", "water")));

  }

  // GEOGRAPHY NAMES

  public interface OutdoorGeographyNamesSchema {

    final class Fields extends SchemaFields {

      public static final String RANK = "rank";
    }

    MultiExpression<String> GEOGRAPHY_NAMES_CLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("marine", Expression.matchAny("ne_geography_marine", "yes")),
      MultiExpression.entry("region", Expression.matchAny("ne_geography_regions", "yes"))
    ));

    MultiExpression<String> GEOGRAPHY_NAMES_SUBCLASS_MAPPING = MultiExpression.of(List.of(
      // marine
      MultiExpression.entry("bay", Expression.matchAny("type", "bay", "gulf", "sound")),
      MultiExpression.entry("fjord", Expression.matchAny("type", "fjord ", "inlet")),
      MultiExpression.entry("lagoon", Expression.matchAny("type", "lagoon")),
      MultiExpression.entry("ocean", Expression.matchAny("type", "ocean")),
      MultiExpression.entry("reef", Expression.matchAny("type", "reef")),
      MultiExpression.entry("sea", Expression.matchAny("type", "sea", "generic")),
      MultiExpression.entry("channel", Expression.matchAny("type", "channel")),
      MultiExpression.entry("strait", Expression.matchAny("type", "strait")),

      // regions
      MultiExpression.entry("basin", Expression.matchAny("type", "Basin", "Depression")),
      MultiExpression.entry("coast", Expression.matchAny("type", "Coast")),
      MultiExpression.entry("continent", Expression.matchAny("type", "Continent")),
      MultiExpression.entry("delta", Expression.matchAny("type", "Delta")),
      MultiExpression.entry("desert", Expression.matchAny("type", "Desert")),
      MultiExpression.entry("geoarea", Expression.matchAny("type", "Geoarea", "Isthmus", "Range/mtn")),
      MultiExpression.entry("island", Expression.matchAny("type", "Island", "Island group")),
      MultiExpression.entry("lowland", Expression.matchAny("type", "Lowland")),
      MultiExpression.entry("cape", Expression.matchAny("type", "Pen/cape")),
      MultiExpression.entry("peninsula", Expression.matchAny("type", "Peninsula")),
      MultiExpression.entry("plain", Expression.matchAny("type", "Plain")),
      MultiExpression.entry("plateau", Expression.matchAny("type", "Plateau")),
      MultiExpression.entry("valley", Expression.matchAny("type", "Valley")),
      MultiExpression.entry("wetlands", Expression.matchAny("type", "Wetlands"))
    ));
  }

  // BUILDING

  /**
   * Building function -- the distinctions ZTM 101 draws. Applied by {@link org.openmaptiles.addons.layers.LmBuilding}
   * to the feature the upstream {@code building} layer has already emitted, so no upstream file has to be modified.
   */
  public interface LmBuildingSchema {

    final class Fields extends SchemaFields {

    }

    // ORDER MATTERS: MultiExpression returns the FIRST matching entry. cooling_tower has to stay at the top --
    // a cooling tower is routinely tagged building=industrial as well, so below that entry it would never fire.
    MultiExpression<String> BUILDING_CLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("cooling_tower", Expression.matchAny("man_made", "cooling_tower")),
      MultiExpression.entry("industrial",
        Expression.matchAny("building", "industrial", "factory", "works", "warehouse", "hangar")),
      MultiExpression.entry("religious",
        Expression.matchAny("building",
          "church", "chapel", "cathedral", "monastery", "mosque", "synagogue", "temple")),
      MultiExpression.entry("institutional",
        Expression.matchAny("building",
          "school", "university", "college", "kindergarten", "hospital", "public", "civic",
          "government")),
      MultiExpression.entry("agricultural",
        Expression.matchAny("building",
          "barn", "farm_auxiliary", "cowshed", "stable", "greenhouse", "silo", "storage_tank")),
      MultiExpression.entry("commercial",
        Expression.matchAny("building", "commercial", "retail", "supermarket", "kiosk"))
    ));
  }

  // RAILWAY

  /**
   * Railway equipment -- the distinction ZTM 201-204 draws between single and multiple track and between electrified
   * and not. Applied by {@link org.openmaptiles.addons.layers.LmRailway} to the feature the upstream
   * {@code transportation} layer has already emitted, so no upstream file has to be modified.
   */
  public interface LmRailwaySchema {

    final class Fields extends SchemaFields {

      public static final String ELECTRIFIED = "electrified";
      public static final String TRACKS = "tracks";
      public static final String USAGE = "usage";
    }

    /**
     * {@code electrified} values that mean the line is under power. Everything else -- {@code no}, an unrecognised
     * value, or no tag at all -- is reported the same way, by leaving the attribute off: ZTM 201/202 is simply what a
     * line looks like when nothing says it is electrified.
     */
    Set<String> ELECTRIFIED_VALUES = Set.of("contact_line", "rail", "yes", "4th_rail", "ground-level_power_supply");

    /**
     * The {@code usage} values the key defines. Anything else is a typo or a local experiment, and this is the one
     * attribute where letting it through is expensive: {@code transportation} merges its lines at every zoom and only
     * lines carrying identical attributes merge, so one stray value is a line that stops joining its neighbours.
     */
    Set<String> USAGE_VALUES = Set.of("main", "branch", "industrial", "military", "tourism");
  }

  // FOREST TYPE

  /**
   * Forest type -- the coniferous/broadleaf distinction both ZTM 404 and DTK carry and {@code landcover.subclass}
   * cannot: subclass records which OSM key was used ({@code wood} or {@code forest}), not what grows there. Applied by
   * {@link org.openmaptiles.addons.layers.LmLeafType} to the polygon the upstream {@code landcover} layer has already
   * emitted.
   */
  public interface LmLeafTypeSchema {

    final class Fields extends SchemaFields {

      public static final String LEAF_TYPE = "leaf_type";
    }

    /**
     * The four documented {@code leaf_type} values. Anything else is a typo or a tagging experiment, and letting it
     * through would cost a merge in every tile for a value no style can draw.
     */
    Set<String> LEAF_TYPE_VALUES = Set.of("broadleaved", "needleleaved", "mixed", "leafless");
  }

  // PROTECTED AREAS

  /**
   * Protection level -- ZTM 522. Not a missing feature but a missing normalisation: {@code park.class} is the raw
   * lower-cased {@code protection_title}, so a Czech reserve arrives as {@code prirodni_rezervace_(pr)} next to an
   * English {@code national_park}. {@code protect_class} is the IUCN-aligned number that says the same thing in any
   * country. Applied by {@link org.openmaptiles.addons.layers.LmPark}.
   */
  public interface LmParkSchema {

    final class Fields extends SchemaFields {

      public static final String PROTECT_CLASS = "protect_class";
    }
  }

  // PLACES UPSTREAM DROPS

  /**
   * The {@code place=*} values that never reach a tile. {@code Tables.OsmCityPoint.MAPPING} takes nine settlement
   * values and only on a named NODE, so {@code locality}, {@code farm}, {@code square} and {@code allotments} are
   * filtered out before any layer sees them -- {@code locality} alone being the second most used value of the key,
   * nearly two million worldwide and 37 253 named ones in Czechia.
   * <p>
   * For a survey map that is not a rounding error: a locality is a field name, a forest compartment, a vanished hamlet,
   * a named crossroads. ZTM 10 is full of them and they are a large part of what separates a survey sheet from a hiking
   * map. Emitted by {@link org.openmaptiles.addons.layers.LmPlace} INTO the upstream {@code place} layer, for the
   * reasons given there.
   */
  public interface LmPlaceSchema {

    /**
     * Four disjoint values, so unlike {@code OUTDOOR_POI_CLASS_MAPPING} the order of these entries carries no meaning
     * -- no element can match two of them.
     */
    MultiExpression<String> LM_PLACE_CLASS_MAPPING = MultiExpression.of(List.of(
      MultiExpression.entry("locality", Expression.matchAny("place", "locality")),
      MultiExpression.entry("farm", Expression.matchAny("place", "farm")),
      MultiExpression.entry("square", Expression.matchAny("place", "square")),
      MultiExpression.entry("allotments", Expression.matchAny("place", "allotments"))
    ));

    /**
     * Where each class starts. A farmstead is a settlement, but a far smaller one than the hamlet -- which upstream
     * brings in at z11, not 13, since {@code HAMLET} sits at or below {@code SUBURB} in {@code PlaceType}. z13 is late
     * enough for a single farm and is the first zoom {@code topo/place.glug} draws its hamlet-class layer at. A square
     * is an orientation point INSIDE a town, and at z13 the town itself is a dot, so its square would be noise; an
     * allotment colony is drawn as an area from {@code landcover} already and only the name is missing.
     */
    Map<String, Integer> LM_PLACE_MIN_ZOOM_BY_CLASS = Map.of(
      "locality", 13,
      "farm", 13,
      "square", 14,
      "allotments", 14
    );

    /**
     * Precedence inside one label-grid cell, most important first. The locality is last precisely because it is the
     * most numerous: where a cell is full, the name of a place somebody lives should outlast the name of a field.
     */
    List<String> LM_PLACE_CLASS_PRECEDENCE = List.of("farm", "square", "allotments", "locality");
  }
}
