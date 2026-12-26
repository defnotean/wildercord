package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.CarpKite;
import dev.wildercord.world.sites.oathhold.FirstLaugh;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import static java.lang.Math.*;

/** The reel pulls up on one shoulder. The free hand and trailing leg
 * counterbalance it, with different weight on a crossing and a climb.
 * Compute the bridle and the player's arms from the same signed clock. */
public record KitePose(boolean sun,int side,float pull,float roll,float bank,float leg,float balance,double age) {
    public interface Access {
        void wildercord$kite(KitePose pose);
        KitePose wildercord$kite();
    }

    public static void extract(Avatar actor,AvatarRenderState state,float partial){
        ((Access)state).wildercord$kite(actor instanceof Player p?of(p,partial):null);
    }

    static KitePose of(Player p,float partial){
        long start=FirstLaugh.flight(p);
        if(start==0 || !p.isAlive() || p.isSpectator() || p.isPassenger() || p.isFallFlying())return null;
        double age=p.level().getGameTime()-abs(start)+1+partial;
        if(age<0 || age>320)return null;
        int s=p.getMainArm()==HumanoidArm.RIGHT?1:-1;
        if(p.getOffhandItem().getItem() instanceof CarpKite && !(p.getMainHandItem().getItem() instanceof CarpKite))s=-s;
        return at(age,start>0,s);
    }

    static KitePose at(double age,boolean sun,int side){
        double f=min(1,max(0,age/5));
        double tension=f*f*(3-2*f);
        double wave=sin(age*.17),ride=cos(age*.105),lift=exp(-pow((age-9)/5,2));
        double pitch=-.92-tension*(sun?1.944:1.56)+.085*wave-.108*lift;
        double twist=-.21-.067*ride;
        double lean=(.074+.049*wave+.064*lift)*tension;
        double split=(sun?.294:.512)+.093*ride+.336*lift;
        return new KitePose(sun,side,(float)pitch,(float)(side*twist),(float)(side*lean),
            (float)(tension*split),(float)(tension*(1.024+.234*wave+.294*lift)),age);
    }

    double height(){return 2.45+1.015*FairPaint.span(age,0,10,299,320);}
    double x(){return side*.3125+.63*cos(pull)*sin(roll);}
    double y(){return 1.375-.63*cos(pull)*cos(roll);}
    double z(){return .63*sin(pull);}

    public static boolean apply(PlayerModel m,AvatarRenderState state){
        var f=((Access)state).wildercord$kite();
        if(f==null || state.isUsingItem || state.isPassenger || state.isVisuallySwimming ||
            state.isFallFlying || state.isCrouching || state.swingAnimation>.001F)return false;
        var grip=f.side>0?m.rightArm:m.leftArm;
        var open=f.side>0?m.leftArm:m.rightArm;
        var high=f.side>0?m.leftLeg:m.rightLeg;
        var aft=f.side>0?m.rightLeg:m.leftLeg;
        grip.xRot=f.pull;
        grip.yRot=0;
        grip.zRot=f.roll;
        open.xRot=f.sun?.29F:.607F;
        open.yRot=.21F*f.side;
        open.zRot=-f.balance*f.side;
        high.xRot=-f.leg;
        high.zRot=-f.side*.153F;
        aft.xRot=f.sun?.147F:f.leg*1.241F;
        aft.zRot=f.side*.128F;
        m.body.zRot=f.bank;
        m.head.zRot=-f.bank*.81F;
        return true;
    }
}
