package dev.wildercord.folk;

import dev.wildercord.client.render.FolkPortrait;
import dev.wildercord.folk.CityDressGalleryTest.Sitter;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.StreetSoundRoll;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;

/**
 * The portrait subjects walk past a stationary observer under their own
 * navigation. The dry and wet dockhand are two passes of the same entity.
 * WILDERCORD_CIVIC_CUTS=all includes all 48 neighbouring outfits too.
 */
public final class CityDressCrossingsTest extends BuildingGallery {
    private record Walker(Sitter look,UUID uuid,int network,String name){}
    private record Reading(double x,double z,float speed,float phase){}
    private OathholdCitizen citizen;
    private Walker walker;
    private int frame,passes;

    @Override protected int fieldOfView(){return 38;}
    @Override protected int delay(boolean first){return first?41:13;}

    @Override protected void record(){
        twoRows("city",23);
        boolean neighbours="all".equals(System.getenv("WILDERCORD_CIVIC_CUTS"));
        try(var roll=new StreetSoundRoll(client)){
            for(var job:Archetype.values()){
                if(job!=Archetype.FISHMONGER_SAILOR)
                    merchant(roll,CityDressGalleryTest.street(job,0),job.id);
                if(neighbours)for(int j=1;j<4;j++){
                    var outfit=CityDressGalleryTest.street(job,j);
                    merchant(roll,outfit,job.id+"_cut_"+outfit.cut());
                }
            }
            for(int i=1;i<=3;i++)merchant(roll,CityDressGalleryTest.waterfront(i),"catch_"+i);
            dockhand(roll);
        }
        int expected=Archetype.values().length*(neighbours?4:1)+4;
        check(passes==expected,"crossings "+passes+" of "+expected);
        System.out.println("CITY STRIDE "+passes+" passes, "+(passes*4)+" moving studies");
    }

    private void enter(Sitter sitter){
        server(()->{
            citizen=sitter.create(level,pos(0,0,-4),16);
            citizen.setPersistenceRequired();
            check(level.addFreshEntity(citizen),"spawn "+sitter);
            walker=new Walker(sitter,citizen.getUUID(),citizen.getId(),citizen.getName().getString());
        });
        client.waitFor(mc->mc.level.getEntity(walker.network()) instanceof OathholdCitizen,70);
    }

    private void leave(){
        server(()->citizen.discard());
        client.waitTicks(4);
    }

    private void merchant(StreetSoundRoll roll,Sitter sitter,String label){
        enter(sitter);
        cross(roll,label,1);
        leave();
    }

    private void dockhand(StreetSoundRoll roll){
        world.getServer().runCommand("fillbiome -8 164 -8 8 180 8 minecraft:plains");
        // A second backdrop for the reverse walk. Leave the route and
        // the sitter under open sky through the entire change of weather.
        server(()->{
            var wall=Blocks.DYED_TERRACOTTA.pick(DyeColor.LIGHT_GRAY).defaultBlockState();
            for(int x=-23;x<=23;x++)for(int y=169;y<178;y++)
                level.setBlock(new BlockPos(x,y,14),wall,2);
        });
        var job=Archetype.FISHMONGER_SAILOR;
        enter(CityDressGalleryTest.street(job,0));
        cross(roll,job.id,1);
        world.getServer().runCommand("weather rain");
        client.waitFor(mc->mc.level.isRainingAt(BlockPos.containing(pos(0,1,0))),220);
        cross(roll,"quay_rain",-1);
        leave();
    }

