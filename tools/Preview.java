package dev.lastact;

import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.Arrays;
import javax.imageio.*;
import javax.imageio.metadata.*;
import javax.imageio.stream.ImageOutputStream;
import static java.lang.Math.*;

/**
 * Standalone software renderer for the README. Uses the mod's actual geometry,
 * with a neutral gridded stage for scale. No game assets or OpenGL required.
 */
public final class Preview {
    private record Shot(double time,double x,double y,double size,double pitch,double yaw,int accent) {}
    private static final Shot[] SHOTS = {
        new Shot(.304, 0,1.84,4.60,.13,.04,0x6dfcc6),
        new Shot(.536,-.04,1.88,4.61,.16,.06,0xff766e),
        new Shot(.203, 0,1.25,3.41,.24,.24,0xffbd56),
        new Shot(.443, 0,1.57,3.72,.11,-.05,0xff7cac),
        new Shot(.531, .21,1.63,5.43,.19,.09,0xffaa65),
        new Shot(.218, 0,1.56,4.29,.13,0,0xd697ff),
        new Shot(.477, 0,2.02,5.69,.12,0,0xffda73),
        new Shot(.513, 0,1.52,4.32,.14,-.05,0x74d6ff),
        new Shot(.348, 0,1.43,4.37,.19,.16,0xb68cff),
        new Shot(.626,.67,1.78,4.77,.16,.07,0x65ddff),
        new Shot(.385, 0,1.43,3.54,.13,-.08,0x6bf2d8),
        new Shot(.503, 0,1.84,5.12,.13,.11,0xfc8fa3),
        new Shot(.447, 0,1.44,4.42,.12,0,0x939aff),
        new Shot(.450, 0,1.81,5.04,.13,0,0x90e7ac),
        new Shot(.786, 0,1.86,5.52,.17,.09,0xffac6f),
        new Shot(.525,-.654,1.88,4.73,.13,.08,0xff97dd),
        new Shot(.745, 0,1.85,4.81,.14,0,0xffae5c),
        new Shot(.402,-.21,1.29,4.36,.14,-.11,0xffba7b),
        new Shot(.437,-.16,1.56,5.78,.16,.09,0x69eebe),
        new Shot(.729, 0,1.84,5.16,.15,.08,0xfa75f2),
        new Shot(.309, 0,1.94,4.78,.13,0,0x5ceadb),
        new Shot(.664, 0,2.14,5.72,.13,0,0xff6546),
        new Shot(.427,-.76,1.47,6.26,.16,.06,0xf8af79),
        new Shot(.693, 0,2.14,5.45,.14,.08,0xe493ff),
        new Shot(.833, 0,1.54,5.83,.19,.08,0xffd061),
        new Shot(.330, 0,1.33,6.44,.132,0,0x8dccff)
    };
    private static final int OREO=25;
    private static final int SLATE=0x354269, CORNFLOWER=0x9abbff;
    private static final double[] STRIP={.080,.191,.306,.583};
    private static final int[] REEL = {15,16,17,18,19,20,21,22,23,24};
    private static final int INK=0x090b14;
    private final Fx fx = new Fx();
    private final int[] sky, screen;
    private final float[] depth;
    private final double[] x=new double[4], y=new double[4], z=new double[4], ground=new double[4];
    private final int side, rows, ss, width, imageHeight, height;
    private final double cs,sn,ca,sa,focal;
    private final int id;
    private final Shot shot;
    private final double distance;

    private Preview(int id,int width,int ss,boolean motion) {
        this(id,width,width,ss,motion);
    }

    private Preview(int id,int width,int imageHeight,int ss,boolean motion) {
        this.id=id;
        distance=id==OREO?8.45:6.05;
        this.width=width;
        this.ss=ss;
        this.imageHeight=imageHeight;
        this.height=imageHeight+(int)round(width*(id==OREO?.106:.14));
        side=width*ss;
        rows=imageHeight*ss;
        screen=new int[side*rows];
        sky=new int[screen.length];
        depth=new float[screen.length];
        Shot base=SHOTS[id];
        shot=motion && id!=OREO ? new Shot(0, id==22?-.65:base.x*.53,2.01,max(5.43,base.size),.15,base.yaw,base.accent) : base;
        cs=cos(shot.pitch); sn=sin(shot.pitch); ca=cos(shot.yaw); sa=sin(shot.yaw);
        focal=side*distance/shot.size;
        backdrop();
    }

