package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.MoonScale;
import dev.wildercord.world.sites.oathhold.MoonThief;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.Vec3;

/** The finch swings its light when its fish clears the water. The
 * other pond loses petals. The same little fish follows a real cast. */
final class KoiPool {
    private KoiPool(){}
    private static final int LEAF=0x73cd49,BLOOM=0xff759f,ROSE=0xfc345b,OSTRICH=0xffae61,NUT=0x97332e;
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var l=mc.level;
        double x=home.getX()+MoonScale.X+.5,y=home.getY(),z=home.getZ()+.5;
        if(abs(x-eye.pos.x)>59 || abs(z-eye.pos.z)>104)return;
        var a=MoonThief.read(mc.player);
        double t=l.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(int s:SIDE){
            double south=z+s*MoonScale.Z,dist=eye.pos.distanceToSqr(x,y+4,south);
            if(dist>=58*58 || !eye.cullFrustum.isVisible(new AABB(x-5,y+1,south-4,x+5,y+10,south+4)))continue;
            var cup=home.offset(MoonScale.cup(s));
            if(!l.getChunkSource().hasChunk(cup.getX()>>4,cup.getZ()>>4) ||
                !l.getBlockState(cup).is(Blocks.CHISELED_COPPER.waxed().exposed()))continue;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x-eye.pos.x,y-eye.pos.y,south-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(s>0?0:PI);
                pool(d,s,t,a.heard(s),a.both() && a.side()==s,dist<18*18?2:dist<31*31?1:0);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void line(LevelRenderContext c,Minecraft mc,Identifier mat){
        var p=mc.player;
        if(p.fishing==null || !p.fishing.isAlive() || p.fishing.getHookedIn()!=null)return;
        var a=MoonThief.read(p);
        if(!a.active())return;
        float delta=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var l=mc.level;
        var eye=c.levelState().cameraRenderState.pos;
        Vec3 b=p.fishing.getPosition(delta);
        if(b.distanceToSqr(eye)>46*46 || p.fishing.tickCount<6)return;
        var wet=BlockPos.containing(b.x,b.y-.21,b.z);
        if(!l.getFluidState(wet).is(FluidTags.WATER))return;
        double t=l.getGameTime()+delta,phase=t*.067*a.side();
        double x=b.x+1.051*sin(phase),z=b.z+1.051*cos(phase);
        // On a cast close to shore, stay under the float rather
        // than letting the carp swim into the bank.
        double r=l.getFluidState(BlockPos.containing(x,b.y-.23,z)).is(FluidTags.WATER)?1.051:.41;
        double high=b.y+.029+.083*sin(phase*2);
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(b.x-eye.x,high-eye.y,b.z-eye.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.push(0,0,0).yaw(phase);
            d.push(0,0,r).yaw(a.side()*PI*.5).tip(-a.side()*.179*cos(2*phase)).scale(.943+.089*a.waters().size());
            MoonCarp.model(d,a.side(),0,t,2,a.waters().size(),a.sung());
            d.pop();
            if(a.duet()){
                d.push(0,0,0).yaw(-a.side()*(2.783+.37*cos(phase)));
                d.push(0,.01+.044*cos(4*phase),r*.806).yaw(a.side()*PI*.5).tip(.23*sin(3*phase)).scale(.831);
                MoonCarp.model(d,-a.side(),0,t+19.811,2,0,false);
                d.pop();d.pop();
            }
            for(int i=0;i<a.waters().size();i++){
                d.push(0,0,0).yaw(-a.side()*(1.327+.278*i));
                glint(d,0,.142+.044*sin(i+phase*2),r,.115-i*.014,i%2==0?LIGHT:JADE);
                d.pop();
            }
            d.pop();
        });
        stack.popPose();
    }
    static void pool(FairPaint d,int s,double t,boolean read,boolean chosen,int k){
        d.preserveFaces();
        glow(d);
        double q=2*PI*MoonScale.phase(s,0,t);
        double fly=MoonScale.lift(s,0,t);
        int ink=s<0?JADE:BLOOM,light=read?LIGHT:ink;
        d.push(0,5.16,-2.27);
        halo(d,2.619,.247,k==0?16:36);
        if(k>0)halo(d,2.946,.071,32);
        for(int i=0;i<12;i++){
            d.push(0,0,.101).lean(i*PI/6);
            shard(d,i%3==0?light:HONEY,BRASS,0,2.397,0,0,3.151,.068,i%3==0?.33:.17,.129,k>1);
            if(k>0 && ((i&1)==0 || chosen))glint(d,.41,2.651,.14,.059+.17*pow(.5+.5*cos(q-i*PI/6),6),light);
            d.pop();
        }
        if(s<0)finch(d,t,fly,k);
        else tree(d,t,fly,k);
        d.pop();
        // Copper embroidery lies flush with the playable spot.
        d.push(0,2.029,3);
        turn(d,12,light,-.022,.442,.031,.43,.064,.366,.053,.309,-.023,.302);
        for(int dir:SIDE){
            shard(d,light,BRASS,dir*.134,.028,0,dir*.867,.027,.005,.169,.056,k>0);
            shard(d,ink,GOLD,dir*.108,.016,.918,dir*.424,.016,1.236,.14,.058,k>0);
        }
        d.pop();
        if(k==0)return;
        for(int i=MoonScale.size(s)-1;i>=0;i--){
            MoonCarp.swim(d,s,i,t,k);
            Vec3 f=MoonScale.fish(s,i,t);
            if(f.y>1.991 && k>1){
                double r=.122+.337*(f.y-1.9);
                d.push(f.x,1.916,f.z);
                turn(d,14,i==0?0x91f9ff:SILK,0,r,.021,r,.026,r-.049,0,r-.049);
                for(int j=0;j<6;j++){
                    d.push(0,0,0).yaw(j*PI/3+t*.039);
                    glint(d,0,.186+.14*cos(5*q+j),r+.118,.066,JADE);
                    d.pop();
                }
                d.pop();
            }
            if(i==0)glint(d,f.x,f.y+.483,f.z,.15+.061*cos(t*.291),LIGHT);
        }
        for(int dir:SIDE){
            lily(d,dir*3.584,dir*1.159,t+17*dir,k);
            if(k>1)lily(d,dir*3.95,-dir*1.05,t-37*dir,k);
        }
    }
    private static void lily(FairPaint d,double x,double z,double t,int k){
        d.push(x,1.916+.018*cos(t*.076),z).yaw(t*.009).scale(.89+.123*sin(x));
        turn(d,7,MOSS,-.039,.368,-.005,.376,.014,.31,.026,0);
        for(int i=0;i<(k>1?7:4);i++){
            d.push(0,.016,0).yaw(i*2*PI/(k>1?7:4));
            plume(d,BLOOM,SILK,0,0,0,.213,.209+.039*cos(i+t*.041),0,.154,.1,false);
            d.pop();
        }
        d.box(0,.167,0,.171,.146,.196,CANDLE);
        d.pop();
    }
    static void finch(FairPaint d,double t,double fly,int k){
        double wind=sin(t*.067);
        d.push(-.561,.067+.098*wind+.119*fly,.481).lean(.049*wind);
        for(int i=0;i<4;i++){
            plume(d,i==2?FIRE:PEACOCK,GOLD,-.3,-.039,.093,-1.02-.234*i,-1.818+.419*i+.08*wind,.223,.401,.32,k>0);
        }
        d.push(0,0,0).lean(.521);
        oval(d,HONEY,0,0,0,.749,1.011,.511,12);
        oval(d,OSTRICH,.148,-.242,.244,.63,.734,.382,8);
        d.pop();
        d.push(.682,.549,.14).lean(-.13*wind-.154*fly);
        oval(d,PEACOCK,0,0,0,.658,.691,.473,12);
        oval(d,SILK,.198,-.146,.303,.529,.397,.184,9);
        shard(d,FIRE,GOLD,.434,.017,.164,1.083,-.163,.172,.322,.333,k>0);
        oval(d,HONEY,.161,.088,.457,.161,.161,.087,8);
        oval(d,LEAD,.181,.105,.513,.108,.11,.058,7);
        d.box(.217,.155,.574,.051,.067,.032,0xffffff);
        for(int i=0;i<3;i++)plume(d,i==1?CORAL:JADE,HONEY,-.125,.354,.09,-.213-i*.361,1.367-.218*i,.12,.35,.29,k==2);
        d.pop();
        d.push(.124,.027,.594).lean(-.071*wind-.26*fly);
        for(int i=0;i<6;i++){
            plume(d,i==0?JADE:i%2==1?PEACOCK:BLUE,HONEY,0,-.224,.015*i,-1.691+.22*i,1.398-.407*i,.066*i,
                .551,.309,k>0);
        }
        oval(d,PEACOCK,-.084,.124,.221,.424,.333,.212,8);
        d.pop();
        d.push(1.569,.412,.361).lean(.138*sin(.076*t-.41)+fly*.18);
        bend(d,HONEY,.045,0,0,0,0,-.646,0);
        turn(d,8,GOLD,-.817,.189,-.632,.308,-.612,.122,-.536,.061);
        turn(d,8,LIGHT,-1.572,.173,-1.23,.424,-.971,.424,-.763,.191);
        for(int i=0;i<6;i++){
            d.push(0,0,0).yaw(i*PI/3);
            bend(d,RIM,.046,0,-1.583,.221,0,-1.23,.431,0,-.971,.431,0,-.767,.236);
            d.pop();
        }
        turn(d,8,COPPER,-1.66,0,-1.566,.286,-1.5,.264);
        tassel(d,CORAL,0,-1.615,0,.491,.096*wind);
        d.pop();d.pop();
    }
    static void tree(FairPaint d,double t,double fly,int k){
        double wind=sin(.068*t);
        stem(d,NUT,.73,7,-1.454,-1.94,.39,.193,-1.718,-1.11,.43,.156,-1.147,.051,.417,.152,
            -1.228,1.178,.361,.132,.038,1.757,.39,.09,1.356,1.536,.437,.037,1.826,.964,.51,.01);
        stem(d,COPPER,.84,6,-1.311,.54,.404,.123,-.312,.918,.442,.07,.015,.532,.499,.052);
        for(int i=0;i<5;i++){
            double x=i<2?-1.151:i==2?-.634:i==3?.411:1.419;
            double y=i<2?.433+.611*i:1.656-.116*(i-3);
            int dir=i%2==0?1:-1;
            plume(d,i%2==0?LEAF:MOSS,GOLD,x,y,.477,x+.912*dir,y+.373+.074*wind,.52,.528,.167,k>0);
            oval(d,BLOOM,x,y,.623,.214,.189,.122,6);
            glint(d,x,y,.776,.124,LIGHT);
        }
        d.push(.01,.648,.733).lean(.136*wind-.21*fly);
        for(int dir:SIDE)plume(d,LEAF,MOSS,0,0,.021,dir*1.069,.191+.089*wind,.348,.581,-.296,k>0);
        d.push(0,-1.186,0).lean(-.101);
        oval(d,ROSE,.535,.128,0,.848,.934,.713,12);
        oval(d,OSTRICH,-.38,.053,.088,.927,.962,.754,12);
        stem(d,BLOOM,.86,9,.936,.464,0,.327,.316,-.267,.065,.855,-.07,-1.178,.089,.05);
        stem(d,SILK,.6,6,-.013,.848,.433,.038,.138,.344,.739,.049,.05,-.332,.853,.037,-.09,-.963,.321,.014);
        glint(d,-.624,.46,.773,.253+.039*wind,LIGHT);
        d.pop();d.pop();
        if(k>0)for(int i=0;i<7;i++){
            double v=t/134+i*.143;
            v-=floor(v);
            double x=(1.17+.37*i%1.06)*(i%2==1?1:-1)+.21*sin(v*9+i);
            d.push(x,1.479-4.377*v,1.272+.394*cos(i)).lean(v*13);
            plume(d,BLOOM,LIGHT,0,0,0,0,.316,.131,.184,.19,false);
            d.pop();
        }
    }
}
