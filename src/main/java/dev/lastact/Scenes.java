package dev.lastact;

final class Scenes {
    static final String[] NAMES = {
        "Tractor Beam", "Orbit Punch", "Loot Bites Back", "Bubble Trouble", "Last Train",
        "Event Horizon", "Final Judgement", "Riftblade", "Prism Break", "Leviathan",
        "Jackpot Claw", "Unplugged", "Bass Cannon", "Duck and Cover", "Final Countdown",
        "Cosmic Catnap", "Smash Burger", "Dune Grinder", "Goal Rush", "Ticket Storm",
        "Chrono Collapse", "Ash Phoenix", "Saturn Roll", "Rabbit Roulette", "Checkmate",
        "Oreo Burst"
    };
    static final double[] SECONDS = {1.95,1.60,1.90,1.85,1.70, 2.35,2.50,2.10,1.95,2.65, 2.00,1.85,1.75,1.85,2.10,
                                     2.15,2.10,2.25,2.05,2.20, 2.65,2.45,2.40,2.55,2.60, 2.20};
    static final double[] IMPACT = {.28,.28,.50,.64,.41, .74,.45,.25,.55,.425, .32,.65,.43,.35,.62,
                                    .59,.64,.58,.36,.61, .63,.36,.595,.525,.63, OreoBurst.BREAK};
    static final int DEFAULT_LENGTH = 130;
    static final int OREO_BURST=25;

    static void draw(Fx f,int id,double t) {
        f.push();
        f.fade(1-Fx.smooth(.935,1,t));
        if (id<5) Wild.draw(f,id,t);
        else if (id<10) Cosmic.draw(f,id,t);
        else if (id<15) Arcade.draw(f,id,t);
        else if (id<20) Chaos.draw(f,id,t);
        else if (id<OREO_BURST) Mythic.draw(f,id,t);
        else OreoBurst.draw(f,t);
        f.pop();
    }
}
