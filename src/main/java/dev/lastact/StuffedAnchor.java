package dev.lastact;

/** Dark cocoa wafers separated by a growing layer of vanilla filling. */
final class StuffedAnchor {
    private static final int[] COLORS={
        0xff100e18,0xff1d151e,0xff2b1d24,0xff3c2729,
        0xff503231,0xff68433a,0xff885948,0xffac7556,
        0xff99664a,0xffbc885e,0xffd9ab75,0xffedcb97,
        0xfff7deaf,0xffffedc9,0xfffff6e2,0xfffffffb
    };
    private static final String[] STAMP={
        "3446556556556443",
        "4612112112112164",
        "4126540110456214",
        "6252105665012526",
        "5130164114610315",
        "410541acce145014",
        "520614e11e416025",
        "511401d00d104115",
        "511401d00d104115",
        "420413c11c314024",
        "3104319bbc134013",
        "4120153003510214",
        "5242103443012425",
        "3124430110344213",
        "3412112112112143",
        "2334344334434332"
    };
    private static final String[] WALL={
        "5564655655656465",
        "3213321332133213",
        "4612461246124612",
        "2431243124312431",
        "0231023102310231",
        "5444545454454454",
        "2313223112313132",
        "1000100010001000",
        "0111011101110111",
        "3332343333432333",
        "2423323432332423",
        "0111011101110111",
        "3451345134513451",
        "2312231223122312",
        "5434433443453443",
        "2121211221121212"
    };
    private static final int[][] TILES=new int[8][256];
    static {
        for(int y=0;y<16;y++)for(int x=0;x<16;x++){
            int p=y*16+x;
            int lid=Character.digit(STAMP[y].charAt(x),16);
            TILES[5][p]=COLORS[lid<8?lid:lid-7];
            TILES[6][p]=COLORS[lid];
            TILES[7][p]=COLORS[Math.max(0,(lid<8?lid:lid-7)-1)];
            for(int n=0;n<=4;n++)TILES[n][p]=COLORS[side(x,y,n)];
        }
    }

    private static int side(int x,int y,int charge) {
        int wafer=Character.digit(WALL[y].charAt(x),16);
        if(charge==0)return wafer;
        int top=8-charge, bottom=7+charge;
        int flute=x&3;
        // Four scallops grow out of the lower edge, one per glowstone.
        boolean piped=(x/4)<charge && (flute==1||flute==2);
        if(y==bottom+1 && piped)return flute==1?13:11;
        if(charge==4){
            // At full charge the soft center has squeezed over both ridges.
            if(y==top-1 && (x==2||x==3||x==10||x==11||x==12))return x==2||x==10?12:11;
            if(y==bottom+2 && (x==5||x==14))return 12;
            if(y==bottom+1 && (x==4||x==7||x==12||x==15))return 10;
        }
        if(y<top || y>bottom)return wafer;
        if(y==top)return (flute==0?10:11)+(charge==1?1:0);
        if(y==bottom)return piped?14:(flute==0?11:12);
        if(y==top+1)return flute==0?12:(x%5==1?14:13);
        if(y==bottom-1)return flute==3?13:14;
        // Broad vanilla highlights with soft ridges, legible at block scale.
        if(charge==4 && ((x+y*3)%11==3 || (x==2&&y==7)))return 15;
        return flute==0?13:flute==1?14:15;
    }
    static int[] pixels(String face) {
        return TILES[switch(face) {
            case "side0"->0; case "side1"->1; case "side2"->2;
            case "side3"->3; case "side4"->4;
            case "top_off"->5; case "top"->6; case "bottom"->7;
            default -> throw new IllegalArgumentException(face);
        }];
    }
}
