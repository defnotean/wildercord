package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static dev.wildercord.world.sites.oathhold.FairDay.*;

/** The two people on each side of a square share a morning or
 * afternoon errand. The two sides work different hours. The
 * staircase, pillars and pump decide which aisle they meet in. */
record MarketDay(FairDay square, int side, int front) {
    private static final Lane.Use[] SIGNS=Lane.Use.values();
    enum Stop { DESK, CALL, BREAK, CLOSE }

    static MarketDay at(int x,int y,int z,OathholdCitizenRules.Archetype role){
        if(y!=2)return null;
        int cx=Lane.center(x),cz=Lane.center(z);
        if(Math.abs(x-cx)!=4 || Math.abs(z-cz)!=6)return null;
        FairDay q=FairDay.at(cx,cz);
        if(q==null)return null;
        int s=(x-cx)/4,t=(z-cz)/6;
        if(role!=(t>0?s<0?GUILD_RECEPTIONIST:
            OathholdPopulation.quadrantMerchant(cx>=0,cz<0,OathholdOrigin.hash(cx-20,77,cz-20)):
            s<0?STREET_SWEEPER:CITY_WATCHMAN))return null;
        return new MarketDay(q,s,t);
    }
    int key(){return (square.x+1024+4*side)*2048+square.z+1024+6*front;}
    static MarketDay read(int saved,OathholdCitizenRules.Archetype role){
        return saved<=0?null:at(saved/2048-1024,2,saved%2048-1024,role);
    }
    Lane.Use sign(){return SIGNS[square.ordinal()];}
    int south(){
        return switch(square){
            case KETTLE,ROOKERY,LILY->7;
            case STACKS->9;
            case ORCHARD->front>0?8:11;
            default->8;
        };
    }
    int opening(){return (front>0?4900:7650)+OathholdOrigin.hash(square.x,171,square.z)*5;}
    Stop station(long time){
        int hour=Math.floorMod(time,24000);
        int dt=hour-opening();
        if(dt>=0 && dt<567)return Stop.BREAK;
        if(front<0){
            int watch=Math.floorMod(hour-412*side+square.ordinal()*111,2389);
            if(watch<414)return Stop.CALL;
        }else{
            int mail=Math.floorMod(hour-3732+square.ordinal()*19-(side>0?381:0),24000);
            if(mail<242 || mail>=5653 && mail<5960)return Stop.CALL;
        }
        int dusk=hour-12000-side*199;
        if(dusk>=0 && dusk<422)return Stop.CLOSE;
        return Stop.DESK;
    }
    BlockPos where(BlockPos home,Stop task){
        if(task==Stop.DESK)return home;
        int u=task==Stop.CALL && !(square==ORCHARD && front<0)?2:1;
        int w=south();
        if(task==Stop.CLOSE && square!=BELL && square!=LILY && square!=STACKS && square!=ORCHARD && square!=KETTLE)w++;
        return home.offset(side*(u-4),0,front*(w-6));
    }
    long announcement(long tick){
        long start=LaneTrip.cue(tick,LaneTrip.Act.CHAT,sign(),3,side>0);
        return front>0?start:start|LaneTrip.REAR;
    }
}
