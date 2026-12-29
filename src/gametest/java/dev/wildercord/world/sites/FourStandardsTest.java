package dev.wildercord.world.sites;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.Locale;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public final class FourStandardsTest extends BuildingGallery {
    private final Mob[] line=new Mob[4];
    private Vec3 feet;
    @Override protected int fieldOfView(){return 37;}
    @Override protected int delay(boolean initial){return initial?42:8;}

    @Override protected void record(){
        square("orders",46);
        world.getServer().runCommand("difficulty normal");
        server(()->{
            for(var kind:OathForm.House.values()){
                Mob knight=switch(kind){
                    case BASTION->AuraWorld.OATHBOUND_BASTION.create(level,EntitySpawnReason.STRUCTURE);
                    case CHAMPION->AuraWorld.OATHBOUND_BLADE_CHAMPION.create(level,EntitySpawnReason.STRUCTURE);
                    case MARSHAL->AuraWorld.OATHBOUND_BANNER_MARSHAL.create(level,EntitySpawnReason.STRUCTURE);
                    case FALCON->AuraWorld.OATHBOUND_HALBERDIER.create(level,EntitySpawnReason.STRUCTURE);
                };
                var p=pos((kind.ordinal()-1.5)*17,0,0);
                knight.snapTo(p.x,p.y,p.z,0,0);
                knight.setYBodyRot(0);knight.setYHeadRot(0);
                knight.setOnGround(true);
                knight.setNoAi(true);
                knight.setPersistenceRequired();
                line[kind.ordinal()]=knight;
                check(level.addFreshEntity(knight),"missing "+kind);
            }
        });
        view("line",0,2.29,46,0,1.32,0);
        for(var kind:OathForm.House.values()){
            String id=kind.name().toLowerCase(Locale.ROOT);
            int k=kind.ordinal();
            var knight=line[k];
            double x=(k-1.5)*17;
            double h=new double[]{1.39,1.51,1.194,1.746}[k];
            double lean=new double[]{.07,.31,-.39,-.38}[k];
            double angle=new double[]{.063,-.26,-.797,-.127}[k];
            double d=3.59*h+.49;
            view(id,x+lean+Math.sin(angle)*d,h-.318,Math.cos(angle)*d,x+lean,h,0);
            double whole=kind==OathForm.House.FALCON?1.36:1.19;
            view(id+"_whole",x+lean+Math.sin(angle)*d*whole,h-.318,Math.cos(angle)*d*whole,x+lean,h,0);
            view(id+"_side",x+.67*d,h+.341,.772*d,x,h,0);
            view(id+"_street",x-3,1.61,10.14,x,1.33,0);
            server(()->{
                check(knight.isAlive(),"lost "+id);
                knight.setNoAi(false);
            });
            client.waitTicks(3);
            server(()->{
                var destination=pos(x,0,10);
                check(knight.onGround() && knight.getTarget()==null,"lost footing "+id+" at "+knight.position());
                feet=knight.position();
                check(knight.getNavigation().moveTo(destination.x,destination.y,destination.z,.71),"no route "+id);
            });
            client.waitTicks(4);
            view(id+"_walk",x-3.45,1.77,5.69,x,h,1.77);
            server(()->{
                double distance=feet.distanceTo(knight.position());
                System.out.println("STANDARDS "+id+" walked "+distance+" in 12 ticks");
                check(distance>.24 && knight.getTarget()==null,"stationary "+id);
            });
        }
    }
}
