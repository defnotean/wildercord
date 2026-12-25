package dev.wildercord.trials;

import dev.wildercord.client.fx.MagicQuality;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Exercise real arena blocks, occupancy changes and the unmitigated
 * and successful outcomes. Capture the reduced and normal effects. */
public final class TrialStationGalleryTest extends TrialStage {
    private TrialScore score;
    private boolean success,started,done;
    private int slot,initial,limit,completed;
    private float protectedLoss;
    private long begin;

    @Override protected void record(){
        var others=MagicQuality.others;
        boolean reduced=MagicQuality.reducedFlash, safe=MagicQuality.safeTelegraphs;
        try {
            for(var boss:TrialScore.values()) for(int id:List.of(3,4)) for(boolean solve:List.of(true,false)){
                client.runOnClient(mc->{
                    MagicQuality.others=solve?MagicQuality.Level.BALANCED:MagicQuality.Level.MINIMAL;
                    MagicQuality.reducedFlash=MagicQuality.safeTelegraphs=!solve;
                });
                server(()->stage(boss,id,solve));
                until(()->started,55);
                String key=boss.name().toLowerCase(java.util.Locale.ROOT);
                if(id==3){
                    until(()->age()>=15,35);
                    shot(key+(solve?"_call":"_call_quiet"));
                    until(()->age()>=40,45);
                    shot(key+(solve?"_links":"_links_quiet"));
                    if(!solve){
                        until(()->age()>=90,70);
                        shot(key+"_expire");
                    }
                } else {
                    until(()->age()>=12,28);
                    shot(key+(solve?"_open":"_quiet"));
                    until(()->age()>=30,36);
                    shot(key+(solve?"_held":"_unclaimed"));
                }
                until(()->done,96);
                server(this::clear);
            }
        } finally {
            client.runOnClient(mc->{
                MagicQuality.others=others;
                MagicQuality.reducedFlash=reduced;
                MagicQuality.safeTelegraphs=safe;
            });
        }
        check(completed==12,"Missing resolution");
        System.out.println("Trial station outcomes "+completed+" with six real block interactions");
    }

    private BlockPos pylon(int index){
        int[] offset=VaelkhorRules.CONDUIT_OFFSETS[index];
        return center.offset(offset[0],1,offset[1]);
    }

    private void stage(TrialScore boss,int id,boolean solve){
        score=boss;
        success=solve;
        slot=id;
        started=done=false;
        limit=id==3?switch(boss){
            case KHARVOK -> KharvokRules.SHACKLE_WINDOW_TICKS;
            case NYXARA -> NyxaraRules.PRISM_WINDOW_TICKS;
            case VAELKHOR -> VaelkhorRules.CONDUIT_WINDOW_TICKS;
        }:switch(boss){
            case KHARVOK -> KharvokRules.MELTDOWN_TELL_TICKS;
            case NYXARA -> NyxaraRules.ECLIPSE_TELL_TICKS;
            case VAELKHOR -> VaelkhorRules.CATACLYSM_TELL_TICKS;
        };
        var block=switch(boss){
            case KHARVOK -> CoopTrialContent.CRUCIBLE_VENT;
            case NYXARA -> CoopTrialContent.ASTRAL_PRISM;
            case VAELKHOR -> CoopTrialContent.LEYLINE_CONDUIT;
        };
        for(int i=0;i<4;i++){
            var pos=pylon(i);
            level.setBlockAndUpdate(pos.below(),Blocks.CHISELED_DEEPSLATE.defaultBlockState());
            level.setBlockAndUpdate(pos,block.defaultBlockState());
        }
        guardian(boss,slot,id==4);
        if(id==4)camera(-11.8,4.25,-1.46,-7.5,.31,-7.5);
    }

    private int mask(){
        return switch(actor){
            case KharvokBoss k -> slot==3?k.ventMask():k.soakFilledMask();
            case NyxaraBoss n -> slot==3?n.prismMask():n.soakFilledMask();
            case VaelkhorBoss v -> slot==3?v.conduitMask():v.soakFilledMask();
            default -> throw new AssertionError();
        };
    }

