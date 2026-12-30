package dev.wildercord.folk;

import dev.wildercord.client.render.FolkPortrait;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EntitySpawnReason;

/** Resting, profile and working studies from two points on the
 * production animation clock, plus all four cuts at street distance. */
public final class CityDressGalleryTest extends BuildingGallery {
    private record Model(Archetype job,int cut,int skin,int style,String name,UUID id,int network,double x){}
    private final List<Model> row=new ArrayList<>();
    private static final int[] FIRST={1,0,0,1,1,0,0,1,1,0,1,0,1,0,1,0};
    private static final int[] TONE={0,3,1,2,0,0,1,3,3,1,0,2,1,0,3,0};

    /** Both galleries use the same identity coordinates and stored dye
     * choices. Only the home in the disposable test scene changes. */
    record Sitter(Archetype job,int x,int z,int tone,int style){
        int cut(){return style&3;}

        OathholdCitizen create(net.minecraft.server.level.ServerLevel level,
                               net.minecraft.world.phys.Vec3 point,int tether){
            var e=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
            if(e==null)throw new AssertionError("could not create "+this);
            e.configure(job,x,14,z,BlockPos.containing(point),tether);
            e.snapTo(point.x,point.y,point.z,0,0);
            e.setYBodyRot(0);
            e.setYHeadRot(0);
            e.setNoAi(true);
            return e;
        }
    }

    static Sitter street(Archetype job,int neighbour){
        int i=job.ordinal(),cut=(neighbour+FIRST[i])%4,tone=(neighbour+TONE[i])%4;
        for(int x=2000;x<92000;x++){
            var who=OathholdCitizenRules.identityFor(x,14,i,job);
            int style=CityDress.outfit(who,x,14,i);
            if((style&3)==cut && who.skinTone()==tone && (neighbour!=0 || (style&252)==0))
                return new Sitter(job,x,i,tone,style);
        }
        throw new AssertionError("missing example "+job+" "+cut);
    }

    static Sitter waterfront(int cut){
        var job=Archetype.FISHMONGER_SAILOR;
        for(int x=94000;x<240000;x++){
            var who=OathholdCitizenRules.identityFor(x,14,7,job);
            int style=CityDress.outfit(who,x,14,7);
            if((style&3)==cut && CityDress.palette(who.skinTone(),style)==0)
                return new Sitter(job,x,7,who.skinTone(),style);
        }
        throw new AssertionError("missing waterfront colours "+cut);
    }

    @Override protected int fieldOfView(){return 38;}
    @Override protected int delay(boolean first){return first?48:12;}
    @Override protected int distance(){return 10;}

