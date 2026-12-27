package dev.wildercord.client.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.EnumMap;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** The grant's colours are woven round the same stave on a desk,
 * in a traveller's hands and at a school. The two gold threads stay
 * registered to the pleats as the cloth moves. Local width is one. */
final class HouseCloth {
    private HouseCloth(){}
    private static final EnumMap<Keepsake,String[]> WEAVE=new EnumMap<>(Keepsake.class);
    static {
        WEAVE.put(Keepsake.EMBER,new String[]{
            "....*....","....#*...","...##*...","..###..#.",".*###.##.","#*##.###.","####*###.","###..###.",".#.*.##..","..####...","...**...."});
        WEAVE.put(Keepsake.CRIMSON,new String[]{
            "...###...","..##**...","..#*...#.",".##..##..",".#*.##...",".#.###...","..###...*","...##..##","....####.","..##.*...","..*......"});
        WEAVE.put(Keepsake.GALE,new String[]{
            "..##.....","...*#....",".#.##.##*","..##.##..","..*###...","######.#*","..#*...##","...##.##.","....##...","..*#.....","........."});
        WEAVE.put(Keepsake.THUNDER,new String[]{
            ".....##..","....##...","...##....","..##*....",".###.....","###*#####",".....###.","....*##..","....##...","...##....","..##....."});
        WEAVE.put(Keepsake.STONE,new String[]{
            "....*....","..#####..","..#...#..","..#.*.#..","..##.##..",".#######.",".##...##.","###.#.###","##..*..##","..#####..",".*#####*."});
        WEAVE.put(Keepsake.IRON,new String[]{
            "...##....","..####...","..##*##..","...#####.","....#####","...##.##*","..##...#.",".##......","*#.......",".........","..*****.."});
        WEAVE.put(Keepsake.RIME,new String[]{
            "....#....","..#.*.#..","#..###..#",".#..#..#.","..#####..","..##*##..","..#####..",".#..#..#.","#..###..#","..#.*.#..","....#...."});
        WEAVE.put(Keepsake.TIDE,new String[]{
            ".......*.","...####..","..##..##.",".##.#..#.","##.*#.#..","##..#....","###..##..",".##*....#","..######.",".....*...",".*..##..."});
        WEAVE.put(Keepsake.VERDANT,new String[]{
            "....*....","...##....","..#.#...#","..###..##","#..#..#.#","##.#.###.","#.#####..",".###.#...","....##...","....#....","...##...."});
        WEAVE.put(Keepsake.VENOM,new String[]{
            ".##...##.","..#####..",".##...##.","##.**..##","##..*..##",".#######.","..#...#..","..#.*.#..","..*...*..","....#....","....*...."});
        WEAVE.put(Keepsake.DUNE,new String[]{
            "....*....","..#...#..","...###...","#.##*##.#","...###...","....*....","...##..#.","..#.#..##",".#..###.#","#..*...##","#########"});
        WEAVE.put(Keepsake.HOURGLASS,new String[]{
            "*#######*",".#.....#.",".######*.","..#####..","...###...","....*....","...#.#...","..#.*.#..",".#.###.#.",".#######.","*#######*"});
        WEAVE.put(Keepsake.STARLIT,new String[]{
            "....*....","....#...#",".*..#....","...###...","..##.##..","*##.*.##*","..##.##..","...###...","#...#..*.","....#....","....*...."});
        WEAVE.put(Keepsake.DAWN,new String[]{
            "....#....",".#..*..#.","..#...#..","...###...","#.##.##.#","..#.*.#..","..#####..",".........","*#######*","..#...#..",".#..*..#."});
        WEAVE.put(Keepsake.HOLLOW,new String[]{
            "...###...","..#...#..",".#.....#.","##..*..##","##.###.##","##.#.#.##","##.###.##","##..*..##",".#.....#.","..#...#..","...###..."});
        WEAVE.put(Keepsake.ECHO,new String[]{
            "...###...","....*....","...###...",".*#...#*.","#.#.#.#.#","#.#.*.#.#","#.#...#.#",".#.....#.","*#######*","...###...","....*...."});
    }

    static void hang(FairPaint d,Keepsake seal,double t,double fall,int light,int detail,boolean signed){
        double wave=t*.071+seal.slot*1.183;
        int colour=tone(seal.rgb,light);
        int edge=tone(GOLD,light),shine=tone(CANDLE,light);
        int base=tone(colour,164),deep=tone(colour,77);
        int pleats=detail>0?13:5;
        var art=WEAVE.get(seal);
        for(int i=0;i<pleats;i++){
            double x=(i+.5)/pleats-.5;
            double arch=abs(x)*2;
            double flutter=.017*sin(.853*i+.52*wave);
            double length=fall*(1-.118*arch +flutter);
            double z=.031*sin(x*11.7+.52*wave);
            double tilt=.021*cos(wave-2*x);
            d.push(x,0,z).tip(tilt);
            int dye=i==0 || i==pleats-1?deep:tone(base,213+(int)(36*sin(x*11.7+1.6+.52*wave)));
            double w=1./pleats+.006;
            d.box(0,-length*.5,0,w,length,.047,dye);
            if(i==0 || i==pleats-1){
                d.box(0,-length*.5,.021,w*.417,length,.022,edge);
                if(detail>0)tassel(d,colour,0,-length,0,.26,.129*sin(wave));
            }
            d.box(0,-length+.088,.006,w,.058,.071,edge);
            d.box(0,-.124,.006,w,.037,.07,edge);
            if(detail>0 && i>=2 && i<=10){
                int at=i-2;
                double h=min(.077,(fall-.35)/11);
                for(int y=0;y<11;y++){
                    char thread=art[y].charAt(at);
                    if(thread=='.')continue;
                    d.box(0,-.21-(y+.5)*h,.016,w+.003,h+.003,.054,thread=='*'?0xfff6d7:shine);
                }
            }
            if(detail==2 && i%3==0)d.box(0,-.034,.009,.056,.117,.086,shine);
            d.pop();
        }
        if(detail==0){
            d.push(0,-fall*.46,.075).lean(PI*.25);
            d.box(0,0,0,.297,.297,.055,edge);
            d.pop();
        }
        rod(d,NIGHTWOOD,.046,-.594,0,0,.594,0,0);
        for(int k=-1;k<=1;k+=2)d.box(.576*k,0,0,.071,.094,.091,edge);
        if(signed){
            d.push(0,-fall+.177,.123).tip(PI*.5);
            turn(d,9,0x891d23,-.022,.017,-.01,.152,.022,.152,.039,.091);
            rim(d,.039,.116,.018,.014,GOLD,9);
            d.box(0,.043,0,.14,.017,.044,shine);
            d.box(0,.047,0,.033,.012,.141,shine);
            d.pop();
        }
    }
    private static final int NIGHTWOOD=0x64293a;
}