    private Reading read(boolean inspect,boolean wet){
        return client.computeOnClient(mc->{
            var e=(OathholdCitizen)mc.level.getEntity(walker.network());
            check(e!=null && e.isAlive() && e.getUUID().equals(walker.uuid()),"lost "+walker);
            var step=e.walkAnimation;
            if(inspect){
                var look=walker.look();
                check(e.style()==look.style() && e.archetype()==look.job() && e.skinTone()==look.tone()
                        && walker.name().equals(e.getName().getString()),"identity changed "+walker);
                var state=new LivingEntityRenderState();
                state.x=e.getX();state.y=e.getY();state.z=e.getZ();state.ageInTicks=e.tickCount;
                state.walkAnimationSpeed=step.speed();
                state.walkAnimationPos=step.position();
                state.scale=e.getScale();
                FolkPortrait.extract(e,state,0);
                String expected=wet?"city_fishmonger_rain":CityDress.rig(look.job(),look.style());
                String visible=FolkPortrait.displayedRig(state);
                check(expected.equals(visible),walker+" expected "+expected+" got "+visible);
            }
            return new Reading(e.getX()-.5,e.getZ()-.5,step.speed(),step.position());
        });
    }

    private void move(int direction){
        // Aim two full path nodes beyond the 3.71-block finish. Ground
        // navigation accepts an adjacent node and can brake before the
        // spectator sees it, especially during screenshot capture.
        var target=pos(0,0,7*direction);
        // The server can finish the last path node while the client is
        // saving a stride. Don't ask for a fresh path from inside that node.
        // The client still has to see all four steps and the finish line.
        if((citizen.getZ()-.5)*direction>3.71 && Math.abs(target.x-citizen.getX())<.55
                && Math.abs(target.y-citizen.getY())<.25)return;
        check(citizen.getNavigation().moveTo(target.x,target.y,target.z,.36),
            "no route to "+target+" from "+citizen.position()+" for "+walker);
    }

    private void cross(StreetSoundRoll roll,String label,int direction){
        var look=walker.look();
        var job=look.job();
        boolean wet=direction<0;
        boolean tall=job==Archetype.CITY_WATCHMAN || job==Archetype.PRIEST_CLERIC;
        double scale=CityDress.height(job,look.style());
        double span=(tall?5.73:5.02)*scale;
        double side=job==Archetype.FISHMONGER_SAILOR && look.cut()==3?1:-1;
        // Keep the camera fixed from the far view through all four
        // photographs. The return pass reverses both camera and route.
        view("stride_"+label+"_far",side*.484*span*direction,1.54,.886*span*direction,
            0,scale*(tall?1.21:1.08),0);
        var start=read(true,wet);
        check(start.z()*direction < -2.96,"too near the crossing "+start+" "+walker);
        server(()->citizen.setNoAi(false));
        world.getServer().waitFor(s->citizen.onGround(),22);
        server(()->move(direction));
        var last=start;
        int moves=0,shots=0;
        float lastPhoto=-1;
        for(int tick=0;tick<165;tick++){
            client.waitTicks(1);
            var now=read(false,wet);
            double along=now.z()*direction;
            check(now.phase()+.001>=last.phase(),"reversed stride "+walker);
            if(now.speed()>.19 && along>start.z()*direction+.2)moves++;
            if(roll.enabled() && along>=-2.79 && along<1.63){
                roll.throttle();
                String key="city_stride_"+(++frame);
                client.runOnClient(mc->roll.render(mc,key,label+" "+now));
            }
            if(shots<4 && along>=-.99+.537*shots && now.speed()>.19){
                var mark=read(true,wet);
                check(Math.abs(mark.x())<.55 && mark.phase()>lastPhoto+.52,
                    "missed stride "+label+" "+shots+" "+mark);
                String key="build_city_stride_"+label+"_"+shots;
                client.takeScreenshot(TestScreenshotOptions.of(key).disableCounterPrefix());
                System.out.println("CITY STEP "+key+" "+walker+" "+mark);
                lastPhoto=mark.phase();
                shots++;
            }
            last=now;
            if(along>3.71)break;
            if(tick%7==6)server(()->move(direction));
        }
        check(last.z()*direction>3.4 && last.phase()-start.phase()>18 && moves>=15 && shots==4,
            "incomplete "+label+" "+start+" to "+last+" moves="+moves+" shots="+shots);
        server(()->{
            citizen.getNavigation().stop();
            citizen.setNoAi(true);
        });
        System.out.println("CITY CROSSING "+label+" "+walker+" "+start+" -> "+last+" moving="+moves);
        passes++;
    }
}
