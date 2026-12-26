package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;

/** Every house presents a second face to a side lane. The long side
 * of the door shop runs along X. The lane runs along Z at X=48n.
 * The address survives a trip out of render distance and a relog. */
public record Lane(int x,int z,int side,Use trade,int cut,boolean high){
    public enum Use {
        ANVILS,COOPERS,COPPERSMITHS,LOCKS,
        BOOKBINDERS,HERBS,GLOBES,DRAUGHTS,
        RUGS,SPICES,BAKERS,SILKS,
        NETS,TACKLE,SALMON,STEVEDORES;

        public int ward(){return ordinal()/4;}
    }
    private static final Use[] KINDS=Use.values();
    public int x(int out){return x+side*out;}
    public int z(int along){return z-side*along;}

    static Lane address(WardPlan b,WardStreets.Address shop){
        int sign=shop.x()<b.cx()?-1:1;
        int a=OathholdOrigin.hash(shop.x(),40,shop.z());
        int k=OathholdOrigin.hash(shop.x(),139,shop.z());
        int ward=(b.north()?0:2)+(b.east()?1:0);
        return new Lane(shop.x()+sign*7,shop.z(),sign,KINDS[4*ward+a%4],k%4,shop.house().floors()>2);
    }

    public static int center(int x){return Math.floorDiv(x,48)*48+24;}

    /** At most 38 by 38 valid blocks. Never cache a world or a position outside the city. */
    private static final java.util.Map<Integer,List<Lane>> ROWS=new java.util.concurrent.ConcurrentHashMap<>();
    public static List<Lane> block(int cx,int cz){
        if(cx< -888 || cx>888 || cz< -888 || cz>888 || center(cx)!=cx || center(cz)!=cz)return List.of();
        return ROWS.computeIfAbsent((cx+888)*2048+cz+888,k->addresses(cx,cz));
    }

    public static Lane counter(int x,int z){
        int cx=center(x);
        if(Math.abs(x-cx)!=20)return null;
        for(var l:block(cx,center(z)))if(l.x(1)==x && l.z==z)return l;
        return null;
    }

    private static List<Lane> addresses(int cx,int cz){
        if(OathholdOrigin.overlapsMajorFeature(cx-20,cz-20,cx+20,cz+20))return List.of();
        var lot=WardPlan.at(cx-20,cz-20);
        var list=new ArrayList<Lane>(4);
        for(var s:WardStreets.addresses(lot))list.add(address(lot,s));
        return List.copyOf(list);
    }
}
