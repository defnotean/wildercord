package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.RoadCompany;
import dev.wildercord.client.trials.BedrockGeoRig;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** One grounded cloth per host. No display mobs, free drops, changed blocks
 * or objects following a wandering hand. The meal clock starts when the
 * guest agrees to share the two ingredients. */
public final class RoadLunch {
    private RoadLunch(){}
    private record Table(double dx,double dy,double dz,int dye,float elapsed){}
    private static final RenderStateDataKey<Table> PLACE=RenderStateDataKey.create(()->"wildercord:road_lunch");
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final int CREAM=0xffe8bc,RED=0xc92e32,RYE=0x8c3c25,INK=0x30223b;
    private static final int[] CLOTH={0x28456c,0x842939,0x23615b,0x63376d,0x355738};
    private static final int[] BOTH={-1,1};

    public static void extract(LivingEntity actor,LivingEntityRenderState state){
        RoadBites.capture(actor,state);
        var lunch=RoadCompany.lunch(actor);
        if(lunch==null || actor.isSleeping() || state.distanceToCameraSq>18*18)return;
        var p=lunch.patch();
        if(!p.closerToCenterThan(actor.position(),3) || !actor.level().getBlockState(p).isAir())return;
        int cloth=CLOTH[Math.floorMod(actor.getUUID().hashCode(),CLOTH.length)];
        float elapsed=lunch.served()<0?-1:(float)(actor.level().getGameTime()-lunch.served())
                +state.ageInTicks-(int)state.ageInTicks;
        state.setData(PLACE,new Table(p.getX()+.5-state.x,p.getY()-state.y,p.getZ()+.5-state.z,cloth,elapsed));
    }

    public static boolean submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector sink,BedrockGeoRig mesh,
                                 Identifier skin,String base,float age,int palette,int light,int overlay){
        return RoadBites.submit(v,stack,sink,mesh,skin,base,age,palette,light,overlay);
    }

    public static void draw(LivingEntityRenderState state,PoseStack stack,SubmitNodeCollector sink){
        var table=state.getData(PLACE);
        if(table==null)return;
        boolean fine=state.distanceToCameraSq<8*8;
        int light=state.lightCoords;
        sink.order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.lit(light);
            double pack=ease((table.elapsed-94)/14);
            d.push(table.dx,table.dy+.005,table.dz).scale(1-.98*pack,1-.88*pack,1-.98*pack);
            cloth(d,table.dye,fine);
            d.push(0,.021,0);
            for(int s:BOTH)cup(d,s,fine);
            // The two portions disappear on separate beats of the meal.
            d.push(0,0,.017);
            turn(d,10,RYE,0,.162,.024,.219,.042,.231);
            turn(d,10,CREAM,.042,.231,.052,.212,.033,.161,.033,0);
            if(table.elapsed>=0){
                double spread=ease(table.elapsed/11);
                double fruit=spread*(1-ease((table.elapsed-29)/11));
                if(fruit>.01)apple(d,.081,.034,-.063,fruit,fine);
                double bread=spread*(1-ease((table.elapsed-74)/13));
                if(bread>.01)SupperWare.loaf(d,-.036,.046,.065,.604*bread,-.46,fine);
                if(fine)for(int i=0;i<6;i++){
                    double u=i*2.171;
                    d.box(.123*sin(u),.038,.142*cos(u),.021,.012,.017,i%2==0?GOLD:RYE);
                }
            }
            d.pop();
            d.pop();
            d.pop();
        });
    }

    static double ease(double n){
        double u=max(0,min(1,n));
        return u*u*(3-2*u);
    }

    private static void cloth(FairPaint d,int dye,boolean fine){
        d.box(0,.006,0,.947,.012,.858,INK);
        d.box(0,.013,0,.932,.009,.848,dye);
        for(int s:BOTH){
            d.box(s*.396,.017,0,.023,.005,.833,CREAM);
            d.box(0,.018,s*.361,.923,.005,.018,CREAM);
            if(fine)for(int i=-6;i<=6;i++){
                int ink=(i&1)==0?GOLD:CREAM;
                d.box(i*.068,.019,s*.407,.037,.006,.027,ink);
                d.box(s*.458,.011,i*.063,.063,.013,.031,ink);
            }
        }
    }

    private static void cup(FairPaint d,int side,boolean fine){
        d.push(side*.304,0,-side*.173).yaw(-side*.32);
        int glaze=side>0?0x528e9a:0x994333;
        turn(d,8,glaze,0,.041,.031,.067,.107,.072,.126,.081);
        turn(d,8,CREAM,.126,.081,.13,.071,.104,.063);
        turn(d,8,0x67251c,.105,.065,.105,0);
        if(fine){
            rim(d,.083,.074,.012,.003,GOLD,8);
            bend(d,CREAM,.013,side*.068,.098,0,side*.111,.102,0,
                    side*.116,.058,0,side*.064,.041,0);
        }
        d.pop();
    }

    private static void apple(FairPaint d,double x,double y,double z,double size,boolean fine){
        d.push(x,y,z).scale(size);
        oval(d,RED,0,.077,0,.088,.083,.081,7);
        if(fine){
            d.box(.012,.161,0,.014,.054,.018,RYE);
            d.push(.044,.181,0).lean(.42);
            d.box(0,0,0,.066,.012,.031,0x71b134);
            d.pop();
            d.box(-.036,.113,-.069,.027,.032,.014,0xff9b63);
        }
        d.pop();
    }
}
