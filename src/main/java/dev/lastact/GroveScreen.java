package dev.lastact;

import java.io.IOException;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.rule.GameRules;

/** Only reachable outside a world. Minecraft starts and saves the session with its normal loader. */
public final class GroveScreen extends Screen {
    private static final RegistryKey<WorldPreset> PRESET=RegistryKey.of(RegistryKeys.WORLD_PRESET,
            Identifier.of("lastact","oreo_grove"));
    private static final Identifier HERD=Identifier.of("lastact","textures/gui/grove_animals.png");
    private static final String[] NAMES={"Creme Cow","Wafer Pig","Crumb Chicken"};
    private static final String[] GIFTS={"Jump Boost","Speed","Slow Falling"};
    private static final int[] COLORS={0xff81ffdc,0xff8edbff,0xffffacd3};
    private static final long START_SEED=104732L;
    private final Screen parent;
    private boolean creative=true,starting;
    private String seedText=Long.toString(START_SEED),problem;
    private int x,y;

    public GroveScreen(Screen parent){
        super(Text.literal(GroveFiles.NAME));
        this.parent=parent;
    }
    public static boolean available(MinecraftClient mc){
        return OreoCraft.settings!=null && OreoCraft.settings.master && mc.world==null
                && mc.player==null && !mc.isDemo() && !mc.isIntegratedServerRunning();
    }

    private ButtonWidget button(int left,int top,int width,String label,ButtonWidget.PressAction action){
        return addDrawableChild(ButtonWidget.builder(Text.literal(label),action)
                .dimensions(x+left,y+top,width,20).build());
    }
    private String mode(){return creative?"Mode: Creative":"Mode: Survival";}
    @Override protected void init(){
        x=(width-288)/2;y=(height-218)/2;
        button(0,137,125,mode(),b->{
            creative=!creative;
            b.setMessage(Text.literal(mode()));
        });
        var field=addDrawableChild(new TextFieldWidget(textRenderer,x+164,y+138,123,18,Text.literal("Seed")));
        field.setMaxLength(32);
        field.setPlaceholder(Text.literal("Random"));
        field.setText(seedText);
        field.setChangedListener(t->seedText=t);
        button(0,194,66,"Cancel",b->close());
        button(70,194,54,"Info",b->client.setScreen(new InfoScreen(this)));
        button(128,194,160,"Create new world",b->create());
    }

    private void create(){
        if(starting || !available(client))return;
        starting=true;
        long seed=GeneratorOptions.parseSeed(seedText.strip()).orElseGet(GeneratorOptions::getRandomSeed);
        var config=new DataConfiguration(new DataPackSettings(List.of("vanilla","file/"+GroveFiles.PACK),List.of()),
                DataConfiguration.SAFE_MODE.enabledFeatures());
        String name;
        try{
            name=GroveFiles.create(client.getLevelStorage().getSavesDirectory());
        }catch(IOException ex){
            starting=false;
            problem="Could not write the new world. Check latest.log.";
            System.err.println("[OreoCraft] Could not prepare the Grove save. "+ex);
            return;
        }
        var rules=new GameRules(config.enabledFeatures());
        // Keep the default welcome clearing between the first two plants, away from the canopy edges.
        if(seed==START_SEED)rules.setValue(GameRules.RESPAWN_RADIUS,0,null);
        var info=new LevelInfo(name,creative?GameMode.CREATIVE:GameMode.SURVIVAL,false,
                creative?Difficulty.PEACEFUL:Difficulty.NORMAL,creative,rules,config);
        var generator=new GeneratorOptions(seed,true,false);
        // On a data-load error the vanilla loader returns to the supplied fallback screen.
        var fallback=new GroveScreen(parent);
        fallback.creative=creative;
        fallback.seedText=seedText;
        fallback.problem="World loading failed. Check latest.log.";
        client.createIntegratedServerLoader().createAndStart(name,info,generator,
                lookup->lookup.getOrThrow(RegistryKeys.WORLD_PRESET).getOrThrow(PRESET)
                        .value().createDimensionsRegistryHolder(),fallback);
    }

    @Override public void close(){client.setScreen(parent);}
    @Override public void render(DrawContext g,int mouseX,int mouseY,float delta){
        g.fill(x-7,y-5,x+295,y+220,0xf3131729);
        g.fill(x-7,y-5,x+295,y-3,0xff81ffdc);
        g.drawCenteredTextWithShadow(textRenderer,"Oreo Grove  •  Eight biomes",x+144,y+2,0xffffffff);
        g.drawTexture(RenderPipelines.GUI_TEXTURED,HERD,x,y+16,0,0,288,60,576,120,576,120);
        for(int i=0;i<3;i++){
            int cx=x+48+i*96;
            g.drawCenteredTextWithShadow(textRenderer,NAMES[i],cx,y+81,COLORS[i]);
            g.drawCenteredTextWithShadow(textRenderer,GIFTS[i],cx,y+93,0xffecf3ff);
        }
        g.drawCenteredTextWithShadow(textRenderer,"Feed a cookie for a 30-second boost.",x+144,y+112,0xffbacde5);
        g.drawTextWithShadow(textRenderer,"Seed",x+133,y+143,0xffecf3ff);
        String hint=creative?"Peaceful • Commands on":"Normal • Commands off";
        g.drawCenteredTextWithShadow(textRenderer,hint,x+144,y+164,0xffc9d7e6);
        g.drawCenteredTextWithShadow(textRenderer,problem==null?"Creates a separate singleplayer save.":problem,
                x+144,y+178,problem==null?0xff94e3d6:0xffffb983);
        super.render(g,mouseX,mouseY,delta);
    }
}
