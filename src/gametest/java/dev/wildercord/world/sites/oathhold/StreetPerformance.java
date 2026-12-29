package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Read the save and goals without creating or advancing a conversation. */
public final class StreetPerformance {
    private static final BlockPos STAGE=new BlockPos(0,169,0);
    private StreetPerformance(){}
    public static CottonDay state(ServerLevel l){return ThreadBook.find(l,STAGE);}
    public static OathholdCitizen cast(ServerLevel l,int k){return BehindTheCurtain.as(l,STAGE,k);}
    public static int turn(ServerLevel l){
        var d=state(l);
        return d==null?-1:d.turn();
    }
    public static boolean ready(ServerLevel l,ServerPlayer p){
        var d=state(l);
        return d!=null && d.owe(p.getUUID(),l.getOverworldClockTime());
    }
    public static boolean settled(ServerLevel l,ServerPlayer p){
        var d=state(l);
        return d!=null && d.friend(p.getUUID()) && d.outcome()==CottonDay.GRANTED;
    }
}
