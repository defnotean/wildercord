package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RailLessonTest {
    static AABB body(double x,double y,double z,double height){
        return new AABB(x-.3,y,z-.3,x+.3,y+height,z+.3);
    }
    static int cuts(RailLesson form,AABB box){
        int n=0;
        for(int i=form.hit-3;i<=form.hit+7;i++)if(form.touched(i,Vec3.ZERO,box))n++;
        return n;
    }
    private static void safe(RailLesson f,double dx,double dz){
        int hits=cuts(f,body(dx,0,dz,1.8));
        assertTrue(hits>=1,()->f+" missed the shirt at "+dx+","+dz);
        double low=f.action==RailLesson.Cut.JUMP?.52:0;
        if(f.side<0){
            assertEquals(0,cuts(f,body(dx,low,dz,low==0?1.5:1.8)),f.toString());
            assertTrue(cuts(f,body(dx,low==0?.82:0,dz,low==0?1.8:1.5))>0,f.toString());
        }else{
            assertTrue(cuts(f,body(dx,0,dz,1.5))>0,f.toString());
            for(int s:new int[]{-1,1})
                assertEquals(0,cuts(f,body(s*1.075+dx,0,dz,1.8)),f+" side "+s);
        }
    }
    @Test void duckJumpOrStep(){
        for(var f:RailLesson.values())
            for(double dz:new double[]{-.29,0,.29})for(double dx:new double[]{-.29,0,.29})safe(f,dx,dz);
    }
    @Test void sameMotionNearTheWorldBorder(){
        Vec3 mark=new Vec3(-29318740.5,137,29000000.5);
        for(var f:RailLesson.values())for(int n=0;n<=RailLesson.LENGTH;n++){
            for(double dx:new double[]{-1.41,0,1.41}){
                var box=body(dx,0,0,1.8);
                assertEquals(f.touched(n,Vec3.ZERO,box),f.touched(n,mark,box.move(mark)));
                if(Math.abs(n-f.hit)>7)assertFalse(f.touched(n,Vec3.ZERO,box));
            }
        }
    }
    @Test void startsBeforeTheLoadAndComesBackToGuard(){
        for(int side:new int[]{-1,1}){
            var set=new java.util.HashSet<RailLesson>();
            for(long offset:new long[]{-150,1L<<34})for(int t=0;t<4*RailLesson.LENGTH;t++){
                long now=offset+t;
                long first=RailLesson.first(side,now);
                assertTrue(first>=now-3 && first<now+RailLesson.LENGTH);
                var f=RailLesson.frame(side,first);
                assertEquals(0,f.age());
                assertEquals(side,f.form().side);
                var prev=RailLesson.frame(side,first-1);
                assertEquals(RailLesson.LENGTH-1,prev.age());
                set.add(f.form());
                assertTrue(f.form().weapon(0).equals(prev.form().weapon(RailLesson.LENGTH),1E-5F));
            }
            assertEquals(4,set.size());
        }
    }
    @Test void theVisibleWeaponIsExactlyTheSweptOne(){
        var stage=body(0,0,0,1.8).inflate(.29,0,.29);
        for(var f:RailLesson.values()){
            org.joml.Vector3f last=null;
            int tags=0;
            for(int i=0;i<=RailLesson.LENGTH*8;i++){
                float age=i/8F;
                var m=f.sample(age);
                var a=f.weapon(age);
                var view=new org.joml.Matrix4f().scaling(f.side/16F,1/16F,f.side/16F)
                    .translate(m.x(true),0,m.z(true)).scale(f.height).mul(f.pose(m,true).weapon());
                assertTrue(a.equals(view,1E-5F));
                var tip=a.transformPosition(f.sword.centerline(f.sword.reach()));
                String at=f+" at "+age;
                assertTrue(last==null || last.distance(tip)<.52,at+" jumped");
                assertTrue(f.sword.lowest(a)>=0,at+" below boards");
                last=tip;
                var snapshot=new dev.wildercord.aura.world.BladeSweep(f.sword,java.util.List.of(view),f.height);
                if(!snapshot.hits(Vec3.ZERO,stage))continue;
                tags++;
                int tick=(i+7)/8;
                assertTrue(f.touched(tick,Vec3.ZERO,stage),at+" outside sweep");
            }
            assertTrue(tags>0,f.toString());
        }
    }
}