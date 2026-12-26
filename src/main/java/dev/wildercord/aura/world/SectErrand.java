package dev.wildercord.aura.world;

import java.util.Locale;
import dev.wildercord.aura.world.SectPantry.Supply;
import static dev.wildercord.aura.world.SectDuty.*;

/** One hunter, one angler, one farm hand and one water carrier per
 * academy. An odd stride visits all sixteen swords exactly once in
 * sixteen days, including across an unloaded night or server restart. */
public enum SectErrand {
    NONE(null,0,IDLE,0,0,0,0),
    GAME(Supply.GAME,1,STALK,-95,0,-1,0),
    FISHING(Supply.FISH,1,FISH,29,-24,0,-1),
    WATERCOURSE(Supply.WATER,2,DRAW_WATER,96,-2,0,-1),
    HARVEST(Supply.WHEAT,3,GARDEN,92,-5,0,-1);

    final Supply supply;
    final int amount;
    final SectDay.Plan stop;
    SectErrand(Supply supply,int amount,SectDuty work,int x,int z,int dx,int dz){
        this.supply=supply;
        this.amount=amount;
        this.stop=SectDay.doAt(work,x,z,dx,dz);
    }
    public String id(){return name().toLowerCase(Locale.ROOT);}
    public static SectErrand of(int id){return id>0 && id<values().length?values()[id]:NONE;}
    public static int hunter(long day,int campus){
        int pace=3+((campus>>>9)&6);
        return Math.floorMod((day&15)*pace+(campus^(campus>>>16)),16);
    }
    public static SectErrand duty(SectCast who,long day,int campus){
        if(!who.rank.sword())return NONE;
        return switch(Math.floorMod(who.ordinal()-hunter(day,campus),16)){
            case 0 -> GAME;
            case 3 -> FISHING;
            case 7 -> WATERCOURSE;
            case 10 -> HARVEST;
            default -> NONE;
        };
    }
}
