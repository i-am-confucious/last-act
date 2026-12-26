package dev.lastact;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Original wide-arm Java skins. Run with Java 21 from the project directory. */
public final class OreoSuitArt {
    private static final Path OUT=Path.of("src/main/resources/assets/lastact/textures/entity");
    // Cocoa, toasted edges, vanilla, milk, cheek, accent gradient.
    private static final String KEY="0123456789wpabcdefgh";
    private static final int[] INK={0x0d0b18,0x211420,0x332027,0x4e2e2c,0x6b3e37,
            0x975b44,0xbc7a51,0xe2a361,0xf9d3a7,0xffedd5,0xfffffa,0xff9387};
    private static final int[][] COLORS={
            {0x07112c,0x0a2250,0x0c398d,0x005bd4,0x0785ff,0x25baff,0x6fdeff,0xc0f7ff},
            {0x1d0a22,0x420f2d,0x761032,0xad0e2c,0xf71b34,0xff5246,0xff947d,0xffd5c3},
            {0x0c2119,0x0b362a,0x085033,0x127737,0x1ba84a,0x45dd56,0x8dff84,0xd1ffba},
            {0x080d2a,0x101858,0x1828a2,0x263edb,0x3b57ff,0x617fff,0x9bbfff,0xe1fcff},
            {0x001429,0x032d42,0x00475a,0x006c75,0x00a2a4,0x20dace,0x66fff1,0xcefff6},
            {0x281320,0x492419,0x78400a,0xa96400,0xd99802,0xffce0d,0xffea6c,0xfff7c2},
            {0x210e34,0x391350,0x641082,0x9326cb,0xc44cff,0xe385ff,0xf9aaff,0xffd8ff},
            {0x212539,0x3f465f,0x677899,0x9fafcb,0xcdd9f2,0xeef3ff,0xf7faff,0xffffff},
            {0x060710,0x0c0e16,0x151928,0x252f43,0x3d495e,0x586782,0x9aadc8,0xddefff}
    };

    // Origins of each independent UV island, followed by cuboid dimensions.
    enum Part {
        HEAD(0,0,32,0,8,8,8), BODY(16,16,16,32,8,12,4),
        RIGHT_ARM(40,16,40,32,4,12,4), LEFT_ARM(32,48,48,48,4,12,4),
        RIGHT_LEG(0,16,0,32,4,12,4), LEFT_LEG(16,48,0,48,4,12,4);
        final int x,y,ox,oy,w,h,d;
        Part(int x,int y,int ox,int oy,int w,int h,int d){
            this.x=x;this.y=y;this.ox=ox;this.oy=oy;this.w=w;this.h=h;this.d=d;
        }
    }
    enum Face { FRONT, BACK, RIGHT, LEFT, TOP, BOTTOM }

    private final BufferedImage img=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
    private final boolean[] occupied=new boolean[4096];
    private final int[] palette;
    private int opaque,detail;

    private OreoSuitArt(int color){
        palette=COLORS[color];
        head();
        body();
        limbs(false);
        limbs(true);
        // All six cuboids have 1632 texels each layer in the classic layout.
        if(opaque!=1632 || detail==0)throw new AssertionError(opaque+" opaque, "+detail+" raised");
    }

    private int rgb(char ch) {
        int k=KEY.indexOf(ch);
        if(k<0)throw new AssertionError("Unknown swatch "+ch);
        return 0xff000000 | (k<INK.length?INK[k]:palette[k-INK.length]);
    }

    // A '#' lifts the underlying pixel onto the jacket, hat, sleeve or trouser.
    // A separate colour makes the overlay a raised highlight or embroidered edge.
    private void patch(Part p,Face face,boolean flip,String design,String raised) {
        int u=switch(face) {
            case FRONT,TOP->p.d;
            case RIGHT->0;
            case LEFT,BOTTOM->p.d+p.w;
            case BACK->2*p.d+p.w;
        };
        int v=face==Face.TOP || face==Face.BOTTOM?0:p.d;
        int w=face==Face.RIGHT||face==Face.LEFT?p.d:p.w;
        int h=v==0?p.d:p.h;
        String[] art=design.split(" "), trim=raised.split(" ");
        if(art.length!=h || trim.length!=h)throw new AssertionError(p+" "+face+" height");
        for(int j=0;j<h;j++) {
            if(art[j].length()!=w || trim[j].length()!=w)throw new AssertionError(p+" "+face+" row "+j);
            for(int i=0;i<w;i++) {
                int k=flip?w-i-1:i;
                int c=rgb(art[j].charAt(k));
                char hi=trim[j].charAt(k);
                plot(p.x+u+i,p.y+v+j,c);
                plot(p.ox+u+i,p.oy+v+j,hi=='.'?0:hi=='#'?c:rgb(hi));
                opaque++;
                if(hi!='.')detail++;
            }
        }
    }

    private void plot(int x,int y,int c){
        int i=y*64+x;
        if(x<0||y<0||x>=64||y>=64||occupied[i])throw new AssertionError("Overlap at "+x+","+y);
        img.setRGB(x,y,c);
        occupied[i]=true;
    }

