package dev.lastact;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.imageio.ImageIO;

/** Headless swatch sheet, rendered from the same texels the client uploads. */
public final class AnchorGallery {
    private static final int MARGIN=48, COLS=3, CELL=544, ROW=634, HEADER=130;
    private static final int DX=176, DY=88, RISE=216, TILE=64, GAP=14;
    private static final int PAPER=0x0c1018, RULE=0x242c39;

    private static double luma(int color) {
        return .23*(color>>16&255)+.68*(color>>8&255)+.09*(color&255);
    }
    private static int channel(double value) {
        return Math.clamp((int)(value+.5),0,255);
    }
    private static int shade(int color,double light) {
        return channel((color>>16&255)*light)<<16 |
               channel((color>>8&255)*light)<<8 | channel((color&255)*light);
    }
    private static int tint(int surface,int[] top,int[] side) {
        // Light from bright texels spills onto the stage, never into the swatches.
        double r=0,g=0,b=0,total=0;
        for(int[] pixels:new int[][]{top,side}) for(int c:pixels) {
            int red=c>>16&255,green=c>>8&255,blue=c&255;
            int chroma=Math.max(red,Math.max(green,blue))-Math.min(red,Math.min(green,blue));
            double w=(luma(c)+1)*(chroma+16);
            r+=w*red; g+=w*green; b+=w*blue; total+=w;
        }
        double denom=Math.max(total*60,Math.max(r,Math.max(g,b)));
        return channel((surface>>16&255)+35*r/denom)<<16 |
               channel((surface>>8&255)+35*g/denom)<<8 | channel((surface&255)+35*b/denom);
    }
    private static int stage(double x,double y,int tint) {
        double dx=x/(CELL*.5),dy=(y-202)/252;
        double glow=Math.pow(Math.max(0,1-dx*dx-dy*dy),1.4);
        // A contact shadow follows the diamond footprint.
        double d=Math.abs(x)+2*Math.abs(y-DY-RISE-10);
        double light=1-.76*Math.exp(-Math.pow(d/175,3));
        int r=PAPER>>16&255,g=PAPER>>8&255,b=PAPER&255;
        return channel(light*(r+glow*((tint>>16&255)-r)))<<16 |
               channel(light*(g+glow*((tint>>8&255)-g)))<<8 |
               channel(light*(b+glow*((tint&255)-b)));
    }

    // Inverse projection keeps the three planes watertight. Four subpixel
    // samples per edge smooth the silhouette without filtering the texture.
    private static void cube(BufferedImage sheet,int cx,int topY,int[] top,int[] side) {
        int[] dst=((DataBufferInt)sheet.getRaster().getDataBuffer()).getData();
        int accent=tint(PAPER,top,side);
        for(int py=-28;py<RISE+2*DY+31;py++) for(int px=-CELL/2;px<CELL/2;px++) {
            int pos=(topY+py)*sheet.getWidth()+cx+px;
            int bg=stage(px+.5,py+.5,accent);
            if(px < -DX || px>=DX || py<0 || py>=RISE+2*DY) {dst[pos]=bg; continue;}
            int rs=0,gs=0,bs=0;
            for(int j=0;j<4;j++) for(int i=0;i<4;i++) {
                double x=(px+(i+.5)*.25)/DX, y=py+(j+.5)*.25;
                double edge=DY*(2-Math.abs(x));
                int color=bg;
                if(y>=Math.abs(x)*DY && y<edge) {
                    int u=(int)(8*(y/DY+x)),v=(int)(8*(y/DY-x));
                    color=top[u+16*v];
                } else if(y>=edge && y<edge+RISE) {
                    double v=(y-edge)/RISE;
                    int u=(int)(16*(x<0?x+1:x));
                    int texel=side[u+16*(int)(16*v)];
                    double emission=Math.clamp((luma(texel)-160)/95,0,1);
                    double diffuse=(x<0?.972:.752)-.058*v*v;
                    color=shade(texel,diffuse+(1-diffuse)*emission);
                }
                rs+=color>>16&255; gs+=color>>8&255; bs+=color&255;
            }
            dst[pos]=((rs+8)/16<<16)|((gs+8)/16<<8)|(bs+8)/16;
        }
    }

