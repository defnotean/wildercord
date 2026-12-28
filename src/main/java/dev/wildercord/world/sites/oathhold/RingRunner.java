package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk.Step;
import dev.wildercord.world.sites.oathhold.LoftFolk.Trade;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.*;
import static java.lang.Math.*;

/** From the counter, turn into the narrow street beside the shop.
 * Round the pillar, take a parcel into the lane and call the coach.
 * Each half of each wall has its own uninterrupted strip of yards. */
public record RingRunner(int id,WallCourt yard,Sign sign,PlannedSpawn post) implements Procession {
    public enum Sign {
        BELL("Bell","stair keeper","a bell rope",Trade.TAPER,SCHOLAR_SCRIBE,0xd388f1),
        SHOE("Shoe","groom","a foal's first shoe",Trade.LACER,CLOTHIER_TAILOR,0xe7944d),
        BLADE("Blade","cutler","a whetstone",Trade.CUTTER,BLACKSMITH,0xf04740),
        POT("Pot","pantry cook","the soup pot",Trade.BEARER,BAKER_COOK,0xffb422),
        BOW("Bow","fletcher","a sheaf of flights",Trade.SPOOL,CARPENTER_MASON,0x2fca84),
        APPLE("Apple","bee tender","a comb of honey",Trade.NECTAR,ALCHEMIST_HERBALIST,0xaad23a),
        CUP("Winged Cup","dresser","a roll of clean linen",Trade.PATCH,PRIEST_CLERIC,0x51c5ef);

        public final String mark,work,parcel;
        final Trade move;
        final Archetype job;
        public final int color;
        public int flag(){return 1<<ordinal();}
        Sign(String mark,String work,String parcel,Trade move,Archetype job,int color){
            this.mark=mark;this.work=work;this.parcel=parcel;this.move=move;this.job=job;this.color=color;
        }
    }
    public static final List<RingRunner> ALL=stations();
    private static List<RingRunner> stations(){
        var result=new ArrayList<RingRunner>();
        for(var q:WallCourt.COURTS){
            if(q.corner())continue;
            var sign=switch(q.use()){
                case STAIRS->Sign.BELL;
                case STABLE->Sign.SHOE;
                case ARMORER->Sign.BLADE;
                case MESS->Sign.POT;
                case BOWYER->Sign.BOW;
                case ORCHARD->Sign.APPLE;
                case INFIRMARY->Sign.CUP;
            };
            result.add(new RingRunner(result.size()+1,q,sign,q.home(-20,0,40,sign.job,28,180)));
        }
        return List.copyOf(result);
    }
    public static RingRunner get(int n){return n>0 && n<=ALL.size()?ALL.get(n-1):null;}
    static RingRunner read(int id,Archetype job){
        var r=get(id);
        return r!=null && r.post.archetype()==job?r:null;
    }
    static RingRunner at(int x,int y,int z,Archetype job){
        if(y!=1 || max(abs(x),abs(z))!=GateRoad.OUTER-40)return null;
        for(var r:ALL)if(r.post.lx()==x && r.post.lz()==z && r.post.archetype()==job)return r;
        return null;
    }

    public String name(){return story().name();}
    RunnersAlmanac.Note story(){return RunnersAlmanac.at(id);}
    public String road(){return yard.side().road;}
    public String direction(int way){
        return switch(yard.side()){
            case SOUTH->way>0?"East":"West";
            case WEST->way>0?"South":"North";
            case NORTH->way>0?"West":"East";
            case EAST->way>0?"North":"South";
        };
    }
    public RingRunner ahead(int n){
        var other=get(id+Integer.signum(yard.along())*n);
        if(other==null || other.yard.side()!=yard.side() || other.yard.along()!=yard.along()+48*n)return null;
        return other;
    }
    public BlockPos arch(){return new BlockPos(yard.x(-21,25),0,yard.z(-21,25));}
    public boolean eastWest(){return yard.side().face.getStepX()==0;}
    @Override public Trade gesture(){return sign.move;}

    private int walk(){return 11+id*7%10;}
    public int period(){return 752+walk()*18+id*13%127;}
    @Override public double local(double t){
        double u=(t+319*id)/period();
        return u-floor(u);
    }
    public boolean call(double t){
        double u=local(t);
        return u>.49 && u<.577;
    }
    // A short acceleration at each end keeps the stride below the
    // walking speed. At a turn we can face the new leg before moving.
    private static double leg(double u,double start,double length){
        double x=max(0,min(1,(u-start)/length));
        if(x<.1)return x*x/.18;
        if(x>.9)return 1-(1-x)*(1-x)/.18;
        return (x-.05)/.9;
    }
    private double u(double x,double z){
        return -yard.side().face.getStepZ()*x+yard.side().face.getStepX()*z;
    }
    private double v(double x,double z){
        return -yard.side().face.getStepX()*x-yard.side().face.getStepZ()*z;
    }
    private Step localStep(double u,double v,float yaw,double work){
        int x=yard.side().face.getStepX(),z=yard.side().face.getStepZ();
        return new Step(-z*u-x*v,x*u-z*v,yaw,work);
    }
    @Override public Step step(double t){
        double a=local(t);
        double alley=leg(a,.071,.044)-leg(a,.895,.043);
        double shop=leg(a,.125,.166)-leg(a,.736,.15);
        double street=leg(a,.297,.18)-leg(a,.578,.148);
        double work=a<.07 || a>.945?1:leg(a,.476,.025)-leg(a,.557,.025);
        float dir=yard.side().yaw()+(a>.47 && a<.59?90:0);
        return localStep(-3*alley+walk()*street,-15*shop,dir,work);
    }

    // A conversation, a chunk unload or a late start can cost a turn.
    // Re-enter through the alley. Never take a chord through a stall.
    Step catchUp(Step next,double x,double z){
        double u=u(x,z),v=v(x,z),tu=u(next.dx(),next.dz()),tv=v(next.dx(),next.dz());
        if(v>-.48 && tv>-.48 || v<-14.52 && tv<-14.52)return next;
        float look=next.yaw();
        if(u> -2.86 || u< -3.14){
            if(v>-.55 || v< -14.45)return localStep(-3,v>-.55?0:-15,look,0);
            if(u> -2.21)return localStep(u,v< -9?-15:0,look,0);
        }
        if(abs(tv-v)>.151 || abs(tu+3)<.1)return localStep(-3,tv,look,0);
        return next;
    }
}
