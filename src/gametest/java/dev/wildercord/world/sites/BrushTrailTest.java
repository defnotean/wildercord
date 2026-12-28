package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** The three gate squares in full, with the actual wagons and citizens.
 * Follow the moving crew before a single page has been collected. */
public class BrushTrailTest extends CrewWalkTest {
    protected static final BlockPos CITY=new BlockPos(0,169,0);
    protected final UUID[] cast=new UUID[36];
    @Override protected int delay(boolean first){return first?72:19;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 64;}
    protected OathholdCitizen body(int i){return (OathholdCitizen)level.getEntity(cast[i-1]);}
    protected void gate(int i){
        switch(i){
            case 0->street("wood",-80,-960,79,-862,true);
            case 2->street("burr",-960,-80,-862,79,true);
            case 4->street("marsh",-80,862,79,959,true);
            default->throw new IllegalArgumentException();
        }
    }
    private static double wx(WildCamp c,double x,double z){
        return c.x+c.face.getStepZ()*x+c.face.getStepX()*z;
    }
    private static double wz(WildCamp c,double x,double z){
        return c.z-c.face.getStepX()*x+c.face.getStepZ()*z;
    }
    protected void look(String name,WildCamp c,double x,double y,double z,double u,double v,double w){
        view(name+"_"+c.slot(),wx(c,x,z),y,wz(c,x,z),wx(c,u,w),v,wz(c,u,w));
    }
    protected void arrive(WildCamp c){
        look("toward",c,6.72,7.52,7.63,0,4.73,0);
        var a=c.point(0,1,4);
        loaded(a.getX(),1,a.getZ());
        client.waitFor(mc->Playbill.watching(mc.player)!=null,199);
        server(()->{
            check(level.getBlockState(CITY.offset(a)).is(Blocks.CHISELED_TUFF),"seal "+c);
            check(level.getBlockState(CITY.offset(c.point(0,2,2))).is(Blocks.CARTOGRAPHY_TABLE),"desk "+c);
            if(c.raised())for(int i=-4;i<=4;i++)for(int j=-2;j<=1;j++){
                var b=CITY.offset(c.point(i,2,j));
                check(level.getBlockState(b).isSolid() && level.getBlockState(b.above()).isAir(),"stage "+c+" "+b);
            }
            var path=new CityFootpath(level,169,c.x-16,c.z-16,c.x+16,c.z+16).from(a.getX(),1,a.getZ());
            for(var f:FieldHand.ALL)if(f.camp()==c){
                var b=f.post();var mark=CITY.offset(b.lx(),b.ly(),b.lz());
                var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mark).inflate(7,5,7),m->m.fieldHand()==f);
                check(group.size()==1,"post "+f.name()+" count "+group.size());
                var actor=group.getFirst();
                check(actor.getName().getString().contains(f.name()) && mark.equals(actor.workplace()),f.name());
                path.steps(b.lx(),1,b.lz());
                int slot=f.id()-1;
                check(cast[slot]==null || cast[slot].equals(actor.getUUID()),"new actor "+f.name());
                cast[slot]=actor.getUUID();
            }
        });
    }
    protected void talk(FieldHand f,String name,int answer){
        meet(f.name(),name,m->m.fieldHand()==f);
        pick(answer);picture(name+"_reply");leave();
    }
    protected void arc(WildCamp c,long t,double u,boolean full){
        double v=sin(u*PI),side=cos(u*PI);
        var a=c.act(t,full);
        double x=.576*a.x()+3.738*side, z=6.872-3.271*v;
        double y=5.472-.938*v+(c==WildCamp.MOTH?1.22:0);
        double aim=c==WildCamp.STAG?1.475:c==WildCamp.MOTH?.136:.792;
        double ty=a.y()+aim+(c.raised()?1:0);
        angle(t,wx(c,x,z),y,wz(c,x,z),wx(c,a.x()*.923,a.z()),ty+.645*(1-v),wz(c,a.x()*.923,a.z()));
    }
    private void moving(WildCamp c){
        Vec3[] last=new Vec3[6];
        double[] walk=new double[6];
        roll("wild"+c.slot(),106,(i,t)->{
            for(int j=0;j<6;j++){
                var a=body(c.person(j));
                var p=a.position();
                check(abs(p.y-171)<.18,"feet "+a.getName().getString()+" "+p);
                if(last[j]!=null)walk[j]+=p.distanceTo(last[j]);
                last[j]=p;
            }
            arc(c,t,i/105.,false);
        });
        int active=0;
        for(double d:walk)if(d>.151)active++;
        System.out.println("BRUSH "+c+" moving "+active+" "+java.util.Arrays.toString(walk));
        check(active>=4,"still at "+c);
    }
    @Override protected void record(){
        for(var c:WildCamp.ALL){
            if(c.slot()%2==0)gate(c.slot());
            time(3318);
            arrive(c);
            look("foot",c,.357,3.627,6.729,0,4.138,-.174);
            look("stage",c,.189,5.379,7.54,0,5.467,-1);
            look("garden",c,-5.739,4.431,4.788,1,3.46,-.398);
            look("aisle",c,13.748,4.554,6.549,1,3.626,3.464);
            moving(c);
            talk(FieldHand.get(c.person(c.slot())),"travel_"+c.slot(),0);
            time(14936);
            look("dusk",c,-1.878,4.397,7.382,0,4.931,-.716);
        }
        talk(FieldHand.get(WildCamp.MOSS.person(3)),"satchel",2);
        client.waitFor(mc->SixPrints.read(mc.player).open(),93);
        server(()->{
            var b=SixPrints.read(user());
            check(b.pages().isEmpty() && b.choice()==WildCamp.MOSS,"commission");
        });
        System.out.println("BRUSH all 36 posts on foot, 6 moving gardens, a book from a scout");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            client.waitFor(mc->mc.player!=null && SixPrints.read(mc.player).open(),463);
            var host=opened.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->body(36)!=null,394);
            host.runOnServer(s->{
                for(int i=31;i<=36;i++)check(body(i).fieldHand()==FieldHand.get(i),"lost "+i);
                check(SixPrints.read(user()).choice()==WildCamp.MOSS,"new assignment");
            });
        }
    }
}