    // The grid follows the same perspective as the meshes and fades into a soft horizon.
    private void backdrop() {
        for(int j=0;j<rows;j++) for(int i=0;i<side;i++) {
            double u=(i+.5)/side-.5,v=(rows*.5-j-.5)/side;
            double haze=exp(-6*(u*u+v*v));
            double hue=.124*haze;
            double dy=v*side/focal;
            if(sn>dy*cs) {
                double d=(shot.y+distance*sn)/(sn-dy*cs);
                double a=u*side/focal*d, b=(distance-d)*cs-dy*d*sn;
                double gx=shot.x+a*ca+b*sa, gz=b*ca-a*sa;
                double dist=gx*gx+gz*gz;
                double pool=exp(-.23*dist);
                double line=min(abs(gx-rint(gx)),abs(gz-rint(gz)));
                hue+=.055*pool+.062*exp(-.09*dist)*max(0,1-line/.022);
                hue*=1-.74*exp(-1.85*dist);
            }
            sky[j*side+i]=id==OREO
                ? blend(SLATE,CORNFLOWER,(int)round(255*(.42*haze+hue)))
                : blend(0x0a0e1a,shot.accent,(int)round(255*hue));
        }
    }

    private static int blend(int under,int over,int alpha) {
        int inv=256-alpha;
        int rb=((under&0xff00ff)*inv+(over&0xff00ff)*alpha)&0xff00ff00;
        int g=((under&0x00ff00)*inv+(over&0x00ff00)*alpha)&0x00ff0000;
        return (rb|g)>>>8;
    }

    private void drawFaces(boolean alpha) {
        for(int i=0;i<fx.count;i++) {
            int color=fx.colors[i];
            if(((color>>>24)!=255)!=alpha) continue;
            for(int k=0;k<4;k++) {
                int p=i*12+3*k;
                double xx=fx.xyz[p]-shot.x, yy=fx.xyz[p+1]-shot.y, zz=fx.xyz[p+2];
                double right=xx*ca-zz*sa, front=xx*sa+zz*ca;
                z[k]=1/max(.01,distance-yy*sn-front*cs);
                x[k]=side*.5+right*focal*z[k];
                y[k]=rows*.5-(yy*cs-front*sn)*focal*z[k];
                ground[k]=(fx.xyz[p+1]+.01)*z[k];
            }
            triangle(0,1,2,color);
            triangle(0,2,3,color);
        }
    }

    private void triangle(int a,int b,int c,int color) {
        int left=max(0,(int)floor(min(x[a],min(x[b],x[c]))));
        int right=min(side-1,(int)ceil(max(x[a],max(x[b],x[c]))));
        int top=max(0,(int)floor(min(y[a],min(y[b],y[c]))));
        int bottom=min(rows-1,(int)ceil(max(y[a],max(y[b],y[c]))));
        double ax=x[b]-x[a], ay=y[b]-y[a], bx=x[c]-x[a], by=y[c]-y[a];
        double det=ax*by-bx*ay;
        if(abs(det)<1e-7) return;
        double inv=1/det;
        int alpha=color>>>24;
        for(int j=top;j<=bottom;j++) {
            double yy=j+.5-y[a];
            for(int i=left;i<=right;i++) {
                double xx=i+.5-x[a];
                double u=(xx*by-yy*bx)*inv;
                if(u<0||u>1) continue;
                double v=(yy*ax-xx*ay)*inv;
                if(v<0||v>1-u) continue;
                double w=1-u-v;
                int p=j*side+i;
                float at=(float)(w*z[a]+u*z[b]+v*z[c]);
                if(at<depth[p]||w*ground[a]+u*ground[b]+v*ground[c]<0) continue;
                if(alpha==255) { depth[p]=at; screen[p]=color; }
                else screen[p]=blend(screen[p],color,alpha);
            }
        }
    }

