package dev.lastact;

import java.util.*;

/** Evidence is scoped to one client world and keyed by that world's actual remote player objects. */
final class KillTracker<P> {
    private static final long WINDOW = 600_000_000L;
    private record Evidence(boolean credited, long at){}
    private final Map<P,Evidence> hits=new WeakHashMap<>(), credits=new WeakHashMap<>();
    private final Map<P,Long> deaths=new WeakHashMap<>();
    void damage(P victim,boolean ours,long now){hits.put(victim,new Evidence(ours,now));}
    void credit(P victim,boolean ours,long now){credits.put(victim,new Evidence(ours,now));}
    void reset(P victim){hits.remove(victim); credits.remove(victim); deaths.remove(victim);}
    void clear(){hits.clear(); credits.clear(); deaths.clear();}
    boolean death(P victim,long now) {
        Evidence credit=credits.remove(victim), hit=hits.remove(victim);
        Long last=deaths.put(victim,now);
        if(last!=null && now-last<1_000_000_000L)return false;
        // Structured server credit takes precedence, even if the final damage had another source.
        if(credit!=null && now-credit.at<=WINDOW) return credit.credited;
        return hit!=null && hit.credited && now-hit.at<=WINDOW;
    }
}
