package dev.lastact;

/** Keys are stable across menu rearrangements. Each effect has an independent preference. */
enum Oreo {
    ANCHOR("anchor","Stuffed anchors","Every glowstone adds a layer of cream. Switch off to use your saved anchor skin."),
    METER("meter","Filling gauge","Look at an anchor to see a tiny cookie fill beside your crosshair."),
    CHARGE("charge","Charge pop","A 3D sandwich pops open above an anchor as you charge it."),
    GOLD("gold","Golden Oreos","Golden apples become golden sandwich cookies. Enchanted ones have purple filling and keep their glint."),
    CHARM("charm","Cookie totem","Totems of Undying look like little winged cookies with emerald eyes."),
    CRYSTALS("crystals","Cookie crystals","A sandwich cookie spins inside two blue frames. The Crystals slider still works."),
    SKY("sky","Cookie sky","A baked cookie sun and a moon that gets eaten in phases."),
    TRAIL("trail","Sprint crumbs","Sprinting on the ground leaves a short trail of tumbling cookies."),
    BLAST("blast","Cookie blasts","Nearby explosions throw cookies and milk into the air."),
    FINALE("finale","Finisher storm","Add a cookie shower at impact to every finisher, including your own."),
    TOTEM("totem","Totem wings","When your totem pops, see a cookie halo and wings in third person or a burst at the screen edges."),
    DAMAGE("damage","Milk splatter","A splash of milk runs down the top of the screen when you take damage."),
    DIVE("dive","Milk dunk","Cookie bubbles float up the edges of the screen while underwater."),
    SOUND("sound","Crunch sounds","Local plops and crunches on charges, totems and finishers. Requires Sound in the main menu."),
    HOTBAR("hotbar","Wafer hotbar","A chocolate tray with a bright cream frame around the selected slot."),
    FOOD("food","Cookie hunger","Full, half and empty sandwiches show hunger. Green filling marks the Hunger effect."),
    XP("xp","Milk XP","Fill the experience bar with milk. The level and progress stay the same."),
    RETICLE("reticle","Crumb orbit","Tiny cookie crumbs orbit the original crosshair. The center stays clear."),

    SUIT("suit","My Oreo suit","Wear the blue Oreo skin on this client, including first-person arms. Your account skin stays unchanged."),
    PLAYERS("players","Other players","Give other players cookie suits in team or player colors. Names and armor stay visible."),
    MOBS("mobs","Wafer mobs","Chocolate fur, cream stripes and blue accents on creatures, enemies and bosses."),
    ARMOR("armor","Cream armor","Embossed equipment, trims and Elytra. Keeps material colors distinct."),
    TERRAIN("terrain","Cookie blocks","Layered wafers, stamped Oreos and biscuit textures on building blocks and terrain."),
    PLANTS("plants","Mint forests","Change wood, plants, crops and foliage into mint and chocolate."),
    LIQUIDS("liquids","Milk rivers","Cream currents, caramel lava, frosted ice and milk foam. Water still picks up biome color."),
    ORES("ores","Candy ores","Colored candy centers and chocolate seams for ores and mineral storage blocks."),
    TOOLS("tools","Cookie weapons","Frosted edges, cookie grips and bright material colors on weapons and tools."),
    ITEMS("items","Cookie items","Style food, crystals, drops and inventory items. Special golden Oreos and totems have separate switches."),
    PARTICLES("particles","Cookie particles","Turn particles into spinning cookies, milk flecks and colored crumbs."),
    WEATHER("weather","Milk weather","Milk rain, tiny cookie snowflakes and a chocolate sky in the End."),
    GLINT("glint","Glitter icing","Cream and blue shimmer on enchanted items and equipment."),
    MENUS("menus","Wafer menus","Dark biscuit panels, cream highlights, blue buttons and cookie inventory backgrounds."),
    STATUS("status","Candy HUD","Style hearts, armor points, effects, boss bars and map icons. Keeps health colors distinct."),
    ART("art","Cookie paintings","Hang giant cookie portraits and night-sky cookie mosaics."),
    DECOR("decor","Sweet furniture","Style chests, beds, pots, signs, boats, banners and shields."),
    MAGIC("magic","Milk magic","Color beams, portals, fire, orbs, projectiles and screen effects."),
    BREAKS("breaks","Block cookies","Broken blocks scatter tiny cookies in the colors of their material."),
    DEATHS("deaths","Enemy cookies","Other players and hostile mobs burst into cookies in their own colors.");

    static final int PER_PAGE=18;

    final String key,title,hint;
    Oreo(String key,String title,String hint){this.key=key;this.title=title;this.hint=hint;}
    boolean on(){
        Settings s=OreoCraft.settings;
        return s!=null && s.master && s.oreoMode && s.oreos.contains(this);
    }
}
