package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.OathholdBuildings.Trade;

/** The 88 street-facing windows of the lower city. Relative to an
 * observer in the street, +u is right and +v comes towards you.
 * The sill is at v=0. The door stays centred on u=0. */
public record OpenHouses(int id,int cx,int cz,int face,int job,int seed) {
    public static final List<OpenHouses> ALL=place();
    public int x(int u){return cx+face*u;}
    public int z(int v){return cz+face*(5+v);}
    public double east(double u){return cx+.5+face*u;}
    public double south(double v){return cz+.5+face*(5+v);}
    public double clock(double time){return time+id*83.;}
    public int colour(){return (seed/4+id)%3;}
    public boolean north(){return face<0;}
    private static List<OpenHouses> place(){
        var plots=new ArrayList<OpenHouses>();
        for(int gx=-192;gx<=160;gx+=32)for(int gz=-32;gz<=160;gz+=32){
            if(gx==32 && gz==64 || OathholdOrigin.overlapsInnerLandmark(gx+3,gz+3,gx+29,gz+29))continue;
            int h=OathholdOrigin.hash(gx,11,gz);
            if(h<20)continue;
            for(int i=0;i<4;i++)plots.add(house(plots.size(),gx,gz,h,i));
        }
        return List.copyOf(plots);
    }
    static OpenHouses house(int id,int gx,int gz,int h,int i){
        int x=gx+((i&1)==0?8:24),z=gz+(i<2?8:24);
        int job=i==0?h%5:(h+i*2)%9;
        return new OpenHouses(id,x,z,i<2?-1:1,job,OathholdOrigin.hash(x,11,z));
    }
    Trade trade(){return Trade.values()[job];}
}