    @Override protected void record(){
        twoRows("city",86);
        client.runOnClient(mc->mc.options.broadcastOptions());
        server(()->{
            level.getServer().getPlayerList().setViewDistance(distance());
            for(var job:Archetype.values()){
                int i=job.ordinal();
                for(int j=0;j<4;j++){
                    var sample=street(job,j);
                    int cut=sample.cut(),tone=sample.tone();
                    double x=(i-7.5)*10.1+(j-1.5)*2.5;
                    var citizen=sample.create(level,pos(x,0,0),6);
                    check(level.addFreshEntity(citizen),"spawn "+job);
                    row.add(new Model(job,cut,tone,citizen.style(),citizen.getName().getString(),
                        citizen.getUUID(),citizen.getId(),x));
                }
            }
        });
        view("line",0,1.89,11,0,.95,0);
        inspect(world);
        for(int i=0;i<row.size();i+=4){
            var person=row.get(i);
            var x=person.x();
            String name=person.job().id;
            double scale=CityDress.height(person.job(),person.style());
            boolean high=person.job()==Archetype.CITY_WATCHMAN || person.job()==Archetype.PRIEST_CLERIC;
            boolean crown=person.job()==Archetype.GUILD_MASTER || person.job()==Archetype.JEWELER_BANKER;
            double height=scale*(high?1.238:crown?1.162:1.089);
            double range=scale*(person.job()==Archetype.CITY_WATCHMAN?4.70:high?4.22:crown?4.03:3.773);
            // The quill, open folio and key stand forward of the body.
            // A flatter view keeps both shoes and the top of the key in
            // the portrait while showing the front of the book and cloak.
            boolean guild=person.job()==Archetype.GUILD_RECEPTIONIST || person.job()==Archetype.GUILD_MASTER;
            boolean smith=person.job()==Archetype.BLACKSMITH;
            boolean herb=person.job()==Archetype.ALCHEMIST_HERBALIST;
            boolean tailor=person.job()==Archetype.CLOTHIER_TAILOR;
            boolean scholar=person.job()==Archetype.SCHOLAR_SCRIBE;
            boolean cleric=person.job()==Archetype.PRIEST_CLERIC;
            boolean watch=person.job()==Archetype.CITY_WATCHMAN;
            // Keep the side turn and the distant family frame. The first
            // frame follows the front three-quarter plate for these trades.
            double rise=watch?.026*scale:cleric?.058*scale:tailor?.077*scale:(guild || smith || herb || scholar)?.21*scale:.332;
            waitPose(person,false);
            if(guild || smith || herb || tailor || scholar || cleric || watch){
                double angle=Math.toRadians(watch?11:cleric?23:smith?18:herb || scholar?18.5:tailor?21:person.job()==Archetype.GUILD_MASTER?27:21);
                double d=range*(watch?.893:cleric?.97:smith?1.018:tailor?.945:scholar?1.019:.976);
                view(name,x-Math.sin(angle)*d,height+rise,Math.cos(angle)*d,x,height,0);
            }else view(name,x-.484*range,height+rise,.886*range,x,height,0);
            view(name+"_side",x+.689*range,height+.229,.767*range,x,height,0);
            if(smith || person.job()==Archetype.ARENA_PROMOTER){
                waitPose(person,false);
                double angle=smith?.069:.16;
                view(name+"_salute",x-angle*range,height+.073,.949*range,x,height,0);
                waitPose(person,.263F);
                view(name+"_release",x-.091*range,height+.316,1.144*range,x,height,0);
            }
            if(person.job()==Archetype.STREET_SWEEPER){
                // Same resident, dye and stance, at the shallow angle of the
                // coat study. Move the camera, never the head or the tools.
                waitPose(person,false);
                view(name+"_coat",x-.281*range,height+.064,.913*range,x,height,0);
                view(name+"_knot",x-.113*range,height*1.53,.524*range,x,height*1.515,0);
            }
            waitPose(person,true);
            boolean across=person.job()==Archetype.CARPENTER_MASON || person.job()==Archetype.BLACKSMITH;
            view(name+"_work",x+(across?.329:-.413)*range,height+.31,.98*range,x,height,0);
            view(name+"_family",x+3.76,1.27,8.28,x+3.76,1.11,0);
            // The remaining three neighbours are distinct constructions, not
            // palette replacements. Check the actual saved selection close up.
            for(int j=1;j<4;j++){
                var other=row.get(i+j);
                double ox=other.x(),ratio=CityDress.height(other.job(),other.style())/scale;
                double r=range*ratio;
                String id=name+"_cut_"+other.cut();
                view(id,ox-.484*r,height*ratio+(guild?rise*ratio:rise),.886*r,ox,height*ratio,0);
                view(id+"_turn",ox+.59*r,height*ratio+.2,.92*r,ox,height*ratio,0);
                client.runOnClient(mc->{
                    var e=mc.level.getEntity(other.network());
                    check(e instanceof OathholdCitizen,id+" missing");
                    match(other,(OathholdCitizen)e);
                });
            }
            if(person.job()==Archetype.CARPENTER_MASON){
                server(()->((OathholdCitizen)level.getEntity(person.id())).triggerWorkSwing());
                view(name+"_repair",x+2.16,1.32,3.6,x,1.14,0);
            }
        }
        catchAtDaybreak();
        shower();
        view("return",0,2.12,9,0,1,0);
    }

