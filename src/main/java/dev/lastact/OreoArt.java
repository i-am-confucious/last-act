package dev.lastact;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Identifier;

/** Keep vanilla layout, draw order, other namespaces and custom item models intact. */
public final class OreoArt {
    private record Sprite(Oreo effect,Identifier replacement){}
    private static final Map<Identifier,Sprite> HUD=new HashMap<>();
    static {
        sprites(Oreo.HOTBAR,"hotbar","hotbar_selection","hotbar_offhand_left","hotbar_offhand_right");
        sprites(Oreo.XP,"experience_bar_background","experience_bar_progress");
        sprites(Oreo.FOOD,"food_empty","food_half","food_full","food_empty_hunger","food_half_hunger","food_full_hunger");
    }
    private static void sprites(Oreo effect,String... names){
        for(String name:names)HUD.put(Identifier.ofVanilla("hud/"+name),new Sprite(effect,Identifier.of("lastact","hud/"+name)));
    }
    public static Identifier hud(Identifier id){
        Sprite sprite=HUD.get(id);
        return sprite!=null && sprite.effect.on()?sprite.replacement:id;
    }

    private static final Identifier GOLD=Identifier.of("lastact","golden_oreo");
    private static final Identifier MAGIC=Identifier.of("lastact","enchanted_oreo");
    private static final Identifier CHARM=Identifier.of("lastact","cookie_totem");
    public static Object item(Object key){
        if(!(key instanceof Identifier id) || !"minecraft".equals(id.getNamespace()))return key;
        return switch(id.getPath()){
            case "golden_apple" -> Oreo.GOLD.on()?GOLD:id;
            case "enchanted_golden_apple" -> Oreo.GOLD.on()?MAGIC:id;
            case "totem_of_undying" -> Oreo.CHARM.on()?CHARM:id;
            default -> id;
        };
    }
}
