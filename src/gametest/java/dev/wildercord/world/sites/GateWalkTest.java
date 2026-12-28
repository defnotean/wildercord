package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** Pass all eight working gates. Test each bridge up to the curtain
 * walk on each side, including doors at a negative chunk boundary. */
public final class GateWalkTest extends FleetWalk {
    private Direction face;
    private boolean outer;
    private int x0,z0;

    private int x(int u,int v){return x0+u*face.getStepZ()+v*face.getStepX();}
    private int z(int u,int v){return z0-u*face.getStepX()+v*face.getStepZ();}
    private int step(int u,int y,int v){
        return path.steps(x(u,v),y,z(u,v));
    }
    private CityFootpath path;

    private void draw(OathholdCanvas c){
        for(int x=c.clipMinLx();x<=c.clipMaxLx();x++)for(int z=c.clipMinLz();z<=c.clipMaxLz();z++){
            var zone=OathholdOrigin.classify(x,z);
            if(zone==OathholdOrigin.Zone.INNER_MOAT || zone==OathholdOrigin.Zone.OUTER_MOAT ||
                OathholdTerrain.isHarborBasinWater(x,z)){
                c.fill(x,-7,z,x,-1,z,OathholdCanvas.WATER);
                c.set(x,0,z,OathholdCanvas.AIR);
            }
        }
        OathholdFortifications.build(c);
        OathholdInnerCore.build(c);
        OathholdGreatHall.build(c);
        OathholdAcropolisHalls.build(c);
        OathholdOuterLandmarks.build(c);
        OathholdOuterWards.build(c);
        OathholdPopulation.build(c);
    }

