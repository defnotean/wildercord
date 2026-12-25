package dev.wildercord.client.fx;

import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.gametest.CombatGallery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Exercise every environmental material on real, uneven terrain, including
 * the small-effects path. Retain copies of all floor cells to detect edits. */
public final class OmenGalleryTest extends CombatGallery {
    private record Cell(BlockPos pos,BlockState block) {}
    private final List<Cell> floor=new ArrayList<>();

    @Override protected void verifyTick() {}

    @Override protected void prepareArena() {
        super.prepareArena();
        for(int x=-9;x<=9;x++) for(int z=-8;z<=8;z++) {
            var at=center.offset(x,-1,z);
            level.setBlockAndUpdate(at,(z>=1?Blocks.MOSS_BLOCK:z< -2?
                Blocks.POLISHED_TUFF:Blocks.DEEPSLATE_BRICKS).defaultBlockState());
            if(z>=3 || z<=-3)
                level.setBlockAndUpdate(at.above(),(z>=3?Blocks.MOSSY_COBBLESTONE_SLAB:
                    Blocks.POLISHED_TUFF_SLAB).defaultBlockState());
            for(int dy=0;dy<4;dy++) {
                var pos=at.above(dy);
                floor.add(new Cell(pos,level.getBlockState(pos)));
            }
        }
    }

    @Override protected void record() {
        var quality=client.computeOnClient(mc->MagicQuality.others);
        boolean reduced=client.computeOnClient(mc->MagicQuality.reducedFlash);
        boolean safe=client.computeOnClient(mc->MagicQuality.safeTelegraphs);
        try {
            server(()->camera(.31,7.7,11.22,0,0,0));
            Omen[] materials=Omen.values();
            for(int i=0;i<materials.length;i+=3) {
                int first=i;
                server(()->{
                    for(int j=0;j<3 && first+j<materials.length;j++) {
                        Omen material=materials[first+j];
                        Vec3 at=origin.add((j-1)*4.57,0,-5);
                        int tint=switch(j) {case 0 -> 0xff7f45;case 1 -> 0x55cbfa;default -> 0xe7c251;};
                        if(material.ordinal()>=Omen.SURGE.ordinal() && material.ordinal()<=Omen.FIN.ordinal()) {
                            material.tube(level,at.add(0,1.4,0),at.add(0,1.4,10),1.32,tint,15,false);
                        } else {
                            material.path(level,at,at.add(0,0,10),1.57,StrikeField.Height.FULL,tint,15,false);
                        }
                    }
                });
                client.waitTicks(9);
                shot("reaction_"+String.format(java.util.Locale.ROOT,"%02d",first));
                client.waitTicks(7);
            }
            // Walk down to eye height to see clearance over slabs, and
            // whether a crest still has depth from the side.
            for(Omen material:List.of(Omen.SURGE,Omen.BRIAR,Omen.INK,Omen.STATIC,Omen.ECLIPSE,Omen.GALE,
                    Omen.GRAVE,Omen.LANTERN,Omen.APPARITION,Omen.ICE,Omen.GOSSAMER,
                    Omen.RESONANCE,Omen.CHIME,Omen.FLUE,Omen.GLAZE,Omen.SHERD,
                    Omen.DUNE,Omen.MAW,Omen.OBSIDIAN,Omen.JUNGLE,Omen.VIPER,
                Omen.TAIGA,Omen.CLAW,Omen.CALDERA,Omen.WILLOW,Omen.HOARFROST,
                    Omen.PAPER,Omen.HEARTH,Omen.SUZU,Omen.NIGHTFALL,
                Omen.KEEP,Omen.PENNON,Omen.SQUALL,Omen.AURORA,
                                     Omen.FISSURE,Omen.PLUNDER,Omen.VOTIVE,Omen.REFLECTION,
                                  Omen.MOWN,Omen.ROOTCUT,Omen.TAILSPIN,Omen.PAWFALL,Omen.RETRIEVE,Omen.CLOD,Omen.COLLAR,Omen.BAY,Omen.SCENT,Omen.FLANK)) {
                server(()->{
                    camera(-3.8,.24,6.2,0,.44,1.23);
                    int tint=switch(material) {
                        case SURGE -> 0x51d9ec;
                        case BRIAR -> 0x82c441;
                        case ECLIPSE -> 0xbd56fa;
                        case INK -> 0x38ebbf;
                        case RESONANCE,CHIME -> 0x95ffe6;
                        case JUNGLE,VIPER -> 0xbddd61;
                        case TAIGA,CLAW -> 0xffbf5a;
                        case CALDERA -> 0xff653e;
                        case WILLOW -> 0xc0e251;
                        case HOARFROST -> 0x94dfed;
                        case PAPER -> 0xb1f795;
                        case HEARTH -> 0xffc343;
                        case SUZU -> 0xffbddd;
                        case NIGHTFALL -> 0xbb81ff;
                        case KEEP -> 0xffc362;
                        case PENNON -> 0xff5159;
                        case SQUALL -> 0x7de6ff;
                        case AURORA -> 0xfde882;
                        case FISSURE -> 0xf72ccb;
                        case PLUNDER -> 0xffb339;
                        case VOTIVE -> 0x73ebd2;
                        case REFLECTION -> 0xbd9cff;
                        case MOWN,ROOTCUT,TAILSPIN,PAWFALL,RETRIEVE,CLOD,COLLAR,BAY,SCENT,FLANK -> 0x7cffb2;
                        case FLUE,GLAZE,SHERD,OBSIDIAN,DUNE,MAW -> 0xffb359;
                        default -> 0x77c9f5;
                    };
                    material.path(level,origin.add(-4,0,.45),origin.add(4,0,.45),1.58,
                        material==Omen.GALE?StrikeField.Height.HIGH:StrikeField.Height.FULL,tint,27,false);
                });
                client.waitTicks(7);
                shot("rising_"+material.name().toLowerCase(java.util.Locale.ROOT));
                client.waitTicks(15);
                shot("close_"+material.name().toLowerCase(java.util.Locale.ROOT));
                client.waitTicks(7);
            }
            server(()->camera(-7.5,4.1,12.5,0,1.52,2.22));
            client.runOnClient(mc->{
                MagicQuality.others=MagicQuality.Level.MINIMAL;
                MagicQuality.reducedFlash=true;
                MagicQuality.safeTelegraphs=true;
            });
            server(()->{
                Omen.FAULT.fan(level,origin.add(-4.75,0,4.75),new Vec3(0,0,-1),1,8,33,
                    StrikeField.Height.FLOOR,0xff1133,24,false);
                Omen.SILK.field(level,origin.add(0,0,2),1.35,2.58,StrikeField.Height.HIGH,0xb07eff,24,false);
                Omen.BREACH.tube(level,origin.add(4.6,0,-4),origin.add(4.6,1,5),1.3,0x55fadc,24,false);
            });
            client.waitTicks(14);
            shot("reaction_minimal");
            client.waitTicks(12);
            server(()->{
                for(var cell:floor)
                    check(level.getBlockState(cell.pos).equals(cell.block),"A warning changed "+cell.pos);
                System.out.println("OMEN_GALLERY "+materials.length+" materials, "+floor.size()+" unchanged floor cells");
            });
        } finally {
            client.runOnClient(mc->{
                MagicQuality.others=quality;
                MagicQuality.reducedFlash=reduced;
                MagicQuality.safeTelegraphs=safe;
            });
        }
    }
}
