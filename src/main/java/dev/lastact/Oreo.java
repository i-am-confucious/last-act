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
    RETICLE("reticle","Crumb orbit","Tiny cookie crumbs orbit the original crosshair. The center stays clear.");

    final String key,title,hint;
    Oreo(String key,String title,String hint){this.key=key;this.title=title;this.hint=hint;}
    boolean on(){
        Settings s=OreoCraft.settings;
        return s!=null && s.master && s.oreoMode && s.oreos.contains(this);
    }
}
