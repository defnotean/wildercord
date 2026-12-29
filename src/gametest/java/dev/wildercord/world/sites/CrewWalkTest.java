package dev.wildercord.world.sites;

import java.util.HashMap;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.CrewSeat.*;

/** The real four corners, including the workers on the sea crossing.
 * Camera transfers between clips. All walks within a clip are over
 * the actual pavement, with its signposts, stairs and other fixtures. */
public class CrewWalkTest extends ANewDay {
    protected void street(String name,int x0,int z0,int x1,int z1){
        street(name,x0,z0,x1,z1,false);
    }
    // Waterways and the roofs above them need the excavation pass
    // from OathholdSectorPiece, before bridges and piers go down.
    protected void street(String name,int x0,int z0,int x1,int z1,boolean terrain){
        place(name,x0,z0,x1,z1,c->{
            if(terrain)OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdGreatHall.build(c);
            OathholdAcropolisHalls.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
    }

    protected void inn(){street("kitchen",37,64,129,158);}
    protected void hall(){street("keels",-189,-150,-98,-42);}
    protected void oven(){street("loaf",-91,-7,18,62);}
    protected void coast(){street("porters",443,-52,548,52);}
    private final HashMap<Integer,Vec3> starts=new HashMap<>();

    private void checkLine(int u,int y,int v,int wanted,boolean before){
        int len=u==490?38:17;
        var near=new AABB(pos(u-12,y,v-len),pos(u+12,y+6,v+len));
        var group=level.getEntitiesOfClass(OathholdCitizen.class,near,c->c.crewSeat()!=null);
        check(group.size()==wanted,"staff "+group.stream().map(c->c.crewSeat().id()).toList());
        var path=new CityFootpath(level,169,u-19,v-len,u+19,v+len).from(u,y,v);
        int moving=0;
        for(var actor:group){
            var r=actor.crewSeat();
            var p=r.post();
            check(actor.getName().getString().contains(r.name()),"name "+r.name());
            path.steps(p.lx(),p.ly()-1,p.lz());
            check(Math.abs(actor.getY()-(169+p.ly()))<.11,"paving under "+r.name()+" "+actor.position());
            if(before)starts.put(r.id(),actor.position());
            else if(actor.onDuty() && starts.get(r.id()).distanceTo(actor.position())>.19)moving++;
        }
        if(!before){
            check(moving>=Math.ceil(wanted*.6),"on duty "+moving+" of "+wanted);
            System.out.println("KEELS "+u+" "+v+" active "+moving+" of "+wanted);
        }
        if(u==490){
            // Trees and the ice barrels occupy the middle of the crossing.
            // The through routes step up onto either side at the kerbs.
            for(int s:new int[]{-1,1})for(int z=-35;z<=35;z++){
                int height=Math.abs(z)>=6?1:0;
                path.steps(s<0?486:493,height,z);
                if(Math.abs(z)>=10 && Math.abs(z)<=32)path.steps(490+5*s,1,z);
            }
        }else if(u==OVEN_X){
            book(-32,1,25,2);
            path.near(-32,0,25);
            for(int z=-6;z<=6;z++)for(int x=0;x<=2;x++)path.steps(x+u,y,z+v);
            check(at(u-2,y+6,v).is(SEA_LANTERN),"oven");
        }else{
            for(int s:new int[]{-1,1}){
                check(at(u,y+9,v+s*13).is(SEA_LANTERN),"gate");
                for(int i=0;i<3;i++)path.steps(u+5*s,y,v+row(i));
                if(y==0){
                    check(at(u+6*s,1,v+9).is(GOLD_BLOCK),"kettle");
                    path.steps(u+5*s,0,v+9);
                }
            }
            for(int x=-2;x<=2;x++)for(int z=-15;z<=15;z++)path.steps(x+u,y,z+v);
            for(int x=-9;x<=9;x++)for(int z=-2;z<=2;z++)path.steps(x+u,y,z+v);
            if(y==16){
                for(int z=-76;z<=-72;z++)for(int x=-178;x<=-173;x++)path.steps(x,16,z);
                check(at(-174,20,-77).is(LANTERN) && at(-174,20,-71).is(LANTERN),"arcade entrance");
            }
            int sx=u+(y==0?-6:6);
            book(sx,y+1,v+11,y==0?4:3);
            path.near(sx,y,v+11);
        }
    }
    private void checkPosts(int u,int y,int v,int count){
        server(()->checkLine(u,y,v,count,true));
        client.waitTicks(72);
        server(()->checkLine(u,y,v,count,false));
    }

    @Override protected void record(){
        inn();
        view("doors",86,3.06,135,86,7,109);
        loaded(86,9,124);
        checkPosts(KITCHEN_X,0,KITCHEN_Z,10);
        view("before",80.2,2.94,122,86,10,83);
        view("cross",79.3,2.87,111,90,3.46,110);
        view("lunch",86,2.7,123,86,4.1,110);
        view("counter",86,2.64,109,80,2.54,105);
        view("soup",80.74,2.82,103.26,81.19,2.21,101);
        view("chop",80.68,2.81,104,81.2,2.37,106.07);
        view("face",92.6,2.9,109.1,90.459,2.315,106);
        view("stew",90.7,2.8,113,92,2.56,117);
        view("under",88,2.7,111.7,85,3.3,99);
        view("porters",86.8,2.66,103.2,84.16,2.29,106.7);
        view("kettle",86,2.87,117,80,2.71,120);
        view("crest",83,5.87,91,86,8.49,98);
        time(13700);
        view("lantern",86.7,2.7,95,86,5.54,116);
        view("night",90,3.03,108,82,2.87,105);
        time(4800);
        oven();
        view("bakery",-27,3,24,-84,6,-19);
        loaded(-32,6,21);
        checkPosts(OVEN_X,0,OVEN_Z,2);
        view("oven",-26.73,2.83,21,-32,3,21);
        view("dough",-29,2.71,21,-32,2.46,19);
        coast();
        view("street",490,2.85,-7,490,3.71,-41);
        checkPosts(490,0,0,4);
        view("carry",494,3.58,9,495,3.6,25);
        view("fruit",485,3.69,-7,485,3.21,-21);
        hall();
        view("steps",-165,19.5,-49,-165,22.2,-72);
        loaded(-165,25,-61);
        checkPosts(HALL_X,16,HALL_Z,12);
        view("before",-159,20,-64,-156,25,-137);
        view("garden",-164,19,-59,-165,20,-78);
        view("mast",-163,19.24,-72,-171,20.11,-79);
        view("plates",-166,18.77,-83,-171,18.45,-84);
        view("sailors",-162,18.71,-71,-158,18.38,-69);
        view("top",-151,33,-54,-166,20,-75);
        time(15000);
        view("lamps",-166,18.96,-92,-165,22.76,-67);
        view("smile",-165,18.8,-75,-171,18.41,-78);
    }
    @Override protected void afterClose(TestWorldSave world){
        try(var again=world.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,240);
            client.waitTicks(80);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                checkLine(HALL_X,16,HALL_Z,12,true);
            });
        }
    }
}