    private static void centered(Graphics2D g,String text,int x,int baseline) {
        g.drawString(text,x-g.getFontMetrics().stringWidth(text)/2,baseline);
    }

    private static void panel(BufferedImage sheet,Graphics2D g,int cx,int y,AnchorSkin skin) {
        int[][] sides=new int[5][];
        for(int i=0;i<5;i++)sides[i]=skin.pixels("side"+i);
        cube(sheet,cx,y+30,skin.pixels("top"),sides[4]);
        g.setFont(new Font(Font.SANS_SERIF,Font.BOLD,33));
        g.setColor(new Color(0xedf2fa));
        centered(g,skin.title,cx,y+475);
        int[] dst=((DataBufferInt)sheet.getRaster().getDataBuffer()).getData();
        g.setFont(new Font(Font.SANS_SERIF,Font.BOLD,21));
        g.setColor(new Color(0xa7b4c7));
        for(int charge=0;charge<=4;charge++) {
            int x=cx-TILE/2+(charge-2)*(TILE+GAP);
            int[] pixels=sides[charge];
            for(int v=0;v<TILE;v++) for(int u=0;u<TILE;u++)
                dst[(y+505+v)*sheet.getWidth()+x+u]=pixels[(v/4)*16+u/4];
            centered(g,Integer.toString(charge),x+TILE/2,y+598);
        }
    }

    private static void header(Graphics2D g,int width) {
        g.setColor(new Color(0xf1f6fc));
        g.setFont(new Font(Font.SANS_SERIF,Font.BOLD,58));
        g.drawString("Respawn Anchors",MARGIN+13,86);
        // Same compact lettering as the effect gallery.
        int[][] glyphs={
            {14,31,27,27,27,31,14},{30,31,27,30,28,30,27},
            {31,31,24,30,24,31,31},{14,31,27,27,27,31,14},
            {15,31,24,24,24,31,15},{30,31,27,30,28,30,27},
            {14,31,27,31,31,27,27},{31,31,24,30,30,24,24},
            {31,31,14,14,14,14,14}
        };
        for(int i=0;i<glyphs.length;i++) for(int y=0;y<7;y++) {
            int x=width-MARGIN-14-24*(glyphs.length-i);
            g.setColor(new Color(i<4?(y<4?0xf5f5ff:0xc1b8ed):(y<4?0x91e4ff:0x53b7ff)));
            for(int j=0;j<5;j++) if((glyphs[i][y]&(16>>j))!=0)
                g.fillRect(x+4*j+6-y,52+4*y,4,4);
        }
    }

    public static void main(String[] args) throws Exception {
        if(args.length!=1)throw new IllegalArgumentException("Usage: AnchorGallery <file.png>");
        AnchorSkin[] skins=Arrays.stream(AnchorSkin.values()).filter(s->s!=AnchorSkin.ORIGINAL && s!=AnchorSkin.STUFFED)
                                 .toArray(AnchorSkin[]::new);
        int rows=(skins.length+COLS-1)/COLS;
        int width=2*MARGIN+COLS*CELL, height=HEADER+ROW*rows+15;
        BufferedImage image=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
        Arrays.fill(((DataBufferInt)image.getRaster().getDataBuffer()).getData(),PAPER);
        Graphics2D g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        header(g,width);
        for(int i=0;i<skins.length;i++)
            panel(image,g,MARGIN+CELL/2+CELL*(i%COLS),HEADER+ROW*(i/COLS),skins[i]);
        g.setColor(new Color(RULE));
        for(int j=0;j<rows;j++)g.fillRect(MARGIN,HEADER+j*ROW,width-2*MARGIN,2);
        for(int col=1;col<COLS;col++)
            g.fillRect(MARGIN+col*CELL-1,HEADER,2,rows*ROW-16);
        g.dispose();
        Path path=Path.of(args[0]).toAbsolutePath();
        Files.createDirectories(path.getParent());
        ImageIO.write(image,"png",path.toFile());
    }
}
