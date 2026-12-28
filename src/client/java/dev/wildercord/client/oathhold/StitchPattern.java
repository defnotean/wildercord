package dev.wildercord.client.oathhold;

import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.FourPillows;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** Two embroidered faces for every square. Rows run from the top of
 * the picture to the bottom. Coalesce adjacent stitches as we read
 * the pattern so no parsing is needed while a fire is on screen. */
record StitchPattern(String title,List<Row> rows) {
    record Row(int from,int to,int z,int rgb){}
    private static final StitchPattern[][] CLOTH=new StitchPattern[48][2];
    static StitchPattern of(Keepsake k,boolean back){return CLOTH[k.slot][back?1:0];}
    private static void pair(Keepsake k,int wool,String face,int silk,String reverse){
        var a=FourPillows.find(k);
        CLOTH[k.slot][0]=weave(a.first(),wool,face);
        CLOTH[k.slot][1]=weave(a.second(),silk,reverse);
    }
    private static StitchPattern weave(String title,int c,String yarn){
        if(yarn.length()!=89)throw new IllegalArgumentException(title);
        var work=new ArrayList<Row>();
        for(int z=0;z<9;z++){
            for(int x=0;x<9;){
                int first=x;
                char k=yarn.charAt(z*10+x++);
                while(x<9 && k==yarn.charAt(z*10+x))x++;
                if(k=='.')continue;
                work.add(new Row(first,x,z,switch(k){
                    case '+'->c;
                    case '*'->brighten(c,123);
                    case 's'->tone(c,163);
                    case '#'->0x18122c;
                    case 'g'->0xffbe3c;
                    case 'W'->0xfff5d8;
                    case 'l'->0x7bbf37;
                    case 'r'->0xe32f4a;
                    default->throw new IllegalArgumentException(title+" "+k);
                }));
            }
        }
        return new StitchPattern(title,List.copyOf(work));
    }

