package dev.lastact;

final class Scenes {
    static final String[] NAMES = {
        "Tractor Beam", "Orbit Punch", "Loot Bites Back", "Bubble Trouble", "Last Train",
        "Event Horizon", "Final Judgement", "Riftblade", "Prism Break", "Leviathan",
        "Jackpot Claw", "Unplugged", "Bass Cannon", "Duck and Cover", "Final Countdown"
    };
    static final double[] SECONDS = {1.95,1.60,1.90,1.85,1.70, 2.35,2.50,2.10,1.95,2.65, 2.00,1.85,1.75,1.85,2.10};
    static final double[] IMPACT = {.28,.28,.50,.64,.41, .74,.45,.25,.55,.425, .32,.65,.43,.35,.62};

    static void draw(Fx f,int id,double t) {
        f.push();
        f.fade(1-Fx.smooth(.935,1,t));
        if (id<5) Wild.draw(f,id,t);
        else if (id<10) Cosmic.draw(f,id,t);
        else Arcade.draw(f,id,t);
        f.pop();
    }
}
