package dev.wildercord.aura.world;

import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.ExchangeRead.*;
import static dev.wildercord.aura.world.FencingPass.*;
import static org.junit.jupiter.api.Assertions.*;

class FencingClothTest {
    private static final String[] SILK={"hem","cape","belt_ribbon","silk_knot","hanging_1","hanging_-1","linen_cuff_l"};
    private static FencingGround rug(){
        float[] tiles=new float[100];
        for(int x:new int[]{2,3,6,7})for(int z=2;z<=7;z++)tiles[x+10*z]=1;
        return new FencingGround(tiles);
    }

    @Test void aLowCatchGathersSilkInsteadOfMovingTheBladeOrTheFeet(){
        int lowered=0;
        var floors=new FencingGround[]{FencingGround.FLAT,rug()};
        for(int school=0;school<16;school++)for(int file:new int[]{12,14}){
            int code=new Decision(Turn.RISE,false,true).apply(OPEN|16|48<<7|42<<14);
            var pass=new FencingPass(school,file,code);
            var steel=SwordMesh.practice(school,3);
            for(var floor:floors)for(var beat:pass.beats()){
                if(beat.cue()!=Cue.CROSS && beat.reply().pose()!=FencingPass.PROP)continue;
                for(float dt:new float[]{-2,-.25F,0,.25F,2})for(boolean lead:new boolean[]{false,true}){
                    int seat=lead?pass.leader():pass.leader()^1;
                    float scale=SectCast.at(seat).height;
                    var m=pass.sample(beat.tick()+dt);
                    var p=FighterRig.pose(m,lead,scale,steel,true,floor);
                    var fit=FencerFit.school(p.joints());
                    var original=Map.copyOf(fit.angles());
                    var robe=new FencingCloth(seat,p.lift(),scale,m,lead,floor);
                    for(String part:SILK){
                        var fold=robe.gather(fit,part);
                        if(fold==null)continue;
                        assertEquals(1,fold.local().lengthSquared(),.001);
                        assertTrue(fold.length()>0 && fold.length()<=1);
                        assertTrue(fold.clearance()>=0,()->"cloth underfoot "+part+" "+seat+" "+beat.tick()+
                            " "+dt+" "+fold.clearance()+" at "+p.lift());
                        if(part.equals("hem") && seat==13 && p.lift()<-3){
                            assertTrue(fold.clearance()>1.5F);
                            assertTrue(fold.length()<.81F);
                            lowered++;
                        }
                    }
                    for(String part:new String[]{"body","arm_left","fore_left","arm_right","fore_right",
                            "hand_right","leg_left","leg_right","shin_left","shin_right","foot_left","foot_right"}){
                        assertEquals(original.get(part),fit.angles().get(part));
                    }
                    assertEquals(p.weapon(),FighterRig.pose(m,lead,scale,steel,false,floor).weapon());
                }
            }
        }
        assertTrue(lowered>0);
    }

    @Test void theRearBootDoesNotFollowTheBeltThroughTheFloor(){
        var floor=rug();
        var pass=new FencingPass(7,12,new Decision(Turn.RISE,false,true).apply(OPEN|16|48<<7|42<<14));
        int landed=0;
        for(var beat:pass.beats())if(beat.meet()!=null){
            float scale=SectCast.INNER.height;
            var m=pass.sample(beat.tick());
            var p=FighterRig.pose(m,false,scale,SwordMesh.practice(7,3),true,floor);
            var fit=FencerFit.school(p.joints());
            var robe=new FencingCloth(13,p.lift(),scale,m,false,floor);
            robe.gather(fit,"hem");
            for(int s:new int[]{-1,1}){
                String side=s>0?"right":"left";
                var a=fit.angles();
                var knee=new Quaternionf(a.get("leg_"+side)).mul(a.get("shin_"+side));
                var bearing=new Quaternionf(knee).mul(a.get("foot_"+side));
                var ankle=new Vector3f(1.79F*s,14.54F+p.lift(),0)
                    .add(fit.shifts().getOrDefault("leg_"+side,new Vector3f()))
                    .add(new Vector3f(0,-7.35F,0).rotate(a.get("leg_"+side)))
                    .add(new Vector3f(0,-5.73F,0).rotate(knee));
                for(float edge:new float[]{-1.57F,1.57F})for(float tip:new float[]{-2.96F,1.74F}){
                    var sole=new Vector3f(edge,-1.46F,tip).rotate(bearing).add(ankle);
                    float y=floor.height(m.x(false)+sole.x*scale,m.z(false)+sole.z*scale);
                    if(!Float.isFinite(y))continue;
                    float clearance=sole.y*scale-y;
                    assertTrue(clearance>-.06F,"boot under rug "+side+" at "+beat.tick()+" "+clearance);
                    if(clearance<.04F)landed++;
                }
            }
        }
        assertTrue(landed>0);
    }
}
