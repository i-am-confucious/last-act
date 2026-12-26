package dev.lastact;

import java.util.*;
import java.util.stream.Collectors;

/** Scene IDs are append-only. A custom list stays fixed when new scenes ship. */
final class Rotation {
    private final List<Integer> remaining=new ArrayList<>();
    private BitSet active=new BitSet();
    private int previous=-1;

    static BitSet all(){
        BitSet ids=new BitSet();
        ids.set(0,Scenes.NAMES.length);
        return ids;
    }
    static BitSet parse(String raw){
        if("all".equals(raw))return all();
        BitSet ids=new BitSet();
        for(String token:raw.split(",")){
            try{
                int i=Integer.parseInt(token.trim());
                if(i>=0 && i<Scenes.NAMES.length)ids.set(i);
            }catch(NumberFormatException ignored){}
        }
        return ids.isEmpty()?all():ids;
    }
    static String encode(BitSet selected){
        if(selected.equals(all()))return "all";
        return selected.stream().mapToObj(Integer::toString).collect(Collectors.joining(","));
    }
    int next(BitSet selected){
        if(selected.isEmpty())throw new IllegalArgumentException("Select at least one finisher");
        if(!active.equals(selected)){
            active=(BitSet)selected.clone();
            remaining.clear();
        }
        if(remaining.isEmpty()){
            active.stream().forEach(remaining::add);
            Collections.shuffle(remaining);
            if(remaining.size()>1 && remaining.getLast()==previous)
                Collections.swap(remaining,0,remaining.size()-1);
        }
        return previous=remaining.removeLast();
    }
}