    private void render(BufferedImage sheet,int left,int top,double t) {
        stage(sheet,left,top,t);
        label(sheet,left,top+imageHeight,width,height-imageHeight);
    }
    private void stage(BufferedImage sheet,int left,int top,double t) {
        Arrays.fill(depth,0);
        System.arraycopy(sky,0,screen,0,sky.length);
        fx.reset();
        Scenes.draw(fx,id,t);
        drawFaces(false);
        drawFaces(true);
        int[] dst=((DataBufferInt)sheet.getRaster().getDataBuffer()).getData();
        int stride=sheet.getWidth(), count=ss*ss;
        for(int j=0;j<imageHeight;j++) for(int i=0;i<width;i++) {
            int r=0,g=0,b=0;
            for(int a=0;a<ss;a++) for(int k=0;k<ss;k++) {
                int pixel=screen[(j*ss+a)*side+i*ss+k];
                r+=(pixel>>16)&255; g+=(pixel>>8)&255; b+=pixel&255;
            }
            dst[(top+j)*stride+left+i]=((r/count)<<16)|((g/count)<<8)|(b/count);
        }
    }
    private void label(BufferedImage sheet,int left,int top,int span,int barHeight) {
        int width = id==OREO ? (int)round(barHeight/.14) : this.width;
        Graphics2D g=sheet.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.translate(left,top);
        g.setColor(new Color(0x121827)); g.fillRect(0,0,span,barHeight);
        g.setColor(new Color(shot.accent)); g.fillRect(0,0,round(width*.012f),barHeight);
        g.setFont(new Font(Font.MONOSPACED,Font.BOLD,round(width*.052f)));
        g.drawString(id<9?"0"+(id+1):""+(id+1),round(width*.05f),round(width*.089f));
        g.setColor(new Color(0xf3f6ff));
        int px=round(width*.061f);
        do g.setFont(new Font(Font.SANS_SERIF,Font.BOLD,px--));
        while(g.getFontMetrics().stringWidth(Scenes.NAMES[id])>width*.795);
        g.drawString(Scenes.NAMES[id],round(width*.161f),round(width*.091f));
        g.dispose();
    }

    private static BufferedImage canvas(int width,int height) {
        BufferedImage image=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
        Arrays.fill(((DataBufferInt)image.getRaster().getDataBuffer()).getData(),INK);
        return image;
    }

