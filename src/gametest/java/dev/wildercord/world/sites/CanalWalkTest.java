package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCanvas;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdFortifications;
import dev.wildercord.world.sites.oathhold.OathholdInnerCore;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class CanalWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }


    private void water(){
        // Check an uninterrupted three-wide and two-high water route
        // beneath the spans and between the six moored boats.
        for(int x=-1;x<=1;x++)for(int z=0;z<149;z++){
            check(at(x,-1,z).is(WATER) && at(x,-2,z).is(WATER),"channel "+x+","+z);
            check(at(x,0,z).isAir()&&at(x,1,z).isAir(),"clearance "+x+","+z);
        }
        for(int x=-12;x<=12;x++)for(int dz=-12;dz<=12;dz++){
            if(Math.hypot(x,dz)>=9.5)
                check(at(x,1,176+dz).getFluidState().isEmpty(),"water on the walk "+x+","+dz);
        }
        check(at(0,1,182).is(WATER),"fountain");
        for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL){
            int x=dir.getStepX()*5,z=176+dir.getStepZ()*5;
            for(int y=1;y<=5;y++)check(at(x,y,z).is(WATER),"dry spout "+dir+" y"+y);
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
                for(int y:new int[]{2,3,5}){
                    var tile=BlockPos.containing(pos(x+d.getStepX(),y,z+d.getStepZ()));
                    var guard=level.getBlockState(tile);
                    check(guard.isCollisionShapeFullBlock(level,tile) && guard.getFluidState().isEmpty(),
                        "open guard at "+tile);
                }
            }
        }
    }

    private void streets(){
        water();
        var pass=new CityFootpath(level,169,-26,-51,26,212).from(0,0,211);
        int steps=pass.steps(0,16,-49);
        for(int z:new int[]{56,116}){
            int stretch=new CityFootpath(level,169,-13,z-2,13,z+2).from(-13,0,z).steps(13,0,z);
            check(stretch==26,"bridge route "+z+" length "+stretch);
            pass.steps(0,4,z);
        }
        check(at(-12,2,166).is(OathholdContent.GUILD_REQUEST_BOARD),"guild board");
        pass.near(-12,1,166);
        for(int[] p:new int[][]{{-4,9},{4,35},{-4,69},{4,92},{-4,99},{4,137}}){
            book(p[0],1,p[1],2);
            pass.near(p[0],0,p[1]);
        }
        int n=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(Math.abs(x)>26||z<0||z>212)continue;
            pass.steps(x,who.ly()-1,z);
            n++;
        }
        var people=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-27,0,0),pos(27,11,213)));
        int live=people.size();
        long stitchers=people.stream().filter(a->a.buttonMaker()!=null).count();
        check(stitchers==4 && live-stitchers>=28 && n==32,
            "canal crew, runners and ribbon traders "+n+" planned, "+live+" live including "+stitchers+" traders");
        System.out.println("SIX LIGHTS "+steps+" steps from the south road to the palace landing, "+
            live+" people, six books, two 26-step crossings, 149 clear canal rows");
    }

    @Override protected void record(){
        place("canal",-37,-56,39,219,c->{
            c.fill(-10,-5,-10,10,-4,150,OathholdCanvas.STONE_BRICKS);
            c.fill(-9,-3,-9,9,-1,149,OathholdCanvas.WATER);
            c.clear(-9,0,-9,9,1,149);
            c.fill(-10,-4,-10,10,0,-10,OathholdCanvas.STONE_BRICKS);
            c.fill(-10,-4,150,10,0,150,OathholdCanvas.STONE_BRICKS);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdPopulation.build(c);
        });
        server(this::streets);
        view("light",1,23,214,0,22,177);
        loaded(-10,46,179);
        view("guardian",-7,18,213,-1,24,177);
        view("approach",0,3,210,-3,17,175);
        view("profile",-31,32,192,-6,25,176);
        view("lantern",-16,36,196,-6,33,179);
        view("shield",11,20,195,5,22,182);
        view("steps",-7,4,191,0,6,177);
        view("streams",2,3,188,-1,4,176);
        view("board",-9,4,161,-13,4,166);
        view("landing",-15,3,175,-6,3,176);
        view("collar",-12,4.376,180,-5,3.936,176);
        view("baker",-15,3,181,-21,3,177);
        view("plaza",31,28,209,0,9,174);
        view("north",3,18,135,0,23,176);
        view("channel",1,12,145,0,8,108);
        view("kettle",-5,5,133,5,5,135);
        view("cafe",15,4,138,22,4,134);
        view("sun",1,9,141,3,9,116);
        view("dial",-20,6,119,1,8,115);
        view("walk",0,6,116,-13,4,116);
        view("heading",0,1,124,0,1,110);
        view("button",8,7,108,-5,6,100);
        view("stone",-5,4,87,6,5,90);
        view("hand",11,3,90,4,2,92);
        view("twin",1,22,107,-1,7,86);
        view("still",8,5,69,-6,5,72);
        view("mooring",-10,3,70,-4,2,69);
        view("cover",3,15,77,0,7,56);
        view("rails",15,3,55,0,8,56);
        view("loft",-7,6,56,6,8,56);
        view("keel",0,1,64,0,1,54);
        view("leaves",-7,7,37,5,5,33);
        view("book",3,3,32,4,2,36);
        view("finch",9,6,15,-5,7,11);
        view("first",2,4,1,-5,6,8);
        view("bridge",0,12,5,0,9,40);
        view("rise",4,2,-4,0,14,-39);
        // Here the parade is clipped after x=-48. Bay's route carries
        // on to x=-61 in the real city. The edge is open sky in this test.
        view("bay",-45,3.16,-7,-48,2,-11);
        client.waitTicks(216);
        server(()->{
            var edge=new AABB(pos(-67,-3,-16),pos(-40,5,-6));
            var bay=level.getEntitiesOfClass(OathholdCitizen.class,edge,
                c->c.runner()!=null && c.runner().number()==15);
            check(bay.size()==1 && bay.getFirst().isAlive() && bay.getFirst().getX()>-48
                    && bay.getFirst().getY()>=169.9,"runner beyond the last street");
            System.out.println("SIX LIGHTS Bay stayed on the cut street, now at "+bay.getFirst().position());
            for(int x=-62;x<-48;x++)level.setBlockAndUpdate(new BlockPos(x,169,-11),STONE_BRICKS.defaultBlockState());
        });
        boolean crossed=false;
        for(int i=0;i<38 && !crossed;i++){
            client.waitTicks(12);
            crossed=world.getServer().computeOnServer(s->
                !level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-64,-1,-14),pos(-55,5,-8)),
                    c->c.runner()!=null && c.runner().number()==15 && c.isAlive() && c.onBowlRoad()).isEmpty());
        }
        check(crossed,"did not use the repair");
        System.out.println("SIX LIGHTS Bay crossed the repair on foot");
        time(18000);
        view("star",-2,9,5,-4,5,15);
        view("night",1,9,77,0,10,56);
        view("dusk",-1,10,135,-1,9,119);
        view("answer",-8,26,213,-4,25,179);
        server(this::water);
    }
}
