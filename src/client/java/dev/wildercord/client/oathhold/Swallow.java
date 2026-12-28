package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.LanternRegister;
import dev.wildercord.world.sites.oathhold.MarinerChart;
import dev.wildercord.world.sites.oathhold.MarinerRoute;
import dev.wildercord.world.sites.oathhold.TwinWindows;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.client.oathhold.RegisterScreen.part;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** The little brass bird on the scroll flies to the same place in the
 * street. It is a bearing, not pathfinding through somebody's house. */
final class Swallow {
    private Swallow(){}
    static void init(){
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,Wildercord.id("register_swallow"),Swallow::bearing);
    }
    static double turn(double dx,double dz,double yaw){
        return Mth.wrapDegrees(toDegrees(atan2(-dx,dz))-yaw);
    }
    static String cue(double dx,int dy,double dz,double yaw){
        double d=hypot(dx,dz);
        if(d<4)return abs(dy)<=2?"Here":dy>0?"Up "+dy:"Down "+(-dy);
        double a=turn(dx,dz,yaw);
        String dir=abs(a)<12?"Ahead":abs(a)>145?"Behind":a>0?"Right":"Left";
        return dir+" "+round(d);
    }
    private static boolean reading(Minecraft mc){
        var p=mc.player;
        var h=dev.wildercord.world.sites.oathhold.CranePassage.guest(p);
        return h!=null && mc.level.getEntity(h.who()) instanceof dev.wildercord.aura.world.SectMember m &&
            m.lantern()!=0 && p.distanceToSqr(m)<49;
    }
    private static void bearing(GuiGraphicsExtractor g,DeltaTracker delta){
        var mc=Minecraft.getInstance();
        var p=mc.player;
        if(p==null || !p.isAlive() || p.isSpectator() || p.level().dimension()!=Level.OVERWORLD ||
                mc.gui.screen()!=null || mc.gui.hud.isHidden())return;
        var pin=LanternRegister.guide(p);
        if(pin==null || reading(mc))return;
        var dest=pin.at();
        var pos=p.getPosition(delta.getGameTimeDeltaPartialTick(false));
        double dx=dest.getX()+.5-pos.x,dz=dest.getZ()+.5-pos.z;
        int dy=dest.getY()-p.getBlockY();
        double course=p.getYRot();
        var text=cue(dx,dy,dz,course);
        int w=g.guiWidth();
        int y=6;
        int limit=min(w/2-56,w/4);
        int x=w/2+(int)round(hypot(dx,dz)<4?0:limit*clamp(turn(dx,dz,course)/72.,-1,1));
        int frame=p.tickCount/3%4;
        part(g,x-53,y,226,338,106,16);
        part(g,x-40,y-3,221+26*frame,305,25,20);
        int tw=mc.font.width(text);
        g.text(mc.font,text,x+11-tw/2,y+4,0xffffedc6,false);
    }

    static void submit(LevelRenderContext c,Minecraft mc,Identifier tex,double t){
        var pin=LanternRegister.guide(mc.player);
        if(pin==null || reading(mc))return;
        var cam=c.levelState().cameraRenderState;
        var target=Vec3.atCenterOf(pin.at()).add(0,2.27,0);
        var ray=target.subtract(cam.pos);
        double distance=ray.length();
        if(distance>72 || distance<.78 || !mc.level.hasChunkAt(pin.at()))return;
        var mark=MarinerChart.pin(LanternRegister.letters(mc.player));
        boolean crane=mark!=null && mark.route()==MarinerRoute.WINDOWS && mark.bird()==pin.story();
        boolean blue=crane && TwinWindows.blue(TwinWindows.score(mc.player));
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(ray.x+.276*sin(.09*t),ray.y+.193*cos(t*.117),ray.z+.276*cos(.09*t));
        c.submitNodeCollector().order(2).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(tex),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.push(0,0,0).yaw(t*.042).scale(.47+min(.89,.016*distance));
            if(crane){
                glow(d);
                d.scale(.42);
                RedCrown.fly(d,t*1.22,.083,0,blue);
            }else fly(d,t);
            d.pop();
        });
        stack.popPose();
    }
    static void fly(FairPaint d,double t){
        double beat=sin(t*.463);
        glow(d);
        oval(d,PEACOCK,0,0,0,.24,.214,.563,8);
        oval(d,SILK,0,-.099,.076,.204,.171,.431,8);
        oval(d,PEACOCK,0,.189,.374,.224,.22,.256,8);
        oval(d,VERMILION,0,.147,.518,.187,.16,.153,8);
        plume(d,BRASS,HONEY,0,.133,.537,0,.217,.942,.192,.175,false);
        for(int s:SIDE){
            oval(d,HONEY,.191*s,.218,.464,.051,.062,.06,6);
            oval(d,LEAD,.215*s,.226,.49,.043,.048,.041,6);
            d.push(.08*s,.043,.033).lean(s*(.273+.714*beat));
            for(int i=0;i<5;i++)plume(d,i<3?JADE:BLUE,HONEY,0,0,.047-i*.094,
                (1.036-.071*i)*s,.314-.078*i,.316-.276*i,.339,.139*s,true);
            d.pop();
            plume(d,BLUE,HONEY,.037*s,0,-.18,.584*s,.116+.162*beat,-1.164,.171,.113*s,true);
        }
        d.push(0,-.378,.219).lean(.162*beat);
        d.box(0,0,0,.411,.293,.113,BRASS);
        d.box(0,0,0,.376,.257,.138,LIGHT);
        d.box(0,0,0,.122,.123,.164,VERMILION);
        d.pop();
    }
}
