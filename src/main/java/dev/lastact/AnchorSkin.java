package dev.lastact;

import java.util.Locale;

/** Original 16px tile designs. 0–7 are the shell, 8–b are inlays, c–f light up with charge. */
enum AnchorSkin {
    ORIGINAL("Original"),
    BLACK_ICE("Black Ice",
        "090f1d 10192a 17253a 21354b 2d4960 436681 6289a1 91b1c6 193454 245576 397ca1 68b5da 27638f 48aadc 94e1f1 e7fcff",
        """
        2444555665554442
        4653101221013564
        4530123443210354
        2302356776532032
        0123621001263210
        1012012222102101
        2122200110022212
        1202351001532021
        2321245665421232
        3452003443002543
        2543100000013452
        1223333443333221
        """,
        """
        2455664444665542
        4633210aa0123364
        5311002bb2001135
        53100cdeedc00135
        4200cdeffedc0024
        610cdedfdfedc016
        40cdeddfdddedc04
        abdeeddfddddedba
        abdddddeccccddba
        40cddcceccdddc04
        610cdcceddddc016
        4200cddedddc0024
        53100cddddc00135
        5311002bb2001135
        4633210aa0123364
        2455664444665542
        """),
    VERDIGRIS("Verdigris",
        "101d21 18282a 203b3a 2c514b 39685e 538578 76a393 9cb6a3 633e30 93583b bb7951 e3ab72 2c7f74 53b49e 93e2c2 e5f9d7",
        """
        89aa99aa99a9aa98
        9b854434455448b9
        a81655544556518a
        9544238998323449
        843318abba813438
        8211111881111128
        9311111881111139
        9432189aa9812339
        9444338998332549
        a81543344345418a
        9b843444334448b9
        8998889998889898
        """,
        """
        89a9988a98899a98
        9b85443b935448b9
        a816431fb134618a
        954418afa8815449
        85318cafa9c81358
        8438cdafaadc8348
        8319ddafaacc9138
        abfffffffaaaaaba
        998aaaafeeda8899
        8319ccaeeedd9138
        8438cdaeeddc8348
        85318caeedc81358
        954418aea8915449
        a816431eb134618a
        9b85443a935448b9
        89a9988a98899a98
        """),
    KINTSUGI("Kintsugi",
        "0a0a13 11101d 191622 201d2e 2c273a 40374c 534561 665a71 755239 a07341 c29352 e6bb77 975827 d48c39 f3c66d fff0b4",
        """
        4554455433449543
        533322212228b224
        4218333113aa1223
        323a82323a122343
        3122aa328a213232
        211119a921111122
        3211891111111a22
        421a9223211439a4
        32a111322319a328
        4b32211221a82332
        a332233232a23432
        2111111111911111
        """,
        """
        44544322334a3442
        3433843453ba2343
        3232a22008a13224
        22980accfa110234
        452aaabffdc00123
        4320cdcefdcc8132
        330ccdcfedccb934
        220deeffffedcc92
        210cdefeffdcc013
        330ccdeefddc0012
        2210ccdfea901222
        3a2100aeccaa9823
        489a19acc0012a23
        4239ab0111321393
        3233a2322312238a
        2432923344343429
        """),
    SAKURA("Sakura",
        "140e1d 241723 342233 483044 5a4052 745061 8e6475 a37d88 784358 a65d74 ca8291 e7a6ae a74868 d57591 f7afc0 ffe1d6",
        """
        3544545445544453
        4311111221111134
        321a124334231823
        31aba12222219a93
        421a123453421923
        3211110110111123
        3219231101122823
        219ba92444229a32
        291a844321419aa4
        32112322328932a3
        4322221139221113
        2334433443344332
        """,
        """
        3345443443445433
        4924221302224294
        3210100dd0010123
        54010ceffec01045
        42000cdeedc00024
        42ced0cddc0dec24
        31deec0ee0ceed13
        30ceeedffdeeec03
        300ccceffedcc003
        3100cdeccedc0013
        420cdee00eedc024
        420deec00ceed024
        540cdc0110cdc045
        3210001331000123
        4924222002224294
        3345443443445433
        """),
    MOONSTONE("Moonstone",
        "141627 26293f 454660 70758b 9b9eac c2c3c9 e3dfd6 faf6e8 4c4668 746597 9881b2 c9add4 6d5aa4 9b80d1 ccaff9 f6e4ff",
        """
        5667677656677765
        6555466556654556
        5347566776657435
        4319a466664a9134
        534219abba912435
        6521111881111256
        5521111881111255
        4523199aa9913254
        4319954664599134
        5245455555545425
        6543356776533456
        3444544444454443
        """,
        """
        4566554774556654
        6744421991244476
        5443110880113445
        65320cddd0012356
        5320deef00100235
        421ceef01d100124
        410eef001dfd0014
        781eef0001d10018
        781eefd000100018
        410deefd0000c014
        421ceeefdddec124
        5320cdeeeedc0235
        653201cddc102356
        5443110880113445
        6744421991244476
        4566554774556654
        """),
    COOKIES("Cookies & Cream",
        "100f15 1a161c 261e21 342829 45302d 5b4036 775948 917056 907c68 bfa98e dac6a7 f0e4c5 a77953 d7ab72 f5d797 fff4d5",
        """
        4554555454554554
        3232322332232323
        4234423443244324
        2111111111111112
        9aababbaaaabbba9
        8a990000000099a8
        89aa11111111aa98
        9abbbbaaaaabab99
        2111111111111112
        4234423443244324
        3232322332232323
        1222122222212221
        """,
        """
        1212344554432121
        2134512112154312
        1342156556512431
        2425612552165242
        3516143dd3416153
        415145d66d541514
        42523d5ee5d32524
        5155d6effe6d5515
        5155d6effe6d5515
        42523d5ee5d32524
        415145d66d541514
        3516143dd3416153
        2425612552165242
        1342156556512431
        2134512112154312
        1212344554432121
        """),
    STUFFED("Oreo filling");

