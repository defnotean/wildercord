package dev.wildercord.world.sites;

import dev.wildercord.compat.McWorldgen;
import java.util.HashSet;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import dev.wildercord.world.sites.oathhold.OathholdOrigin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;

/** Revisit the vanilla villager fall on seed 20261121. Check actual
 * structure starts in the east ward and look for an ordinary village
 * outside the wall on the same seed. */
public final class EastWardTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        OathholdMegacityTest.visit(client,(world,ox,by,oz)->{
            world.getServer().runOnServer(s->{
                var level=s.overworld();
                var registry=level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
                var tag=registry.getOrThrow(StructureTags.VILLAGE);
                var found=new HashSet<StructureStart>();
                int x=(ox+393)>>4,z=(oz-61)>>4;
                for(int a=x-3;a<=x+3;a++)for(int b=z-3;b<=z+3;b++){
                    level.getChunk(a,b);
                    found.addAll(McWorldgen.startsForStructure(level.structureManager(),a,b,v->true));
                }
                int count=0,sectors=0;
                for(var start:found){
                    var st=registry.wrapAsHolder(start.getStructure());
                    if(tag.contains(st))count++;
                    if(st.unwrapKey().orElseThrow().identifier().getPath().equals("oathhold_sector"))sectors++;
                    System.out.println("NEIGHBOUR "+st.unwrapKey()+" "+start.getBoundingBox());
                }
                System.out.println("NEIGHBOUR village starts "+count+", city sectors "+sectors);
                if(count>0 || sectors==0)throw new AssertionError("east-side starts");
                var away=McWorldgen.findNearestStructure(level,StructureTags.VILLAGE,BlockPos.ZERO,45,false);
                if(away==null || (Math.abs(away.getX()-ox)<=OathholdOrigin.HALF_SIZE &&
                        Math.abs(away.getZ()-oz)<=OathholdOrigin.HALF_SIZE))throw new AssertionError("outside village");
                var normal=level.getChunkAt(away);
                var other=McWorldgen.startsForStructure(level.structureManager(),normal.getPos().x(),
                    normal.getPos().z(),v->tag.contains(registry.wrapAsHolder(v)));
                if(other.stream().noneMatch(StructureStart::isValid))throw new AssertionError("no outside start");
                System.out.println("NEIGHBOUR intact village "+away);
            });
            OathholdMegacityTest.lookAt(client,world,ox+390,by+36,oz-41,ox+393,by+7,oz-61,8,71);
            OathholdMegacityTest.shot(client,"ward_east_rooftops");
            world.getServer().runOnServer(s->{
                var level=s.overworld();
                var area=new AABB(ox+329,by-20,oz-125,ox+457,by+94,oz+3);
                int residents=level.getEntitiesOfClass(Villager.class,area).size();
                System.out.println("NEIGHBOUR villagers "+residents);
                if(residents!=0)throw new AssertionError("unexpected villagers");
            });
        });
    }
}
