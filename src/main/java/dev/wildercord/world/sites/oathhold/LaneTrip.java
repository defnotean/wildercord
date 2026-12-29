package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.List;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;

/** A resident of a real shop block. A pair share a timetable, but neither
 * can stand in or speak for the other. Only the door they live at is saved.
 * Reconstruct which counter is open from the local clock on chunk load. */
public record LaneTrip(int x,int z,int side,boolean keeper,List<Lane> shops,int offset){
    public static final int OUT=298,TEA=666,BACK=982,END=1236,CYCLE=1378;
    public static final int CHANGE=64,TURNS=4;
    public enum Act {
        REST, LOAF, WATER, LIGHT, PARCEL, COUNTER, BROWSE, CHAT, READ, SIP, SWEEP, BREAK, HANDOFF, COLLECT, RISE;
        public boolean seated(){return this==READ || this==SIP || this==BREAK || this==RISE;}
    }
    private static final Act[] ACTIONS=Act.values();
    private static final Lane.Use[] STOCK=Lane.Use.values();

    public static LaneTrip at(int x,int y,int z,Archetype role){
        if(y!=2)return null;
        int cx=Lane.center(x),cz=Lane.center(z),u=x-cx,v=z-cz;
        boolean keeper=(u==-12 && v==-4) || (u==12 && v==4);
        if(!keeper && !(u==-2 && v==21 && role==TOWNSFOLK)
                && !(u==5 && v==-21 && (role==NOBLE_PATRON || role==CITY_WATCHMAN || role==STREET_SWEEPER)))return null;
        var block=Lane.block(cx,cz);
        if(block.isEmpty())return null;
        int s=v<0?-1:1;
        int h=OathholdOrigin.hash(cx-20,77,cz-20);
        if(keeper){
            Archetype job=s==-1?OathholdPopulation.quadrantMerchant(cx>=0,cz<0,h):
                OathholdPopulation.quadrantSecondary(cx>=0,cz<0,h);
            if(job!=role)return null;
        }
        int mix=OathholdOrigin.hash(cx+s*7,201,cz+s*5);
        var doors=block.stream().filter(q->q.side()==s).toList();
        return doors.isEmpty()?null:new LaneTrip(x,z,s,keeper,doors,Math.floorMod(mix*113+cx+cz*7,CYCLE));
    }

    public long round(long tick){return Math.floorDiv(tick+offset,CYCLE);}
    public int phase(long tick){return Math.floorMod(tick+offset,CYCLE);}
    public int story(long tick){return Math.floorMod(round(tick)/shops.size()+offset,3);}
    public Lane lane(long tick){
        return shops.get(Math.floorMod(round(tick)+offset,shops.size()));
    }
    public BlockPos spot(BlockPos home,Lane l,int out,int u){
        return home.offset(l.x(out)-x,0,l.z(u)-z);
    }
    /** Meet without trading places in the one-block strip between the
     * displays and the step. Guests approach from the outer corner at
     * z = 21 * side, the keeper from the yard at z = 4 * side. */
    int station(){return keeper?1:-1;}
    BlockPos standingAt(BlockPos home,Lane l){return spot(home,l,2,station());}
    public BlockPos marker(BlockPos home,long tick){return spot(home,lane(tick),1,0);}
    public boolean settles(long tick){
        return (Math.floorMod(round(tick)/shops.size()+offset/11,2)==0)==keeper;
    }

    public static boolean open(long day){
        long t=Math.floorMod(day,24000);
        return t>=22500 || t<14000;
    }
    public Act delivery(long tick,long hour,Archetype role,boolean inbound){
        if(role==CITY_WATCHMAN || Math.floorMod(hour,24000)>=11700 || Math.floorMod(hour,24000)<250)return Act.LIGHT;
        if(role==STREET_SWEEPER)return Act.REST;
        if(!inbound && !keeper && story(tick)==1)return Act.REST;
        if(inbound && !keeper)return Act.PARCEL;
        return switch(lane(tick).trade().ward()){
            case 0 -> keeper?Act.WATER:Act.LOAF;
            case 1 -> keeper?Act.PARCEL:Act.LOAF;
            case 2 -> Act.LOAF;
            default -> Act.WATER;
        };
    }

    /** A single packet for each activity. The full exchange shares one
     * starting tick, including for a visitor arriving in the middle. */
    static long cue(long tick,Act act,Lane.Use use,int story,boolean keeper){
        if(act==Act.REST)return 0;
        return tick<<11 | (keeper?1024:0) | (story&3)<<8 | use.ordinal()<<4 | act.ordinal();
    }
    // Bit 62 distinguishes the sweepers and night watch from the two
    // shopkeepers at the same square. It is never part of the clock.
    static final long REAR=1L<<62;
    // Three spare high bits distinguish a decision, a delivery and a
    // reunion at the same counter. 48 clock bits remain (446k years).
    static final int SCENE=59;
    public static long begin(long data){return (data&~(REAR|7L<<SCENE))>>>11;}
    public static Act act(long data){
        int i=(int)data&15;
        return i<ACTIONS.length?ACTIONS[i]:Act.REST;
    }
    public static boolean seller(long data){return (data&1024)!=0;}
    public static Lane.Use craft(long data){return STOCK[(int)(data>>4)&15];}
    public static int storyId(long data){return (int)(data>>>8)&3;}
    public static boolean speaking(long data,int t){
        return act(data)==Act.CHAT && t>=0 && t<WindowScene.of(data).spoken() && ((t/CHANGE)%2==0)!=seller(data);
    }
}