    final String title;
    final String key;
    private final int[][] tiles=new int[8][];

    AnchorSkin(String title){
        this.title=title;
        this.key=name().toLowerCase(Locale.ROOT);
    }
    AnchorSkin(String title,String colors,String wall,String lid){
        this(title);
        int[] palette=java.util.Arrays.stream(colors.split(" ")).mapToInt(hex->0xff000000|Integer.parseInt(hex,16)).toArray();
        String[] rows=wall.strip().split("\n"),top=lid.strip().split("\n");
        if(rows.length!=12 || top.length!=16)throw new IllegalArgumentException(title);
        for(int charge=0;charge<=4;charge++){
            int[] pixels=tiles[charge]=new int[256];
            for(int y=0;y<16;y++){
                if(y>=6 && y<=9)continue;
                paintRow(pixels,y,rows[y<6?y:y-4],palette,true);
            }
            for(int y=6;y<=9;y++)paintRow(pixels,y,y==6 || y==9?"2100000000000012":"3100000000000013",palette,true);
            for(int slot=0;slot<4;slot++){
                int left=2+slot*3+(slot>=2?1:0);
                for(int x=left;x<left+2;x++){
                    pixels[7*16+x]=palette[slot<charge?15:3];
                    pixels[8*16+x]=palette[slot<charge?14:2];
                }
            }
        }
        for(int n=5;n<8;n++){
            int[] pixels=tiles[n]=new int[256];
            for(int y=0;y<16;y++)paintRow(pixels,y,n==7?rows[Math.min(Math.min(y,15-y),5)]:top[y],palette,n==6);
        }
    }
    private static void paintRow(int[] out,int y,String row,int[] palette,boolean charged){
        if(row.length()!=16)throw new IllegalArgumentException(row);
        for(int x=0;x<16;x++){
            int i=Character.digit(row.charAt(x),16);
            if(!charged && i>=12)i=(i-12);
            out[16*y+x]=palette[i];
        }
    }
    int[] pixels(String face){
        if(this==STUFFED)return StuffedAnchor.pixels(face);
        return tiles[switch(face){
            case "side0"->0; case "side1"->1; case "side2"->2; case "side3"->3; case "side4"->4;
            case "top_off"->5; case "top"->6; case "bottom"->7;
            default->throw new IllegalArgumentException(face);
        }];
    }
    static AnchorSkin parse(String key){
        for(var skin:values())if(skin!=STUFFED && skin.key.equals(key))return skin;
        return ORIGINAL;
    }
}