    private void walk(){
        int start=outer?31:25;
        path=new CityFootpath(level,169,x0-35,z0-35,x0+35,z0+35).from(x(0,start),0,z(0,start));
        for(int u=-5;u<=5;u++){
            for(int v=0;v<start;v++){
                int h=outer || v<7?1:v<11?v-5:v<20?5:25-v;
                step(u,h,v);
            }
            if(!outer && face==Direction.NORTH){
                for(int j=1;j<=15;j++)step(u,j+1,-j);
                step(u,16,-16);
                step(u,16,-17);
            }else step(u,0,-8);
        }
        if(!outer && face==Direction.NORTH)for(int u=-7;u<=7;u++){
            check(at(x(u,-15),16,z(u,-15)).is(Math.abs(u)==6?POLISHED_ANDESITE_STAIRS:QUARTZ_STAIRS),
                "paved stair "+u);
            step(u,16,-15);
            step(u,16,-18);
        }
        if(!outer)for(int u=-28;u<=28;u++)for(int v=12;v<=17;v++){
            int i=x(u,v),j=z(u,v);
            for(int y=-2;y<0;y++)check(at(i,y,j).is(WATER),"dry "+i+","+j);
            for(int y=0;y<4;y++)check(at(i,y,j).isAir(),"blocked "+i+","+y+","+j);
        }
        var wheel=new GateLivery(face,outer);
        var hub=BellMould.face(wheel);
        var axle=BellMould.axle(wheel);
        check(at(hub.getX(),hub.getY(),hub.getZ()).is(GOLD_BLOCK),"winding button "+wheel);
        check(at(axle.getX(),axle.getY(),axle.getZ()).is(POLISHED_ANDESITE),"axle "+wheel);
        step(0,25,0);
        step(0,25,-1);
        book(x(-17,2),2,z(-17,2),2);
        path.near(x(-17,2),1,z(-17,2));
        int far=0;
        for(int s:new int[]{-1,1}){
            for(int y:new int[]{1,9,17,25,33})far=Math.max(far,step(s*19,y,1));
            rooms(s);
            step(s*31,outer?20:17,0);
            check(!at(x(23*s,0),18,z(23*s,0)).isAir(),"missing tower "+s);
            if(face.getAxis()==Direction.Axis.Z){
                check(at(x(15*s,0),2,z(15*s,0)).is(CHEST) && at(x(15*s,0),3,z(15*s,0)).isAir(),"armory");
                path.near(x(15*s,0),1,z(15*s,0));
            }
        }
        for(int s:new int[]{-1,1})for(int end:new int[]{-5,5}){
            check(at(x(s*6,end),18,z(s*6,end)).is(OCHRE_FROGLIGHT),"vault light "+face+" "+s+" "+end);
            for(int u=-6;u<=6;u++)step(u,!outer && face==Direction.NORTH && end<0?6:1,end);
        }
        int count=0,towers=0,clerks=0;
        for(var post:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(post.lx()-x0)>23 || Math.abs(post.lz()-z0)>23)continue;
            path.steps(post.lx(),post.ly()-1,post.lz());
            // The same walk now reaches neighbours on the approach.
            // Count both towers and the guard in the middle independently.
            if(RelayHand.at(post.lx(),post.ly(),post.lz(),post.archetype())!=null)clerks++;
            else if(GateHours.ALL.stream().anyMatch(f->f.post().equals(post)))towers++;
            count++;
        }
        int neighbours=outer?(face==Direction.EAST?0:2):switch(face){
            case EAST -> 7;
            case WEST, NORTH, SOUTH -> 2;
            default -> throw new AssertionError("vertical gate");
        };
        var yard=PostHouse.find(new GateLivery(face,outer));
        check(clerks==(yard==null?0:2),"postal staff "+face+" "+clerks);
        if(yard!=null){
            var pen=AABB.ofSize(pos(x(-18,-16),yard.deck()+1,z(-18,-16)),7,3,7);
            var horses=level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,pen,
                e->e.getType()==EntityTypes.HORSE && e.hasCustomName() && yard.horse.equals(e.getCustomName().getString()));
            check(horses.size()==1,"expected "+yard.horse+" at "+yard.sign+" found "+horses);
            check(at(x(14,-16),6+yard.deck(),z(14,-16)).is(OCHRE_FROGLIGHT),"sorter's light");
            for(int s:new int[]{-1,1})for(int u=6;u<=8;u++)for(int v=-18;v<=-14;v++)
                step(u*s,yard.deck(),v);
        }
        check(towers==11 && count==11+neighbours+clerks,"watch "+towers+" stations "+count+" at "+face+" outer="+outer);
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(pos(x0-29,1,z0-29),pos(x0+29,36,z0+29)));
        check(crowd.size()>=count,"watch on duty "+crowd.size());
        var arch=new GateLivery(face,outer);
        for(var f:GateHours.ALL)if(f.gate().equals(arch)){
            var pair=crowd.stream().filter(actor->actor.watch()==f).toList();
            check(pair.size()==1,"missing or duplicate "+f.name()+" at "+arch);
            var a=pair.getFirst();
            var p=f.post();
            check(a.workplace().equals(new net.minecraft.core.BlockPos(p.lx(),169+p.ly(),p.lz()))
                && a.getName().getString().contains(f.name()),"wrong watch "+f.name()+" at "+arch);
        }
        System.out.println("PASSAGE "+face+" "+(outer?"outer":"inner")+" posts "+count+" longest climb "+far);
    }

    private void look(String name,int u,int y,int v,int a,int b,int d){
        view(name,x(u,v),y,z(u,v),x(a,d),b,z(a,d));
    }

    private void rooms(int side){
        var gate=new GateLivery(face,outer);
        for(int floor=0;floor<5;floor++){
            var q=new GateQuarters(gate,side,floor);
            var back=q.local(0,0,-8);
            check(at(back.getX(),back.getY(),back.getZ()).is(q.backing()),"cabinet "+q);
            check(at(back.getX(),back.getY()+5,back.getZ()).is(CHISELED_QUARTZ_BLOCK),"key "+q);
            for(int s:new int[]{-1,1}){
                var lamp=q.local(s*3,1,-7);
                check(at(lamp.getX(),lamp.getY(),lamp.getZ()).is(OCHRE_FROGLIGHT),"lamp "+q);
                if(floor==1){
                    var foot=q.local(s*2,0,-6);
                    var bed=at(foot.getX(),foot.getY(),foot.getZ());
                    check(bed.getBlock() instanceof net.minecraft.world.level.block.BedBlock,"bunk "+q+" "+bed);
                    var head=foot.relative(bed.getValue(net.minecraft.world.level.block.BedBlock.FACING));
                    check(head.equals(q.local(s*2,0,-7)) &&
                        at(head.getX(),head.getY(),head.getZ()).is(bed.getBlock()),"headboard "+q);
                    path.near(foot.getX(),foot.getY()-1,foot.getZ());
                }
            }
        }
    }

    private void inside(int s,int floor,String name,double x,double y,double z,double u,double v,double w){
        var q=new GateQuarters(new GateLivery(face,outer),s,floor);
        var o=q.local(0,0,0);
        double a=Math.cos(q.angle()),b=Math.sin(q.angle());
        view(name,o.getX()+a*x+b*z,o.getY()+y,o.getZ()+a*z-b*x,
            o.getX()+a*u+b*w,o.getY()+v,o.getZ()+a*w-b*u);
    }

    private void quarters(){
        inside(-1,0,"register",-1.71,1.61,2.52,.36,2.46,-4.65);
        inside(1,0,"ready",.75,1.62,4.65,-.098,2.49,-3.41);
        inside(-1,1,"kitchen",1.172,2.1,3.797,-.172,1.827,-3.156);
        inside(1,1,"sleeping",-1.145,1.62,2.397,.15,1.537,-3.146);
        inside(-1,2,"fletcher",-.957,1.65,2.736,.03,2.126,-3.692);
        inside(1,2,"smith",1.137,2.158,2.657,0,2.095,-3.979);
        inside(-1,3,"ropes",-1.193,1.62,2.757,0,2.784,-4.248);
        inside(1,3,"weights",1.144,1.62,2.492,0,2.846,-4.037);
        time(16720);
        inside(-1,4,"heavens",-1.796,2.124,2.84,.203,3.009,-2.75);
        inside(1,4,"scope",2.417,1.621,2.938,0,2.811,-2.451);
    }

    private Boat boat;
    private void cross(){
        int dx=face.getStepZ(),dz=-face.getStepX();
        look("arch",-34,2,16,2,6,15);
        server(()->{
            boat=EntityTypes.SPRUCE_BOAT.create(level,EntitySpawnReason.EVENT);
            boat.setInitialPos(x(-24,14)+.5,168.83,z(-24,14)+.5);
            boat.setYRot(face.getCounterClockWise().toYRot());
            check(level.addFreshEntity(boat),"launch");
        });
        for(int t=0;t<29;t++){
            server(()->{
                double along=(boat.getX()-.5-x0)*dx+(boat.getZ()-.5-z0)*dz;
                if(along<25)boat.setDeltaMovement(.57*dx,boat.getDeltaMovement().y,.57*dz);
            });
            client.waitTicks(5);
        }
        server(()->{
            double along=(boat.getX()-.5-x0)*dx+(boat.getZ()-.5-z0)*dz;
            check(along>22 && boat.isInWater(),"stuck at "+boat.position());
            System.out.println("MOAT "+face+" under the wardens "+boat.position());
            boat.discard();
        });
        if(face==Direction.SOUTH)look("waterway",0,2,14,24,2,15);
    }

    private void visit(String name,Direction normal,boolean outside){
        face=normal;
        outer=outside;
        int r=outer?960:224;
        x0=face.getStepX()*r;
        z0=face.getStepZ()*r;
        int xx=outer && face.getAxis()==Direction.Axis.X?60:72;
        int zz=outer && face.getAxis()==Direction.Axis.Z?60:72;
        place(name,x0-xx,z0-zz,x0+xx,z0+zz,this::draw);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        server(this::walk);
        look("wide",8,21,69,0,25,0);
        loaded(x(-17,2),2,z(-17,2));
        if(!outer)cross();
        look("bridge",0,4,39,0,23,0);
        client.waitFor(mc->Playbill.gateView(mc.player)!=null,150);
        server(()->{
            var p=level.players().getFirst();
            check(Playbill.gateView(p).equals(new net.minecraft.core.BlockPos(0,169,0)),"registered arch "+face);
            if(outer)check(Playbill.watching(p)==null &&
                OathholdLaw.findContainingCity(level,p.blockPosition()).isEmpty(),"outside watch territory "+face);
        });
        if(outer || face!=Direction.NORTH){
            look("silk",0,4,-29,0,11,0);
            look("light",1,4,-15,-8,12,-6);
            look("crest",-3,9,-19,-13,16,-11);
            look("needle",1,4,-6,0,2,0);
            if(new GateLivery(face,outer).counters()){
                look("post",7,outer?5:4,-24,14,4,-16);
                look("oats",-6,outer?5:4,-24,-14,4,-16);
                look("runner",0,outer?4:3,-21,11,4,-17);
                look("inn",0,outer?4:3,-30,0,7,-13);
            }
        }
        look("path",0,5,5,0,14,-9);
        if(face==Direction.SOUTH && !outer){
            look("morning",6,3,-24,5,3,-4);
            look("tile",0,13,-4,0,2,0);
            time(17410);
            look("dusk",0,4,-27,0,10,0);
            time(2400);
        }
        if(face==Direction.SOUTH){
            look("crown",27,47,43,9,32,0);
            look("shoulder",45,10,52,12,22,0);
            look("return",-12,16,-58,0,26,0);
            look("port",-2,outer?4:8,19,-1,10,0);
            look("door",-3,4,3,-19,5,1);
            look("watch",-14,4,1,-20,4,2);
            look("rise",-15,12,1,-23,14,3);
            look("cross",22,28,0,0,27,0);
            look("winch",5,28,-1,0,29,4);
            if(outer){
                look("wings",37,59,23,18,51,0);
                look("eyes",-17,53,20,-20,54,3);
            }else{
                look("warden",4,12,31,12,19,16);
                look("sword",-4,7,24,-13,16,16);
                quarters();
            }
            time(17800);
            look("night",10,14,54,1,19,0);
            time(2400);
        }else{
            look("seal",1,34,36,0,32,0);
            if(!outer && face==Direction.NORTH){
                client.waitFor(mc->Playbill.watching(mc.player)!=null,150);
                server(()->{
                    check(at(0,SwallowWall.SUN,SwallowWall.WALL).is(OCHRE_FROGLIGHT),"missing sun");
                    for(int x=-13;x<=13;x++)for(int h=1;h<=3;h++)
                        check(at(x,16+h,-206).isAir(),"north promenade "+x);
                    for(int x=-34;x<=34;x++){
                        path.steps(x,16,-207);
                        path.steps(x,16,-208);
                        if(Math.abs(x)<24)path.steps(x,16,-206);
                    }
                });
                look("steps",0,4,4,0,16,-17);
                look("mosaic",0,8,-4,0,22,-20);
                look("sun",1,18,-9,0,22,-20);
                look("feather",10,18,-15,6,22,-20);
                look("lantern",-5,15,-9,2,23,-20);
                look("landing",0,19,-8,0,22,-20);
                time(18010);
                look("silver",0,13,-8,0,22,-20);
                look("starlight",0,19,-8,0,22,-20);
                time(2370);
                look("rise",3,20,-17,1,11,16);
            }
        }
    }

    @Override protected void record(){
        visit("drawbridge",Direction.SOUTH,true);
        visit("sovereign",Direction.SOUTH,false);
        visit("song",Direction.NORTH,false);
        visit("abbeyroad",Direction.NORTH,true);
        visit("sands",Direction.WEST,false);
        visit("lion",Direction.WEST,true);
        visit("marina",Direction.EAST,false);
        visit("fish",Direction.EAST,true);
    }
}
