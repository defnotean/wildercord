package dev.wildercord.aura.world;

import dev.wildercord.aura.world.OathForm.House;
import java.util.List;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KnightPassTest {
    private OathSteel rig(House house,boolean shield){
        return new OathSteel("overhaul",house.model,i->"yard",
            Map.of(1,shield?List.of("edge","board"):List.of("edge")));
    }
    private Vec3 spot(KnightPass.Mark m,OathSteel gear,String part,float age,float rise,float length){
        var q=gear.joint(1,part,m.yaw(),age/20).transformPosition(0,rise,-length,new Vector3f());
        return new Vec3(m.x()+q.x,q.y,m.z()+q.z);
    }
    @Test void bothActorsMeetAtEachWitness(){
        for(var lead:List.of(House.CHAMPION,House.FALCON)){
            var pass=KnightPass.of(lead);
            assertSame(pass,KnightPass.of(pass.reply()));
            var a=rig(lead,false);
            var b=rig(pass.reply(),true);
            int last=-1,rings=0,hooks=0;
            for(var hit:pass.touches()){
                int t=hit.tick();
                assertTrue(t>last);
                last=t;
                if(hit.ring())rings++;
                if(hit.hook()!=0)hooks++;
                var x=spot(pass.mark(lead,t),a,"edge",t,hit.hook(),hit.depth());
                var z=spot(pass.mark(pass.reply(),t),b,hit.part(),t,0,hit.reach());
                assertEquals(0,x.distanceTo(hit.point()),.002,lead+" "+t+" "+x+" "+hit.point());
                assertEquals(0,z.distanceTo(hit.point()),.002,pass.reply()+" "+t);
                assertEquals(0,x.distanceTo(z),.002,lead+" cross at "+t);
                assertTrue(pass.flash(t)==1 || !hit.ring());
            }
            assertEquals(lead==House.FALCON?7:6,rings);
            assertEquals(lead==House.FALCON?3:0,hooks);
        }
    }

    @Test void stayOnTheSandAndReturnToTheSameStations(){
        for(var house:House.values()){
            var pass=KnightPass.of(house);
            var last=pass.mark(house,0);
            assertEquals(last,pass.mark(house,pass.duration()));
            int time=-1;
            for(var step:pass.steps()){
                assertTrue(time<step.tick());
                time=step.tick();
            }
            for(int t=1;t<=pass.duration();t++){
                var m=pass.mark(house,t);
                assertTrue(Math.abs(m.z())<3.1 && Math.abs(m.x())<8.2);
                assertTrue(Math.abs(m.yaw()-last.yaw())<7);
                assertTrue(Math.hypot(m.x()-last.x(),m.z()-last.z())<.46);
                last=m;
            }
        }
    }

    @Test void steelClearsTheOtherBreastplateBetweenCrossings(){
        for(var lead:House.values()){
            var pass=KnightPass.of(lead);
            var gear=rig(lead,false);
            var other=lead==pass.lead()?pass.reply():pass.lead();
            int length=switch(lead){
                case CHAMPION,FALCON -> 62;
                case BASTION -> 23;
                case MARSHAL -> 45;
            };
            for(int t=0;t<=pass.duration();t++){
                var a=pass.mark(lead,t);
                var b=pass.mark(other,t);
                for(int d=12;d<=length;d+=2){
                    var tip=spot(a,gear,"edge",t,0,d);
                    if(tip.y>.6 && tip.y<2.31){
                        double gap=Math.hypot(tip.x-b.x(),tip.z-b.z());
                        assertTrue(gap>.60,lead+" at tick "+t+" steel "+d+" clearance "+gap);
                    }
                }
            }
        }
    }
}
