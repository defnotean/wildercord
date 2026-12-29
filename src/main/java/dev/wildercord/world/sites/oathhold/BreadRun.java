package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;

/** A runner has a second, covered dish which they can leave with
 * a visitor for the next person. Only a named neighbour can take it.
 * Four favours let the visitor get Timber's bread along the route. */
public final class BreadRun {
    private BreadRun(){}
    private static final int FULL=(1<<25)-1,SHIFT=25;
    private static class Data {
        static final AttachmentType<Integer> NOTE=AttachmentRegistry.create(Wildercord.id("bread_run"),
            b->b.persistent(Codec.INT).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();LandingTurn.init();}
    public static int note(ServerPlayer p){return p.getAttachedOrElse(Data.NOTE,0);}
    public static int count(int note){return Integer.bitCount(note&FULL);}
    public static int sender(int note){return Math.min(25,(note>>>SHIFT)&31);}
    public static int neighbor(int from){return from==0?0:from==25?24:from+1;}
    public static boolean helped(int note,int n){return n>0 && n<=25 && (note&1<<(n-1))!=0;}
    static int move(int note,int position,int act){
        if(position<1 || position>25)return note;
        int old=sender(note);
        if(act==2 && old==0 && !helped(note,position))return note|position<<SHIFT;
        if(act==3 && old!=0 && neighbor(old)==position)return (note&FULL)|1<<(old-1);
        if(act==4 && old==position)return note&FULL;
        return note;
    }

    static boolean near(OathholdCitizen actor,ServerPlayer p){
        if(!actor.willing(p) || !SeventhPane.valid(p) || p.level()!=actor.level() || !actor.isAlive() ||
                p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))return false;
        var r=actor.runner();
        var pos=actor.workplace();
        if(r==null || !pos.closerToCenterThan(actor.position(),r.length()+6))return false;
        var here=OathholdLaw.chart(p.level(),pos).orElse(null);
        var post=r.post();
        return here!=null && pos.equals(new BlockPos(here.originX()+post.lx(),here.baseY()+post.ly(),here.originZ()+post.lz()));
    }

    static void answer(OathholdCitizen actor,ServerPlayer p,int action){
        int before=note(p),after=move(before,actor.runner().number(),action);
        if(after!=before){
            p.setAttached(Data.NOTE,after);
            if(count(after)>count(before)){
                p.giveExperiencePoints(18);
                p.level().playSound(null,actor.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.NEUTRAL,.91F,1.233F);
                say(p,"The covered bowl   ·   "+count(after)+(count(after)==1?" neighbour":" neighbours")+"   ·   18 XP"+
                    (count(after)==4?"   ·   Anyone on the road can bring you bread now.":""));
            }else if(sender(after)!=0)trail(p);
        }
        if(action==5 && count(after)>=4)FamilySupper.addLoaves(p);
    }

    static void trail(ServerPlayer p){
        int note=note(p),from=sender(note);
        if(from!=0){
            var r=BowlRoad.link(neighbor(from));
            var c=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
            String hint="Find "+r.name()+" on the "+r.district()+" stretch.";
            if(c!=null){
                int x=c.originX(),z=c.originZ();
                hint+=" Between "+(x+r.from().x())+", "+(z+r.from().z())+
                    " and "+(x+r.to().x())+", "+(z+r.to().z())+".";
            }
            say(p,"The covered bowl   ·   "+hint+" Or give it back to "+BowlRoad.link(from).name()+".");
        }else if(count(note)>0){
            say(p,"The covered bowl   ·   "+count(note)+"/25 neighbours. "+(count(note)<4?
                "Help four and they can bring you bread.":"Anyone carrying a tray can bring you bread."));
        }
    }
}