    private void lamps(){
        for(int i=0;i<4;i++){
            boolean lit=level.getBlockState(pylon(i)).getValue(BlockStateProperties.LIT);
            check(lit==((mask()&(1<<i))!=0),score+" lamp "+i+" differs from mask "+mask());
        }
    }

    private boolean use(BlockPos pos){
        return switch(score){
            case KHARVOK -> CrucibleVentBlock.interactVent(level,pos,target);
            case NYXARA -> AstralPrismBlock.interactPrism(level,pos,target);
            case VAELKHOR -> LeylineConduitBlock.interactConduit(level,pos,target);
        };
    }

    private int first(){return Integer.numberOfTrailingZeros(mask());}

    private void close(){
        int i=first(),before=mask();
        var pos=pylon(i);
        int[] at=VaelkhorRules.CONDUIT_OFFSETS[i];
        moveTarget(origin.add(at[0]*.86,0,at[1]*.86));
        check(use(pos) && mask()==(before^(1<<i)),score+" failed to resolve "+i);
        check(!use(pos),score+" repeated interaction");
        lamps();
    }

    private long age(){return level.getGameTime()-begin;}

    @Override protected void verifyTick(){
        if(done)return;
        if(!started){
            if(move()<2)return;
            check(move()==slot,score+" unexpected "+move()+" wanted "+slot);
            begin=level.getGameTime();
            started=true;
            initial=mask();
            if(slot==3){
                check(Integer.bitCount(initial)==2 && !use(pylon(first())),score+" wrong lights or distant activation");
                int[] p=VaelkhorRules.CONDUIT_OFFSETS[first()];
                camera(p[0]*.55,1.94,p[1]*.66,p[0],1.66,p[1]);
            } else check(initial==0,score+" refuge already filled");
        }
        long t=age();
        check(actor.isAlive() && target.isAlive(),score+" lost actor");
        if(t<limit)check(HEALTH==target.getHealth(),score+" early damage "+t);
        if(slot==3){
            lamps();
            if(t==25){
                int[] p=VaelkhorRules.CONDUIT_OFFSETS[first()];
                camera(p[0]*.24,6.3,p[1]*1.56,p[0]*.56,1.69,p[1]*.58);
            }
            if(success && (t==54 || t==68))close();
            if(success && t==68){
                check(mask()==0 && ((TrialBoss)actor).staggered() && move()==0,score+" missing stagger");
                done=true;
            }
            if(!success && t==limit){
                check(mask()==0 && !((TrialBoss)actor).staggered() && move()==0 && target.getHealth()<HEALTH,score+" missing timeout");
                done=true;
            }
        } else {
            double[] o=VaelkhorRules.SOAK_OFFSETS[0];
            Vec3 pad=origin.add(o[0],0,o[1]);
            if(t==2)moveTarget(pad.add(VaelkhorRules.SOAK_RADIUS+.0625,0,0));
            if(t==6)check(mask()==0,score+" outside counted");
            if(t==16){
                if(success)moveTarget(pad.add(VaelkhorRules.SOAK_RADIUS-.0625,0,0));
                else camera(-6.83,.33,-2.11,-7.54,.39,-7.5);
            }
            if(t>=19)check(mask()==(success?1:0),score+" occupancy "+mask()+" at "+t);
            if(t==limit){
                float loss=HEALTH-target.getHealth();
                check(loss>0,score+" no damage");
                if(success)protectedLoss=loss;
                else check(loss>protectedLoss*2,score+" failure "+loss+" protected "+protectedLoss);
                done=true;
            }
        }
        var sites=TrialStation.active((TrialBoss)actor,t);
        if(done) {
            check(sites.isEmpty(),score+" stale signal");
            completed++;
        } else if(slot==3){
            check(sites.size()==Integer.bitCount(mask()),score+" active objectives");
            for(var site:sites)check(level.getBlockState(BlockPos.containing(site.floor()).above())
                .getValue(BlockStateProperties.LIT),score+" beacon not on active block");
        } else {
            check(sites.size()==1 && sites.getFirst().held()==(mask()!=0),score+" wrong refuge state");
        }
    }
}