    static final StitchPattern FOX=weave("FOX",0xeb5c1b,
        "+.......+/++.....++/+g+...+g+/+g+++++g+/+*#*+*#*+/WW++g++WW/.WW+#+WW./..WW#WW../...WWW...");
    static final StitchPattern SUN=weave("SUN",0xeca527,
        "....g..../.g..*..g./..*+++*../..++r++../g*+rgr+*g/..++r++../..*+++*../.g..*..g./....g....");
    static final StitchPattern KITE=weave("KITE",0x83dfff,
        "....W..../...*+*.../..*++*g../.g*+++sg./..g++sg../...gsg.../....g.r../.....gg../....r....");
    static final StitchPattern STAR=weave("STAR",0xcf9225,
        "....*..../...g.g.../..+...+../.g..*..g./*..*g*..*/.g..*..g./..+...+../...g.g.../....*....");
    static{
        pair(Keepsake.TORC,
            0x76d54e,"...*+..../..*.+..../..+..+.../.+..*++../+..*+..+./+..+g..+./s+..++.+./.s++..++./...s++s..",
            0xffc526,"....*..../...***.../.*.+++.*./**++g++**/.++g#g++./..s+g+s../.+*.s.*+./.++...++./....l....");
        pair(Keepsake.LANTERN,
            0xf4a02d,".+..+..../.s..+.++./.+.s..+*./.*++..++./.+g+..+s./.+s.s++g./...+++++./....sggs./.....s.s.",
            0xc6deff,".....W.../..*....+./....W..../.+....W../....*..../..W.*.+../.+*W*W*../+W*++*W*+/ss+++s++s");
        pair(Keepsake.SPOOL,
            0xf24a3e,"...+...W./..+...W../...+....W/..+...W../...+....W/..+...W../...+...W./..*..WW../...**....",
            0xf09955,"...*...../.*.+.*.../.+.+.+.*./.+.+.+.+./.+*+++*+./..++g++s*/..+++++*s/...++++s./...sggs..");
        pair(Keepsake.ANTLERS,
            0x9c788a,".s..+.W../.s..++.../.+...s..+/.+*..s++./..+++..../...s+.*../..+s++.../.+..s..../....s....",
            0xfcc21e,"....s.ll./....sll../...*+s.../...*++.../..*+++s../.*+*+++s./.*+++++s./.+++++ss./..sssss..");
        pair(Keepsake.FLUTE,
            0x2fa7ee,"....W..../...W*W.../...**+.../..W+*s*../..*++ss../.*++s+s*./.*+s.s+s./*+s.s.+ss/ss......s",
            0x9ffcf4,".....**../.......*./..++++.+./.....+++./++*******/......+../.*****+../...+..+../....++...");
        pair(Keepsake.COLLAR,
            0xdf894a,"..**.**../*.++.++.*/+.ss.ss.+/s..++...s/...++s.../..++++s../.*+++++s./.**+s++s./..ss.ss..",
            0xafceec,".*******./*+++++++*/*+.....+s/*+.ss..+s/*+.+++++s/*+.....+s/*+.....+s/.++++++s./..sssss..");
        pair(Keepsake.BELL,
            0xd78a27,"....*..../....+..../....+..../.*..+..../..+.+*++./..+++++s./...*++ss./...+++ss./...gs+gg.",
            0x4385fc,"*.......*/.*..W..*./.+..*..+./..*.*.*../..+.*.+../..s.W.s../...*.*.../...+.+.../....W....");
        pair(Keepsake.KEY,
            0xf2aa4b,"......***/.....+..*/.....s..+/....gs.../.*+.+s.../.*+++++*./.+gs+ss+./..s..+s../.....g...",
            0xed659e,"..****.../.*+..+*../.*....+../.+....+../..+..+s../..s++s.../..s++*.../.+s..+*../.*....+s.");
        pair(Keepsake.SKIFF,
            0xefe5c6,"....+..../...*+s.../..**+ss../.***+sss./***++..../....+..../ggggggggg/.r+rrr+r./..ssss...",
            0xffa77d,"..*..*.../.*....*../*.+..+.*./.+*..+*../.++..++../.s...+s../..+..s.../.*+..+*../.ss..ss..");
        pair(Keepsake.DIVIDER,
            0xf4a526,".*......./.+****.../..sss+.../.....+.../...g++.../...+...../...+****./....sss+./.......g.",
            0x85cea4,"...*..*../....W..../..+ggg.../..ssss.../g.****.++/.++++++.+/..+g+g+s+/..+sss+../...sss...");
        pair(Keepsake.FORKS,
            0xb79064,".*.....*./.+++++++./.*.....+./.*.gggg+./.*.....+./.+++++++./.*.....+./.*ggggg+./.s.....s.",
            0xe9a13b,"..*...*../.*+s.*+s./..s...s../........./....#..../........./..*...*../.*+s.*+s./..s...s..");
        pair(Keepsake.BELLOWS,
            0xd49bd6,"*......../**++...../.*W++s.../.++gr+s../..+rr++s./..+ss++s./.*+g+ss+./.++rss..+/..ss.....",
            0xd2e3fe,".ggggggg./..g...g../..g...g../.*W*.*W*./.**+.*++./.+ss.+ss./..s...s../........./.........");
        pair(Keepsake.LEDGER,
            0x9477d4,"........*/.....**+./....*++.g/...*++sg./...++s.../..++s..../.+s...g../*s.....+./.+++++...",
            0x629df6,".W..W..W./.+..+..+./........./...W.W.../...+.+.../........./..W...W../.++..++../..s...s..");
        pair(Keepsake.CUP,
            0xf6a56d,"..****.../.*....*../.*.**..*./.+*..+.+./.+.**+.+./.+.+.+.+./.s.+.s.+./..s...s../...sss...",
            0xe04635,"..+.+.+../..s+s+s../..*+++s../.++++++s./.+#gg##s./.+#*+g#s./.+#ggg#s./.+++++ss./..s...s..");
        pair(Keepsake.QUILL,
            0x54c85c,".*.l..*../.*+++++../.*....+l./.*+++++../.*....+../l*+++++../.*....+../.*+++++../.s....s..",
            0xe16045,"....g..../...*++.../..*++s+../.*++++s+./+++s+ss++/..W.g.W../..W...W../.*WW*.*WW/++...++..");
        pair(Keepsake.RODS,
            0xf4eddc,".*..*..*./.+..+..+./.s*.+.*s./..++g++../....s..../....*..../....+..../....g..../....s....",
            0xe0af6a,"....g..../..*+++*../..*+++s../..rgrrr../.*+++++s./***++++++/.ss+++ss./...sss.../.........");
        pair(Keepsake.ECLIPSE,
            0xfeb048,"....g..../...s*s.../....s..../....*..../....+..../.*..+..../.*..+..../..++...../...s.....",
            0x968bc0,"..*..W.../.+++..W../..s..+++./..+...s../.+++..+../.s+s.+++./..s..s+s./.s.s..s../s...ss.s.");
        pair(Keepsake.CANTEEN,
            0x88e348,"......l*./...l.**l./.*l.lll../.**.+..../..l++..../....+..../....+..../..++s++../.sssssss.",
            0x3daafd,"....*..../...**+.../...*++.../..W++++../.*W+++++./.*++++ss./.++++sss./..ssssg../....sg...");
        pair(Keepsake.GAUNTLET,
            0x638eb5,"...sss.../..*...+../.*.ggg.+./..sssss.g/..***++s+/.*W+++s+./.*++++ss./.++++ss../..sssss..",
            0xa5becd,"..***..../.*...+.../*..***s../+.*..++s./.s+ss...s/..s+....+/...+...+./....+++../.........");
        pair(Keepsake.MASK,
            0x955846,"..ggg..../..sss..../..*++..../..*++..../..s+s..../..*+*++../..*++ss+./..+++++s./..ss.sss.",
            0xbe4b90,"...***.../...+g+.../..*++s+../..*++s+../..*++s+../.*s++s+s./.*s++s+s./*g+gg+gg+/ss+ss+sss");
        pair(Keepsake.SHIELD,
            0xdb5648,"....g..../..+++++../.+.....+./g.**.**.g/..*+.*+../.W..g..W./.+..*..+./..+.*.+../...+g+...",
            0xebb16b,".*......*/+.......+/+.+W+...+/+.WW+++++/+ggggggg+/s+++++++s/.sss.sss./..s...s../.ss...ss.");
        pair(Keepsake.HORN,
            0x9fe0ff,"....*..../...*W+.../...*W+.../..++W++../**WWWWW++/..s+Wss../...+*+.../...+*s.../....s....",
            0xb6deff,"...WW*.../.*W.+.W+./W....+..*/........./..WWW*.../W+....W+./...*.+..W/.WW...W../W..+..sWW");
        pair(Keepsake.PAW,
            0xc87739,".g.*.*.g./.*.+.+.*./+s.s.s.s+/s..**+..s/..++++s../.*+s++ss./.+s+ss+s./.s++++ss./..sssss..",
            0x37b873,"....*..../...**s.../..**++s../...*+s.../..*+++s../.*++s++s./..**+ss../*++ss+sss/...ggg...");
        pair(Keepsake.WHORL,
            0xec9951,"...***.../..*ggg+../.*+...s+./.+..W..+./.+.W...+./.+....gs./.*.....s./*+g++++ss/g..sgsss.",
            0xc265ca,"..****.../.*+ss++../.*+..++../.++..ss../..++++s../.....+s../....+s.../..++s..../..ss.....");
        pair(Keepsake.PORCELAIN,
            0xfab986,"...*..*../..+..*.../...+..+../........./WgggggggW/.+l+l+ls./..s+++s../...sss.../..ggggg..",
            0xffddab,"....**+../..**s..../.*+s...../.*+.....W/.*+....../..*+s..../...**+..*/....+sss./.........");
        pair(Keepsake.MITT,
            0xda7b39,"........./..*****../.*+s+*++./*+*+s+*++/*++*+++s+/*++s++s++/s++++++ss/.sssssss./.........",
            0x85cfe8,"**.+++.**/*.gW*Wg.*/+.g*+*g.+/++ggggg++/+.g+++g.+/+.g+s+g.+/+.gsssg.+/s.sssss.s/ggggggggg");
        pair(Keepsake.FAN,
            0xfd9894,"...*++.../..*+++s../..*rsr+s./..*rrs+s./..*rr+ss./..*r+ss../..*+s..../...++..../....s....",
            0xe0495f,"...ggg.../.*+.g.+*./+.**g**.+/gg.*g*.gg/.+grgrg+./..s+g+s../...sgs.../....g..../....s....");
        pair(Keepsake.CRESCENT,
            0x9d82db,"..g***g../.*+++++*./g++sss++g/*+ss##ss*/*+s####s*/+ss###ss+/g+s###s+g/.ss+++ss./..gs+sg..",
            0xcf985f,".+.+...../s.+.s..../.*+....../.*+s...../.....+.+./....s.+.s/.....**+./.....s+s./.........");
        pair(Keepsake.BOOT,
            0xf02945,"ggggggggg/*++s+s+++/*++s.s+++/*+s...s++/*s.....s+/gg.....gg/*+....+s+/*+s..++++/*+++.+s+s",
            0xb1e5ff,".......WW/......W.+/.....W.+s/....W++../...W+r.../..*+..r../.*+...rr./*+....r.s/+....rr..");
        pair(Keepsake.EMBER,
            0xf26038,"......g*./....*r*s./...*rrss./...rrgs../..*rgsss./.*rrs.s../.rgss..../.gs....../g........",
            0xbf6935,"........./....*..../..*..*.../..WW.WW../******+++/s+++ss++s/.+s+++s+./..sssss../.........");
        pair(Keepsake.RIME,
            0x82e5ff,"....W..../....+..../...*W+.../...+W*.../..+...+../.*+..W++./.++..*+s./..s++ss../...sss...",
            0x81addf,".....**../....*W#+g/....***../..++*W*../.*++ss*../++s*WW+../.s..s..../...gg..../.........");
        pair(Keepsake.THUNDER,
            0xbe5036,"...ggg.../..gWWWg../.gWW+WWg./.gWWWWWg./.ggggggg./.+rr+rr+./.+grgrg+./.sssgsss./...sss...",
            0xd5e9f2,"........./..*W*..../.*WWW*.../.*WW**+../.*+++ss../..sssss../....ss.../........./.........");
        pair(Keepsake.GALE,
            0x20b0c4,".......**/....**+++/.***++++s/*+s+++ss./+ss.....*/.ss..**+./..+++ss../.s*s...../s.s......",
            0xb77052,".g..g..g./.+..+..+./.+..+..+./.s..s..s./*********/s++s++s++/.g..g..g./.s..s..s./.........");
        pair(Keepsake.STONE,
            0xbfa28d,".*******./.+s++s+s./.+ssgsss./.+s...+s./.*+...*+./.+s...+s./.ss...ss./*++*.*++*/ssss.ssss",
            0x9d6039,"....+..../..s+++*../..+*+++s./..+***+s./...s++s../....+s.../...ss..../...ss..../.........");
        pair(Keepsake.VERDANT,
            0x4dc365,".....**+./....*l*++/....l++s+/....+lls./...*+..../..*+...../.*+....../.+s....../s........",
            0x70c431,"..ll**.../.l++.+l../...l..+../...*+.+../...l..+../......+../....lls../...l++s../..+ssss..");
        pair(Keepsake.HOLLOW,
            0xc67733,"..*****../.*ggggg+./.*.....s./.*..g..s./.+gggggs./.+.....s./.+.....s./.++++++s./..sssss..",
            0xf1ae8a,"...**..../.+.**.**./.+.++.*+./s......../..****+../.+***++s./.s++++s../..ssss.../.........");
        pair(Keepsake.STARLIT,
            0xf5be26,"....W..../...***.../...*g*.../++++*++++/.++g*g++./..+*g*+../..+*.*+../.+*...*+./.+.....+.",
            0xf7575c,"....g..+./...*+*.+./..*rrr++./.*rrsrrr./++WWWWW++/..Wg*+W../..Wg#+W../..Wgs+W../.sssssss.");
        pair(Keepsake.HOURGLASS,
            0xe88241,".*****.../.*+*+*+../.+g+g+++./.+s*s*s+./.s++++*+./..+sr++s./..g+++g../..sssss../..rgrgr..",
            0xd69246,".*******./.*+++g+*./.*W..++s./.*W..s+s./.*...g+s./.*...s+s./.*...+ss./.sssss+s./.....s+..");
        pair(Keepsake.CRIMSON,
            0xef3456,"..**.**../.*.+.+.+./.*.*g*.+./..+grg+../..+g+g+../.*s.s.s+./.*s...s+./.+.....+./s.......s",
            0xff466d,".*..**.../.*.*++*../.++ss++*./..ss..++*/...*+..+*/..*s++++./.*s.sss../.*+.s..../.+..+....");
        pair(Keepsake.TIDE,
            0x179aeb,".*.**+.../.*+s++s../.++s..s+./..**++s../.+++s++../..s+g*+../...+s+*+./..++..+s./.s.+...s.",
            0x96cbdf,".....g.../..*W***../.*Wg**+s+/gW#*++s+./.*W+rsss./..+++*+s+/....s..+./....*..../.........");
        pair(Keepsake.IRON,
            0x83abcc,"...***+../..*+*++*./.*+++ss+./++sss++s./.ss..gs../....gg.../...gg..../..gg...../.gs......",
            0xe4a332,"...***.../.**+++s../.*s...+s./.+.....s+/.+.....s+/.+.....s+/.++...+s./..++++s../...sss...");
        pair(Keepsake.DUNE,
            0xde942d,"......**./....***++/...*+++++/..++s+s+s/.*+s..+s+/*++.+ss.+/+s++...+s/s.+ssss../.........",
            0x69cc95,".g.....g./..s+++s../...###.../..**s**../.l**g**l./s.+lsl+.s/.s+lsl+s./..s+++s../....s....");
        pair(Keepsake.ECHO,
            0x3285e2,"...***.../.**++++s./.*+.#.++./.*.#.#.s./.++.+.ss./.+.#.#.s./.s++++ss./..sssss../.........",
            0xf9b536,"....+..../...***.../..*+++s../...sWs.../.+.....+./***...***/+g+...+g+/sss...sss/.W.....W.");
        pair(Keepsake.DAWN,
            0xff9933,"....W..../.W.....W./....g..../...***.../g.*+++*.g/.*++r++*./ggggggggg/.++...++./...+++...",
            0xb67539,"...***.../..*...+../.*.....+./ggggggggg/s*+g++g+s/.g+g+g+s./.+g+g+gs./..++g+s../..sssss..");
        pair(Keepsake.VENOM,
            0xe3ae2e,"......*.g/.....*.+./....*.+../...*.+.../..*.+..../.*.+...../*.+....../.+......./g........",
            0xe2a15e,"..W...*../.W.....*./.*.....*./........./WggW.WggW/*rr+.*rr+/s++s.s++s/.ss...ss./.........");
    }
}
