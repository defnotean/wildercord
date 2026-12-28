package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.SunBearer.span;

/** Six moveable gardens. Viewed from behind the covered wagon,
 * +x is right on the little stage, +z is towards the wagon.
 * The two live trees on each lot are at (+/-9,2). */
public enum WildCamp {
    STAG(GateRoad.NORTH,-1,"Lumen stag","Antler Wood","taiga or cherry grove","night vision",312),
    HARE(GateRoad.NORTH, 1,"Rimehare","White Hollow","snowy plains","speed",215),
    HEDGE(GateRoad.WEST,-1,"Thistle hedgehog","Burr Lane","meadow, forest or plains","absorption",278),
    MOTH(GateRoad.WEST, 1,"Glimmerwing","A Light at Dusk","woodland at night","slow falling",224),
    FOX(GateRoad.SOUTH,-1,"Cinderfox","Pepper Hill","desert or badlands","fire resistance",252),
    MOSS(GateRoad.SOUTH, 1,"Mossback tortoise","The Walking Orchard","swamp or jungle","water breathing",380);

    public static final List<WildCamp> ALL=List.of(values());
    final GateRoad road;
    public final String kind,house,habitat,gift;
    public final Direction face;
    public final int hand,x,z,period;
    WildCamp(GateRoad road,int hand,String kind,String title,String place,String gift,int period){
        this.road=road;this.hand=hand;this.kind=kind;this.house=title;habitat=place;
        this.gift=gift;this.period=period;
        this.face=hand<0?road.face.getCounterClockWise():road.face.getClockWise();
        x=road.x(hand*39,930);z=road.z(hand*39,930);
    }
    public int slot(){return ordinal();}
    public boolean raised(){return this!=STAG && this!=MOTH;}
    public int mark(){return 1<<slot();}
    public BlockPos point(int u,int y,int v){
        return new BlockPos(x+face.getStepZ()*u+face.getStepX()*v,y,z-face.getStepX()*u+face.getStepZ()*v);
    }
    public String gate(){return road.badge;}
    public int person(int job){return 1+slot()*6+job;}
    public String item(){
        return switch(this){
            case STAG->"an empty hand";
            case HARE,HEDGE->"sweet berries";
            case MOTH->"a torch or lantern";
            case FOX->"cod, salmon or rabbit";
            case MOSS->"a mushroom or blue orchid";
        };
    }
    public String study(){
        return switch(this){
            case STAG->"In taiga or cherry woods, creep up with an empty hand. Stand still while it watches you.";
            case HARE->"Hold sweet berries in the snow. Stay still and let the hare hop within six blocks.";
            case HEDGE->"Carry sweet berries through a meadow or forest. Let it uncurl so you can see the eyes.";
            case MOTH->"Try a forest at night. Hold a torch or lantern. Follow one glimmerwing under the light.";
            case FOX->"In the desert or badlands, show a cinderfox a fish or some rabbit. Give it room to settle.";
            case MOSS->"Find one in a swamp or jungle. Hold a mushroom or blue orchid. Wait until its neck is out.";
        };
    }
    public double phase(double t){
        double q=t/period+ordinal()*.169;
        return q-floor(q);
    }
    /** A short passage across the stage with two stops to breathe.
     * The copyist reaches the left end while the animal is there. */
    public record Act(double x,double y,double z,double yaw,double stride,double pace,
                      double rest,double trick,boolean small){}
    public Act act(double t,boolean restored){
        double u=phase(t),w=u*2*PI;
        double right=span(u,.111,.411,.612,.912);
        double rest=span(u,.908,.98,1.072,1.14)+span(u+1,.908,.98,1.072,1.14);
        double act=span(u,.39,.455,.565,.653);
        double x=-3.411+6.822*right;
        double z=-.51+.94*sin(w)*(.54+.46*abs(sin(w)));
        double yaw=PI*.5*(span(u,.043,.164,.326,.484)-span(u,.531,.658,.836,.96));
        double g=sin(w-.11);
        double fast=max(0,1-min(1,abs(cos(w-.08))*1.29));
        double pace=pow(fast,.647);
        double m=restored?1:.17;
        double bounce=0;
        double step=(u<.5?right:2-right)*(this==HARE?3:this==MOSS?6:4);
        switch(this){
            case HARE->bounce=.744*pow(max(0,sin(2*PI*step-.8)),1.13)*pace+.171*act;
            case MOTH->{
                x+=.59*sin(w*4);z+=.59*cos(w*3);
                bounce=2.646+.88*sin(w*3)+.271*sin(w*7)+act*1.348*m;
                yaw+=.716*sin(w*5);
            }
            case FOX->{
                yaw+=.32*sin(w*3);
                if(restored)bounce=1.163*span(u,.432,.482,.5,.564);
            }
            case STAG->yaw+=.183*g;
            case HEDGE->yaw+=restored?2*PI*span(u,.419,.536,.574,.681):0;
            case MOSS->{x*=.854;z+=.34*sin(w*2);}
        }
        return new Act(x,2+bounce,z,yaw,step,pace,rest,act*m,false);
    }
    /** The little one takes more steps to keep up. Both can turn
     * towards one another at a stop without retracing the same line. */
    public Act follow(double t){
        double u=phase(t),cycle=u*2*PI;
        var b=act(t-period*.079,true);
        double x=b.x()*.777+.166*cos(cycle*4);
        double z=1.024+.192*sin(cycle*3-.413);
        double shy=b.rest()-b.trick();
        double yaw=b.yaw()-.914*shy+.167*sin(cycle*6);
        double feet=b.stride()*1.5;
        double hop=b.pace()*max(0,sin(2*PI*feet-.63));
        double y=switch(this){
            case STAG->.142*hop;
            case FOX->.193*hop+.617*span(u,.506,.532,.559,.611);
            case HARE->.685*hop;
            case MOTH->1.824+.591*sin(5*cycle)+.302*cos(3*cycle);
            case HEDGE,MOSS->0;
        };
        if(this==MOTH)x+=.414*cos(cycle*5);
        if(this==HEDGE)yaw-=2*PI*span(phase(t-period*.079),.419,.536,.574,.681);
        return new Act(x,2+y,z,yaw,feet,b.pace(),b.rest(),b.trick()*.684,true);
    }
}