    /** Follow the same four saved outfits through a shower. Cover only
     * the first seller and keep the other three under the open sky. */
    private void shower(){
        int first=Archetype.FISHMONGER_SAILOR.ordinal()*4;
        var sellers=row.subList(first,first+4);
        var merchant=sellers.getFirst();
        check(merchant.cut()==0,"missing knitted cap");
        double x=merchant.x();
        var head=BlockPos.containing(pos(x,1,0));
        var roof=head.above(2);
        var sky=roof.above();
        int left=head.getX()-4;
        world.getServer().runCommand("fillbiome "+left+" 164 -6 "+(left+16)+" 180 6 minecraft:plains");
        waitPose(merchant,false);
        view("quay_dry",x-1.68,1.34,3.57,x,1.11,0);
        checkCoats(sellers,false,false);
        world.getServer().runCommand("weather rain");
        client.waitFor(mc->mc.level.isRainingAt(sky) && mc.level.isRainingAt(head),220);
        checkCoats(sellers,true,false);
        waitPose(merchant,false);
        view("quay_rain",x-1.68,1.34,3.57,x,1.11,0);
        waitPose(merchant,true);
        view("quay_catch",x-1.47,1.38,3.64,x,1.11,0);
        view("quay_crew",x+3.76,1.27,8.28,x+3.76,1.11,0);

        server(()->{
            for(var p:BlockPos.betweenClosed(roof.offset(-1,0,-1),roof.offset(1,0,1))){
                check(level.getBlockState(p).isAir(),"awning space occupied "+p);
                level.setBlock(p,Blocks.SPRUCE_PLANKS.defaultBlockState(),2);
            }
        });
        client.waitFor(mc->mc.level.getBlockState(roof).is(Blocks.SPRUCE_PLANKS)
            && !mc.level.isRainingAt(head),100);
        checkCoats(sellers,true,true);
        view("quay_covered",x-2.13,2.17,4.87,x,1.66,0);
        server(()->{
            for(var p:BlockPos.betweenClosed(roof.offset(-1,0,-1),roof.offset(1,0,1)))
                level.setBlock(p,Blocks.AIR.defaultBlockState(),2);
        });
        client.waitFor(mc->mc.level.isRainingAt(head),100);
        checkCoats(sellers,true,false);
        world.getServer().runCommand("weather clear");
        client.waitFor(mc->!mc.level.isRaining(),220);
        waitPose(merchant,false);
        view("quay_clear",x-1.68,1.34,3.57,x,1.11,0);
        checkCoats(sellers,false,false);
    }

    private void checkCoats(List<Model> sellers,boolean raining,boolean covered){
        client.runOnClient(mc->{
            for(var m:sellers){
                var e=(OathholdCitizen)mc.level.getEntity(m.network());
                check(e!=null && e.getUUID().equals(m.id()),"seller replaced "+m);
                match(m,e);
                boolean wet=raining && (!covered || m.cut()!=0);
                check(mc.level.isRainingAt(e.blockPosition().above())==wet,"wrong exposure "+m);
                var state=new LivingEntityRenderState();
                state.x=e.getX();state.y=e.getY();state.z=e.getZ();state.ageInTicks=e.tickCount;
                FolkPortrait.extract(e,state,0);
                String expected=m.cut()==0 && wet?"city_fishmonger_rain":CityDress.rig(m.job(),m.style());
                String actual=FolkPortrait.displayedRig(state);
                check(expected.equals(actual),"coat "+expected+" got "+actual+" for "+m.name());
                System.out.println("QUAY "+m.name()+" "+m.id()+" wet="+wet+" rig="+actual+" style="+m.style());
            }
        });
    }

