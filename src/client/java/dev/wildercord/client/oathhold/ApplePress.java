package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FruitFly;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.ButtonFolk;
import dev.wildercord.world.sites.oathhold.EighthTurn;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.client.oathhold.AppleHands.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.world.sites.oathhold.LentButton.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.client.oathhold.TurnedMetal.CANDLE;

/** Goods sit on permanent counters. A toss at the press is local
 * to the catcher. A flying gift out on the road can be seen by
 * anyone who sees the person making the throw. */
final class ApplePress {
    private ApplePress(){}
    private static final int[] SIDES={-1,1};

    static void throwsInFlight(LevelRenderContext c,Minecraft mc,Identifier mat){
        var camera=c.levelState().cameraRenderState;
        float p=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double now=mc.level.getGameTime()+p;
        for(var thrower:mc.level.players()){
            var a=FruitFly.flight(thrower);
            if(a==null || thrower.isSpectator() || thrower.isInvisible() || now<a.start() || now>a.start()+a.ticks())continue;
            var guest=mc.level.getEntity(a.who());
            if(guest==null || guest.isInvisible() || !guest.isAlive())continue;
            var from=thrower.getPosition(p).add(0,thrower.getEyeHeight()*.756,0);
            var to=guest.getPosition(p).add(0,guest.getEyeHeight()*.93,0);
            var at=a.at(from,to,now);
            if(at.distanceToSqr(camera.pos)>49*49 || !camera.cullFrustum.isVisible(new AABB(at,at).inflate(2)))continue;
            int coat=a.style()==COAT_GIFT?0xc72932:0x1663dc;
            double u=(now-a.start())/a.ticks();
            draw(c,mat,at.subtract(camera.pos),d->{
                for(int i=1;i<=9;i++){
                    double last=max(0,now-a.start()-i*.35);
                    var t=a.at(from,to,a.start()+last).subtract(at);
                    if(last<=0)break;
                    double w=.087-i*.007;
                    d.box(t.x,t.y-.031,t.z,w,w,w,i%3==0?GOLD:coat);
                }
                d.push(0,0,0).lean(.292*cos(u*PI*2)).yaw(u*PI*2).scale(.213);
                fruit(d,APPLE,true);
                d.push(0,1,0).scale(.506).lean(.181);
                cap(d,coat,true);
                d.pop();d.pop();
            });
        }
    }

    private static void draw(LevelRenderContext c,Identifier mat,Vec3 r,Consumer<FairPaint> paint){
        var s=c.poseStack();
        s.pushPose();
        s.translate(r.x,r.y,r.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(s,RenderTypes.entityCutout(mat),(pose,ink)->
            paint.accept(new FairPaint(pose,ink)));
        s.popPose();
    }
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos hub,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var level=mc.level;
        double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(level.getOverworldClockTime());
        var middle=hub.offset(X,0,Z);
        if(middle.closerToCenterThan(eye.pos,52) && level.hasChunkAt(middle)
            && level.getBlockState(middle).is(CHISELED_COPPER.waxed().weathered())){
            var q=toss(mc.player);
            var game=q!=null && q.heart().equals(middle)?q:null;
            var base=Vec3.atBottomCenterOf(middle.above());
            if(eye.cullFrustum.isVisible(new AABB(base,base).inflate(7,7,8)))
                draw(c,mat,base.subtract(eye.pos),d->{
                    d.stallLight(night);
                    vat(d,t);
                    if(game!=null)fall(d,t,game);
                    else{
                        d.push(0,.371+.053*sin(t*.111),0).yaw(t*.074).scale(.196);
                        fruit(d,APPLE,true);d.pop();
                        d.push(0,.027,0);
                        rim(d,0,.367,.04,.049,GOLD,12);
                        d.pop();
                    }
                });
            for(int bank:SIDES){
                var at=middle.offset(bank<0?1:28,0,-6);
                if(!level.hasChunkAt(at) || !at.closerToCenterThan(eye.pos,27)
                    || !level.getBlockState(at.above(3)).is(bank<0?WOOL.red():WOOL.lime()))continue;
                draw(c,mat,Vec3.atBottomCenterOf(at.above(3)).subtract(eye.pos),d->{
                    d.stallLight(night);
                    for(int i=-2;i<=2;i++)for(int j=0;j<=1;j++){
                        d.push(.536*i+.146*j,.223,(j==0?.662:1.107)).yaw(i*2.33).scale(.243);
                        fruit(d,(i+j+bank)%3==0?TART:APPLE,true);
                        d.pop();
                    }
                });
            }
        }
        var tree=hub.offset(ButtonFolk.TREE_X,0,ButtonFolk.TREE_Z);
        if(tree.closerToCenterThan(eye.pos,48) && level.hasChunkAt(tree) &&
            level.getBlockState(tree.above(13)).is(GOLD_BLOCK) && level.getBlockState(tree.above(14)).is(OCHRE_FROGLIGHT)){
            var base=Vec3.atBottomCenterOf(tree.above());
            var dance=EighthTurn.circle(mc.player);
            var turn=dance!=null && dance.centre().equals(tree)?dance:null;
            boolean close=tree.closerToCenterThan(eye.pos,22);
            if(eye.cullFrustum.isVisible(new AABB(base,base).inflate(8,9,8)))
                draw(c,mat,base.subtract(eye.pos),d->Maypole.around(d,t,night,close,turn));
        }
        for(int sign:SIDES){
            var pos=hub.offset(31*sign,6,143);
            if(!pos.closerToCenterThan(eye.pos,44) || !level.hasChunkAt(pos) ||
                !level.getBlockState(pos).is(sign<0?DYED_TERRACOTTA.red():STRIPPED_DARK_OAK_LOG))continue;
            var at=Vec3.atCenterOf(pos).add(0,0,.519);
            if(eye.pos.z<at.z-.1 || !eye.cullFrustum.isVisible(new AABB(at,at).inflate(5,8,1)))continue;
            draw(c,mat,at.subtract(eye.pos),d->{
                d.stallLight(night);
                if(sign<0){
                    for(int i=0;i<6;i++)button(d,0,i,0,i>0);
                }else{
                    button(d,0,2,0,true);
                    d.push(0,2,0);
                    Maypole.feather(d,t);
                    d.pop();
                }
            });
        }
    }