    private void head(){
        Part h=Part.HEAD;
        patch(h,Face.FRONT,false,
                "45543454 32289823 21022012 0wh00wh0 0ge00ge0 p090090p 12099021 14322341",
                "##999w## ..w##... ..8..... ........ ........ ........ ........ ........");
        String side="434da454 321ec123 123dd321 8dbggbd8 9edwwed9 8dbggbd8 321bc123 14233241";
        String cup="###hf### ...ge... ..cddc.. .e1gh1e. .f9ww9f. .d1fe1d. ..bccb.. ........";
        patch(h,Face.RIGHT,false,side,cup);
        patch(h,Face.LEFT,true,side,cup);
        patch(h,Face.BACK,false,
                "34545453 22333232 34234234 88888888 9ww9ww99 89998998 23243232 14322341",
                "######## 4...5... .#.#..#. ........ ........ ........ ........ ........");
        patch(h,Face.TOP,false,
                "24545442 43422354 53155134 cdeffedc deghhged 43155134 53422345 45543454",
                "######## ######## ######## ######## ######## ######## ######## ##999w##");
        patch(h,Face.BOTTOM,false,
                "14233241 23111132 31211213 42100124 42100124 31211213 23111132 14233241",
                "........ ........ ........ ........ ........ ........ ........ ........");
    }

    private void body(){
        Part b=Part.BODY;
        patch(b,Face.FRONT,false,
                "cd8998dc deh99hed e9effe9e e8d33d8e d135431d c342324c b9wwww9b c243342c d122221d cdeccedc 89wwww98 bcbcbbcb",
                ".######. .#wwww#. .w....w. .7....7. ..####.. .######. .######. .######. ..####.. .##..##. ######## ........");
        patch(b,Face.BACK,false,
                "deghhged cddeeddc cd1331dc d154351d 14399341 23911932 13911931 14388341 c142241c dd1221dd 899ww998 bcbccbcb",
                ".######. ..####.. ..####.. .######. ######## ######## ######## ######## .######. ..####.. ######## ........");
        for(Face f:new Face[]{Face.LEFT,Face.RIGHT})patch(b,f,f==Face.LEFT,
                "cddc cbbc cbbc bbbb abbb abcb abcb bbbc bccd cddc 8898 bbcb",
                ".... .... .... .... .... .... .... .... .... ..## #### ....");
        patch(b,Face.TOP,false,"deghhged eabbbbae eabbbbae cd8998dc",".######. ........ ........ .######.");
        patch(b,Face.BOTTOM,false,"bbbcbbcb baaaaaab baaaaaab bbcbcbbb","........ ........ ........ ........");
    }

    private void limbs(boolean left) {
        Face outside=left?Face.LEFT:Face.RIGHT, inside=left?Face.RIGHT:Face.LEFT;
        Part a=left?Part.LEFT_ARM:Part.RIGHT_ARM;
        patch(a,Face.FRONT,left,
                "gfed feed eedc 89w9 e89d eddd dccd bcde 4532 9ww9 4321 2112",
                "#### ##.. #... #### .##. .... ...# .### #### #### #### ....");
        patch(a,Face.BACK,!left,
                "fedc ecdc edcc 8ww9 dd8c eecc dcdc dccb 4532 9ww9 4321 2112",
                "#### ##.. #... #### ..#. .... .... .##. #### #### #### ....");
        patch(a,outside,left,
                "effg efge dedf 9ww8 89ed eedd eddc bbcd 3454 99ww 2342 1211",
                "#### .### ...# #### ##.. .... .... ..## #### #### #### ....");
        patch(a,inside,left,
                "cabc cbbc babb 8998 bbbc bcbc bbbb bbcb 2323 8989 1222 1111",
                "#### .... .... #### .... .... .... .... #### #### #### ....");
        patch(a,Face.TOP,left,"fedc ghfe ggfe gfed","#### #### #### ####");
        patch(a,Face.BOTTOM,left,"2121 1411 1322 2112",".... .... .... ....");

        Part l=left?Part.LEFT_LEG:Part.RIGHT_LEG;
        patch(l,Face.FRONT,left,
                "abca bccb cbaa caba 2231 4322 2211 cdcb dfed 9898 9ww9 2122",
                ".... .... #... #... .### .### .... .... #### #### #### ####");
        patch(l,Face.BACK,!left,
                "abca bbbb cabb ccab bbcc baab bbba ccbb cedd 3321 8998 2221",
                ".... .... #... #... ##.. .... .... .... #### #### #### ####");
        patch(l,outside,left,
                "bcbb cddb eefd e99d d98d eedc dcbb dedc eddc 3322 ww99 2321",
                ".... .... #### #### #### #### .... .... #### #### #### ####");
        patch(l,inside,left,
                "aaaa abba abaa abab bbba baba baab bccb cddc 3222 9988 2211",
                ".... .... .... .... .... .... .... .... #### #### #### ####");
        patch(l,Face.TOP,left,"abba bccb baab abba",".... .... .... ....");
        patch(l,Face.BOTTOM,left,"2221 1431 1321 2122","#### #### #### ####");
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(OUT);
        for(int i=0;i<COLORS.length;i++) {
            OreoSuitArt suit=new OreoSuitArt(i);
            Path file=OUT.resolve("oreo_suit"+(i==0?"":"_"+i)+".png");
            ImageIO.write(suit.img,"png",file.toFile());
            System.out.println(file+" "+suit.opaque+" base, "+suit.detail+" overlay");
        }
    }
}