    /** The family above keeps its everyday dyes. On the far side of
     * the counter find real seeds for all three illustrated aprons. */
    private void catchAtDaybreak(){
        int before=row.size();
        server(()->{
            var job=Archetype.FISHMONGER_SAILOR;
            for(int cut=1;cut<=3;cut++){
                double x=3.75*cut;
                var citizen=waterfront(cut).create(level,pos(x,0,-10),6);
                check(level.addFreshEntity(citizen),"waterfront "+cut);
                row.add(new Model(job,cut,0,citizen.style(),citizen.getName().getString(),
                    citizen.getUUID(),citizen.getId(),x));
            }
        });
        view("stall",7.5,1.38,-.6,7.5,1.16,-10);
        for(var model:row.subList(before,row.size())){
            waitPose(model,false);
            double x=model.x();
            String label="catch_"+model.cut();
            double angle=model.cut()==3?-1:1;
            view(label,x-1.25*angle,1.41,-6.25,x,1.14,-10);
            view(label+"_turn",x+1.66*angle,1.36,-6.35,x,1.11,-10);
            // Fan extended, balance tipped and crab snapping shut.
            waitPose(model,switch(model.cut()){
                case 1 -> .35F;
                case 2 -> .31F;
                default -> .51F;
            });
            view(label+"_work",x-.96*angle,1.37,-6.22,x,1.14,-10);
        }
    }

    private void waitPose(Model person,boolean working){
        waitPose(person,working?.424F:-1F);
    }

    private void waitPose(Model person,float phase){
        int n=person.network();
        float length=CityDress.seconds(person.job());
        int wait=client.computeOnClient(mc->{
            int elapsed=mc.level.getEntity(n).tickCount+Math.floorMod(n*71,239)+delay(false);
            float period=(length+2.9F)*20;
            float remaining=(phase<0?length*20+11:length*20*phase)-elapsed%period;
            return (int)Math.ceil(remaining<0?remaining+period:remaining);
        });
        if(wait>0)client.waitTicks(wait);
    }

    private void inspect(net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext session){
        // Entity tracking can be shorter than terrain view distance. Check
        // both halves of this 160-block street from their own midpoints.
        for(int sign:new int[]{1,-1}){
            session.getServer().runOnServer(s->s.getPlayerList().getPlayers().getFirst().teleportTo(
                s.overworld(),sign*40.0,172,8,java.util.Set.of(),180,0,false));
            client.waitTicks(26);
            for(int turn=0;turn<8;turn++){
                if(client.computeOnClient(mc->row.stream().filter(m->sign*m.x()>0)
                    .allMatch(m->mc.level.getEntity(m.network()) instanceof OathholdCitizen)))break;
                client.waitTicks(10);
            }
            client.runOnClient(mc->{
                for(var model:row){
                    if(sign*model.x()<0)continue;
                    var e=mc.level.getEntity(model.network());
                    check(e instanceof OathholdCitizen,"client missing "+model);
                    match(model,(OathholdCitizen)e);
                }
            });
        }
    }

    private void match(Model m,OathholdCitizen e){
        check(e.getName().getString().equals(m.name()) && e.style()==m.style() && e.skinTone()==m.skin()
            && m.cut()==(e.style()&3) && m.job()==e.archetype(),"wardrobe mismatch "+m);
    }

    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var next=save.open()){
            next.getServer().runOnServer(s->s.getPlayerList().setViewDistance(distance()));
            client.waitTicks(57);
            next.getServer().runOnServer(s->row.replaceAll(m->{
                var entity=s.overworld().getEntity(m.id());
                check(entity instanceof OathholdCitizen,"lost "+m);
                var e=(OathholdCitizen)entity;
                match(m,e);
                return new Model(m.job(),m.cut(),m.skin(),m.style(),m.name(),m.id(),e.getId(),m.x());
            }));
            client.waitTicks(21);
            inspect(next);
            // The comparison page can label each photograph from the
            // reloaded client fixture, including the three quay colours.
            int regular=4*Archetype.values().length;
            check(row.size()==regular+3,"missing civic portraits "+row.size());
            for(int i=0;i<row.size();i++){
                var sitter=row.get(i);
                String key=i>=regular?"catch_"+sitter.cut():sitter.job().id;
                if(i<regular && sitter.cut()!=FIRST[sitter.job().ordinal()])key+="_cut_"+sitter.cut();
                System.out.println("CITY SITTER "+key+" style="+sitter.style()+" name="+sitter.name());
            }
            System.out.println("CITY TAILORS "+row.size()+" names, looks, palettes and jobs survived reload");
        }
    }
}