    private static void marquee(BufferedImage image) {
        // CrystalOreo. Hand-lettered pixel glyphs with chrome highlights.
        int[][] logo={
            {15,31,24,24,24,31,15}, {30,31,27,30,28,30,27}, {27,27,27,14,4,4,4},
            {15,31,24,14,3,31,30}, {31,31,14,14,14,14,14},
            {14,31,27,31,31,27,27}, {24,24,24,24,24,31,31},
            {14,31,27,27,27,31,14}, {30,31,27,30,28,30,27},
            {31,31,24,30,24,31,31}, {14,31,27,27,27,31,14}
        };
        int[] tones={0x53efe0,0x7486ff,0xf65d9d};
        Graphics2D g=image.createGraphics();
        int center=image.getWidth()/2;
        for(int side=0;side<2;side++) {
            Graphics2D bar=(Graphics2D)g.create();
            if(side==1){ bar.translate(image.getWidth(),0); bar.scale(-1,1); }
            for(int i=0;i<3;i++) {
                int y=41+13*i, edge=center-421+14*i;
                bar.setPaint(new GradientPaint(0,y,new Color(0x151b31),edge,y,new Color(tones[i])));
                bar.fillPolygon(new int[]{9,edge,edge+7,9},new int[]{y,y,y+7,y+7},4);
                for(int j=0;j<2;j++) {
                    int p=edge+8+18*j;
                    bar.setColor(new Color(tones[i]));
                    bar.fillPolygon(new int[]{p,p+11,p+18,p+7},new int[]{y,y,y+7,y+7},4);
                }
            }
            bar.dispose();
        }
        for(int layer=1;layer>=0;layer--) for(int glyph=0;glyph<logo.length;glyph++) {
            int left=center-331+60*glyph;
            for(int row=0;row<7;row++) {
                g.setColor(new Color(layer==1?0x563482:
                    (glyph<7? (row<4?0x97ffff:0x46b8ff) : (row<4?0xffffff:0xd9c3ff))));
                for(int col=0;col<5;col++) if((logo[glyph][row]&(16>>col))!=0)
                    g.fillRect(left+10*col+(6-row)*2,20+10*row+layer*7,10,10);
            }
        }
        g.dispose();
    }
    private static void gallery(Path dir) throws Exception {
        int tile=360, h=tile+round(tile*.14f), gap=9;
        int header=110;
        int footerTop=header+gap+(OREO/5)*(h+gap);
        BufferedImage out=canvas(5*(tile+gap)+gap,footerTop+h+gap);
        marquee(out);
        for(int i=0;i<OREO;i++) {
            Preview p=new Preview(i,tile,3,false);
            p.render(out,gap+(i%5)*(tile+gap),header+gap+(i/5)*(h+gap),SHOTS[i].time);
            System.out.printf("%02d %-24s %d quads%n",i+1,Scenes.NAMES[i],p.fx.count);
        }
        // The finale is a single contact strip. Keep the same camera through its four beats.
        int span=out.getWidth()-2*gap, n=STRIP.length, cell=(span-(n-1)*4)/n;
        Preview extra=new Preview(OREO,cell,tile,3,false);
        for(int i=0;i<n;i++) extra.stage(out,gap+i*(span-cell)/(n-1),footerTop,STRIP[i]);
        extra.label(out,gap,footerTop+tile,span,h-tile);
        ImageIO.write(out,"png",dir.resolve("gallery.png").toFile());
    }

    // A persistent palette prevents stationary color regions from shimmering.
    private static final class Palette {
        private final int[] histogram=new int[32768];
        private final byte[] indices=new byte[32768];
        private final int[] colors=new int[256];
        private final boolean solo;
        private IndexColorModel table;

        Palette(boolean solo) { this.solo=solo; }

        private int bucket(int rgb) {
            return ((rgb>>>9)&0x7c00)|((rgb>>>6)&0x3e0)|((rgb>>>3)&0x1f);
        }
        void sample(BufferedImage image) {
            for(int rgb:((DataBufferInt)image.getRaster().getDataBuffer()).getData()) histogram[bucket(rgb)]++;
        }
        private int rgb(int bin) {
            int r=(bin>>>10)*255/31, g=(bin>>>5&31)*255/31, b=(bin&31)*255/31;
            return (r<<16)|(g<<8)|b;
        }
        private int distance(int a,int b) {
            int x=(a>>16)-(b>>16),y=(a>>8&255)-(b>>8&255),z=(a&255)-(b&255);
            return x*x*2+y*y*3+z*z*2;
        }
        void build() {
            int[] nearest=new int[indices.length];
            Arrays.fill(nearest,Integer.MAX_VALUE);
            int best=bucket(INK);
            for(int i=0;i<256;i++) {
                int col=i==0?INK:i==1?0xffffff:
                    solo && i<98 ? blend(SLATE,CORNFLOWER,(i-2)*2) : rgb(best);
                colors[i]=col;
                double peak=-1;
                for(int j=0;j<indices.length;j++) {
                    int diff=distance(rgb(j),col);
                    if(diff<nearest[j]) { nearest[j]=diff; indices[j]=(byte)i; }
                    double gain=nearest[j]*sqrt(histogram[j]);
                    if(gain>peak) { peak=gain; best=j; }
                }
            }
            table=new IndexColorModel(8,256,colors,0,false,-1,DataBuffer.TYPE_BYTE);
        }
        BufferedImage indexed(BufferedImage frame) {
            BufferedImage out=new BufferedImage(frame.getWidth(),frame.getHeight(),BufferedImage.TYPE_BYTE_INDEXED,table);
            int[] src=((DataBufferInt)frame.getRaster().getDataBuffer()).getData();
            byte[] dst=((DataBufferByte)out.getRaster().getDataBuffer()).getData();
            for(int i=0;i<dst.length;i++) {
                int rgb=src[i];
                if(solo) {
                    // Preserve the blue stage ramp instead of banding it into a few bins.
                    int shade=2+(((rgb&255)-(SLATE&255))*128+75)/150;
                    if(shade>=2 && shade<98 && distance(rgb,colors[shade])<=16) {
                        dst[i]=(byte)shade;
                        continue;
                    }
                }
                dst[i]=indices[bucket(rgb)];
            }
            return out;
        }
    }

