package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.FoldRace.*;
import static java.lang.Math.*;

/** One pilot's four sets of marks. Four bits per season, four for
 * having finished a run (even a zero), one for the reckoning and
 * two mutually exclusive inscriptions for the full-sized boat. */
public final class RiverNames {
    private RiverNames(){}
    public static final int COUNTED=1<<20, LIGHTS=1<<21, RESCUE=1<<22, NAME=LIGHTS|RESCUE;
    private static final int[] WINDOWS={7,6,9,5};
    private static final class Data {
        static final AttachmentType<Integer> CARD=AttachmentRegistry.create(Wildercord.id("river_names"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static int card(Player p){return p.getAttachedOrElse(Data.CARD,0);}
    public static int best(int card,Season s){return min(END,(card>>>(4*s.ordinal()))&15);}
    public static boolean tried(int card,Season s){return (card&(1<<(16+s.ordinal())))!=0;}
    public static boolean won(int card,Season s){return best(card,s)>=WIN;}
    public static int wins(int card){
        int n=0;
        for(var g:Season.PORTS)if(won(card,g))n++;
        return n;
    }
    public static int survivors(int card){
        int n=0;
        for(var g:Season.PORTS)if(won(card,g))n+=windows(g);
        return n;
    }
    static int windows(Season g){return WINDOWS[g.ordinal()];}
    public static int gilded(int card){
        int n=0;
        for(var g:Season.PORTS)if(best(card,g)==END)n++;
        return n;
    }
    static int enter(int card,Season s,int score){
        if(score<0 || score>END)return card;
        int i=s.ordinal()*4;
        return card&~(15<<i) | max(score,best(card,s))<<i | 1<<(16+s.ordinal());
    }
    static int credit(int before,int after,Season g){
        int win=!won(before,g) && won(after,g)?100:0;
        return win+(best(before,g)<END && best(after,g)==END?50:0);
    }
    static void sign(ServerPlayer p,FoldRace race){
        int n=race.score();
        var g=race.gate();
        int old=card(p),next=enter(old,g,n),pay=credit(old,next,g);
        if(next!=old)p.setAttached(Data.CARD,next);
        if(pay>0)p.giveExperiencePoints(pay);
        String other=BoatClub.at(g,1).name();
        String result=n==8?"Perfect run":n>=WIN?"Came home first":n==5?"A draw":"The club boat came home first";
        say(p,g.name+"   ·   "+result+"   ·   "+n+" to 5 against "+other+"   ·   Best "+best(next,g)+"/8"+(pay>0?"   ·   "+pay+" XP":""));
        if(n<WIN){
            say(p,"Bring six lights home to win. Touch the gold again for a rematch.");
        }else if(won(old,g)){
            say(p,gilded(next)+"/4 gold oars. "+(gilded(next)==4?"Your figurehead wears a crown.":"Eight lights in one race earns its gold oar."));
        }else{
            say(p,"A folded sail with "+windows(g)+" windows. "+wins(next)+"/4 sails   ·   "+survivors(next)+" names. "+
                (wins(next)==4?"Find Ada Hole on the right bank by the carp.":"Find another gate with /adventurer boats."));
        }
    }
    static int inscription(int old,boolean clerk,int answer){
        if(!clerk || wins(old)!=4 || (old&NAME)!=0)return old;
        if(answer==5)return old|COUNTED;
        if((old&COUNTED)!=0 && (answer==6 || answer==7))return old|(answer==6?LIGHTS:RESCUE);
        return old;
    }
    static int reply(ServerPlayer p,BoatClub f,int n){
        int before=card(p);
        int after=inscription(before,f.gate()==Season.LEAF && f.seat()==15,n);
        if(before!=after){
            p.setAttached(Data.CARD,after);
            if((after&NAME)!=0){
                p.giveExperiencePoints(300);
                say(p,"The Twenty-Eighth Name   ·   300 XP. Face open water and use /adventurer boats sail. Bring a friend.");
            }
        }
        return after;
    }
}