    private static void button(FairPaint d,double x,double y,double z,boolean sewn){
        d.push(x,y,z).tip(PI/2);
        turn(d,10,OXIDE,.013,.45,.017,.02);
        if(sewn){
            turn(d,10,COPPER,.019,.443,.133,.397,.151,.01);
            rim(d,.154,.343,.042,.045,CANDLE,10);
            for(int a:SIDES)for(int b:SIDES)d.box(a*.107,.158,b*.107,.091,.027,.096,DARK);
        }else{
            rim(d,.036,.317,.047,.047,SILK,12);
            d.box(0,.036,0,.105,.057,.482,STEEL);
        }
        d.pop();
    }

    private static void vat(FairPaint d,double t){
        d.push(0,0,5.);
        double fall=.5+.5*cos(t*PI/61);
        d.box(0,1.683,.373,.296,.329,.641,COPPER);
        d.box(0,1.582,0,.362,.284,.378,OXIDE);
        d.box(0,1.45,0,.272,.13,.264,COPPER);
        double r=.036+.056*fall;
        d.box(0,.925,0,r,.971,r,CANDLE);
        turn(d,12,0xf3a124,.35,.286,.425+.07*fall,.309,.429+.07*fall,.01);
        d.push(0,2.731,-.286).tip(-PI/2).yaw(t*.024);
        rim(d,0,1.048,.155,.108,OXIDE,20);
        rim(d,.054,1.067,.064,.047,GOLD,20);
        for(int j=0;j<4;j++){
            d.push(0,0,0).yaw(PI*j/4);
            d.box(0,0,0,.093,.148,2.083,COPPER);
            d.pop();
        }
        turn(d,9,STEEL,-.997,.178,.088,.216,.239,.131,.24,.001);
        turn(d,9,CANDLE,.244,.112,.27,.014);
        d.box(.966,.12,0,.181,.473,.183,GOLD);
        d.pop();
        d.pop();
        for(int s:SIDES){
            d.push(s*3,1.041,5);
            turn(d,12,OXIDE,-.222,.318,-.213,.424,.114,.543,.119,.056);
            rim(d,.136,.498,.073,.057,COPPER,12);
            for(int k=0;k<6;k++){
                d.push(.286*sin(k*PI/3),.151,.286*cos(k*PI/3)).yaw(k*2.41).scale(.159);
                fruit(d,k%2==0?APPLE:TART,true);
                d.pop();
            }
            d.push(0,.357,0).scale(.167);
            fruit(d,APPLE,true);d.pop();
            d.pop();
        }
    }

    private static void fall(FairPaint d,double t,Toss q){
        double elapsed=t-q.start();
        int i=(int)clamp(floor(elapsed/SPAN),0,APPLES-1);
        double phase=elapsed-i*SPAN;
        double u=clamp(phase/FLIGHT,0,1),x=q.lane(i);
        boolean caught=q.caught(i);
        double pulse=(1+sin(t*.37))*.5;
        int signal=caught?0x7dffbd:u<.74?CANDLE:0xffb941;
        for(int j=0;j<APPLES;j++){
            d.push((j-3)*.513,3.927,4.89).scale(.183);
            if(q.caught(j))fruit(d,APPLE,true);
            else{
                d.tip(PI/2);
                rim(d,0,.837,.16,.131,j==i?GOLD:OXIDE,9);
            }
            d.pop();
        }
        double spread=.748+.192*pulse;
        for(int k=0;k<12;k++){
            d.push(x,.031,0).yaw(k*PI/6);
            d.box(0,0,spread,.256,.031,.092,signal);
            d.pop();
        }
        // The arch is visible across the road from eye height even
        // when the smaller mark is directly under the player's feet.
        for(int side:SIDES){
            for(int k=0;k<6;k++){
                double a=(t*.037+k/6.)%1;
                d.push(x+side*(.858-.353*a),.097+a*(1.423+.53*pulse),1.619).lean(side*.681);
                d.box(0,0,0,.129,.229,.088,signal);
                d.pop();
            }
            d.push(x+.78*side,.084,1.44).lean(side*.282);
            d.box(0,.153,0,.191,.617,.104,OXIDE);
            d.pop();
        }
        if(!caught){
            double sx=(i%2==0?3:-3);
            double fade=phase<0?.9+.12*cos(t*.258):phase<=FLIGHT?1:max(.02,1-(phase-FLIGHT)*.115);
            d.push(sx+(x-sx)*u,1.433-u*1.092+12.11*u*(1-u),5.037*(1-u)).lean(u*5.298).yaw(t*.272).scale(.32*fade);
            fruit(d,APPLE,true);
            d.pop();
        }else{
            for(int k=0;k<9;k++){
                double r=PI*k*2/9;
                d.box(x+cos(r)*.919,.727+sin(r)*.769+.03*(phase-40),1.239,.102,.105,.104,signal);
            }
        }
    }
}
