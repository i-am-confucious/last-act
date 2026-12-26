package dev.lastact;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Previews use the same pixel data as the block, generated item models and celestial atlas. */
public final class OreoGallery {
    private static final int WIDTH=1280;
    private final BufferedImage image=new BufferedImage(WIDTH,806,BufferedImage.TYPE_INT_RGB);
    private final Graphics2D g=image.createGraphics();
    private final Path textures;
    private OreoGallery(Path path){
        textures=path;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }
    private void label(String text,int x,int baseline,int size,int color,boolean centered){
        g.setColor(new Color(color));
        g.setFont(new Font(Font.SANS_SERIF,Font.BOLD,size));
        g.drawString(text,x-(centered?g.getFontMetrics().stringWidth(text)/2:0),baseline);
    }
    private BufferedImage read(String key)throws IOException{
        return ImageIO.read(textures.resolve(key+".png").toFile());
    }
    private void sprite(String key,int x,int y,int scale)throws IOException{
        var art=read("gui/sprites/hud/"+key);
        g.drawImage(art,x,y,art.getWidth()*scale,art.getHeight()*scale,null);
    }
    private void sheet()throws IOException{
        g.setColor(new Color(0x0d1322));g.fillRect(0,0,WIDTH,806);
        label("Oreo Mode",46,62,42,0xf4f8ff,false);
        label("Respawn Anchor   /   0–4 glowstone",802,57,24,0xa4c8ed,false);
        for(int i=0;i<=4;i++){
            int cx=160+i*240;
            var cube=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
            cube.setRGB(0,0,64,64,AnchorIcons.cube(AnchorSkin.STUFFED,i),0,64);
            g.drawImage(cube,cx-96,91,192,192,null);
            label(Integer.toString(i),cx,324,26,0xffefd0,true);
        }
        g.setColor(new Color(0x18253c));g.fillRect(0,351,WIDTH,233);
        String[] names={"golden_oreo","enchanted_oreo","cookie_totem"};
        String[] labels={"Golden Oreo","Enchanted Oreo","Cookie totem"};
        for(int i=0;i<3;i++){
            int cx=130+202*i;
            g.drawImage(read("item/"+names[i]),cx-80,367,160,160,null);
            label(labels[i],cx,556,21,0xfff4db,true);
        }
        int x=676,y=399;
        for(int i=0;i<10;i++)sprite(i==2?"food_half":i<2?"food_empty":"food_full",x+303+24*i,y,3);
        sprite("experience_bar_background",x,y+32,3);
        g.setClip(x,y+32,354,15);
        sprite("experience_bar_progress",x,y+32,3);
        g.setClip(null);
        sprite("hotbar",x,y+50,3);
        sprite("hotbar_selection",x+177,y+50,3);
        label("Wafer hotbar, cookie hunger and milk XP",x+272,556,21,0xc0eaff,true);
        var sheet=read("sky");
        int side=sheet.getWidth()/3;
        for(int i=0;i<9;i++){
            int sx=i%3*side,sy=i/3*side,dx=16+139*i;
            g.drawImage(sheet,dx,606,dx+136,742,sx,sy,sx+side,sy+side,null);
        }
        label("Cookie sun and moon phases",WIDTH/2,776,22,0xc0eaff,true);
        g.dispose();
    }
    public static void main(String[] args)throws Exception{
        var proof=new OreoGallery(Path.of(args[1]));
        proof.sheet();
        ImageIO.write(proof.image,"png",Path.of(args[0]).toFile());
    }
}