    private static void gif(Path dir,boolean solo) throws Exception {
        int[] ids=solo?new int[]{OREO}:REEL;
        int tile=solo?540:220, gap=solo?0:5, n=ids.length, columns=solo?1:5;
        int delay=solo?4:5;
        double scale=Scenes.DEFAULT_LENGTH/100.0;
        double duration=0;
        Preview[] shots=new Preview[n];
        for(int i=0;i<n;i++) {
            shots[i]=new Preview(ids[i],tile,solo?408:tile,2,true);
            duration=max(duration,scale*Scenes.SECONDS[ids[i]]);
        }
        int frames=(int)ceil(duration*100/delay), h=shots[0].height;
        BufferedImage rgb=canvas(columns*(tile+gap)+gap,(n/columns)*(h+gap)+gap);
        Palette palette=new Palette(solo);
        Path file=dir.resolve(solo?"oreo-burst.gif":"preview.gif");
        ImageWriter writer=ImageIO.getImageWritersByFormatName("gif").next();
        ImageWriteParam param=writer.getDefaultWriteParam();
        try(ImageOutputStream stream=ImageIO.createImageOutputStream(Files.newOutputStream(file))) {
            writer.setOutput(stream);
            writer.prepareWriteSequence(null);
            for(int pass=0;pass<2;pass++) {
                for(int frame=0;frame<frames;frame+=(pass==0?5:1)) {
                    for(int i=0;i<n;i++) {
                        double seconds=scale*Scenes.SECONDS[ids[i]];
                        double t=max(0,min(1,(frame*delay*.01-.5*(duration-seconds))/seconds));
                        shots[i].render(rgb,gap+(i%columns)*(tile+gap),gap+(i/columns)*(h+gap),t);
                    }
                    if(pass==0) { palette.sample(rgb); continue; }
                    BufferedImage image=palette.indexed(rgb);
                    IIOMetadata meta=writer.getDefaultImageMetadata(new ImageTypeSpecifier(image),param);
                    String name=meta.getNativeMetadataFormatName();
                    IIOMetadataNode root=(IIOMetadataNode)meta.getAsTree(name);
                    IIOMetadataNode control=(IIOMetadataNode)root.getElementsByTagName("GraphicControlExtension").item(0);
                    control.setAttribute("delayTime",Integer.toString(delay));
                    if(frame==0) {
                        IIOMetadataNode extensions=new IIOMetadataNode("ApplicationExtensions");
                        IIOMetadataNode loop=new IIOMetadataNode("ApplicationExtension");
                        loop.setAttribute("applicationID","NETSCAPE"); loop.setAttribute("authenticationCode","2.0");
                        loop.setUserObject(new byte[]{1,0,0}); extensions.appendChild(loop); root.appendChild(extensions);
                    }
                    meta.setFromTree(name,root);
                    writer.writeToSequence(new IIOImage(image,null,meta),param);
                }
                if(pass==0) palette.build();
            }
            writer.endWriteSequence();
        } finally { writer.dispose(); }
        System.out.printf("Preview reel %d frames, %,d bytes%n",frames,Files.size(file));
    }

    public static void main(String[] args) throws Exception {
        if(args.length!=1) throw new IllegalArgumentException("Usage: Preview <output directory>");
        Path output=Files.createDirectories(Path.of(args[0]));
        gallery(output);
        if(!Boolean.getBoolean("gallery.only")) {
            gif(output,true);
            if(Boolean.getBoolean("preview.reel")) gif(output,false);
        }
    }
}
