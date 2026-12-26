package dev.lastact;

import java.util.concurrent.TimeUnit;

/** One eligibility decision per absence. Never poll while the game stays in focus. */
final class ReturnCheck {
    private boolean away;
    private long since;

    boolean changed(boolean focused,long now){
        if(!focused){
            if(!away)since=now;
            away=true;
            return false;
        }
        boolean due=away && now-since>=TimeUnit.HOURS.toMillis(1);
        away=false;
        return due;
    }
}
