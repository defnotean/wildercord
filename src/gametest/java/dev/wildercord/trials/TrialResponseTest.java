package dev.wildercord.trials;

import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.trials.TrialSound.*;

/** Confirm which channels actually open when the same real attacks land,
 * miss or hit a wall, a station expires or is interrupted, or a refuge is
 * occupied or left empty. TrialSteelGalleryTest and TrialStationGalleryTest
 * remain the independent damage, movement and block-state checks. */
public final class TrialResponseTest extends TrialStage {
    private enum Route { CONTACT, EVADE, WALL, INTERRUPT, EXPIRE, REFUGE, EXPOSED }
    private static final List<String> EVENTS=Arrays.stream(TrialSound.values()).map(c -> c.key).toList();
    private TrialScore score;
    private TrialStroke steel;
    private Route route;
    private int slot,image;
    private long began;
    private volatile boolean done;
    private Vec3 pylon;
    private float hp;
    private int accepted,admittedAt,limit;

    @Override protected void record() {
        server(() -> camera(-4.2,1,6.4,0,1.5,2));
        client.waitTicks(7);
        shot("trial_responses");
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)) {
            for(var boss:TrialScore.values()) for(var pass:Route.values()) {
                int id=switch(pass) {
                    case CONTACT,EVADE,WALL -> 2;
                    case INTERRUPT,EXPIRE -> 3;
                    case REFUGE,EXPOSED -> 4;
                };
                if(id==2 && boss==TrialScore.NYXARA) continue;
                watch.clear();
                server(() -> stage(boss,pass,id));
                String label=boss+" "+pass;
                for(int t=0;!done && t<170;t++) {
                    client.waitTicks(1);
                    client.runOnClient(mc -> {
                        watch.poll(mc);
                        if(film.enabled()) film.render(mc,String.format(Locale.ROOT,"trial_response_%04d",image++),label);
                    });
                    film.throttle();
                }
                until(() -> done,5);
                client.waitTicks(3);
                hear(watch,label);
                server(() -> {
                    clear();
                    if(pass==Route.WALL) wall(false);
                });
                client.waitTicks(4);
            }
        }
    }

    private BlockPos station(int i) {
        var d=VaelkhorRules.CONDUIT_OFFSETS[i];
        return center.offset(d[0],1,d[1]);
    }

    private void stage(TrialScore boss,Route pass,int id) {
        score=boss;
        route=pass;
        slot=id;
        done=false;
        began=-1;
        pylon=null;
        hp=HEALTH;
        accepted=0;
        admittedAt=-1;
        if(id==3) {
            var block=switch(score) {
                case KHARVOK -> CoopTrialContent.CRUCIBLE_VENT;
                case NYXARA -> CoopTrialContent.ASTRAL_PRISM;
                case VAELKHOR -> CoopTrialContent.LEYLINE_CONDUIT;
            };
            for(int i=0;i<4;i++) {
                var at=station(i);
                level.setBlockAndUpdate(at.below(),Blocks.CHISELED_DEEPSLATE.defaultBlockState());
                level.setBlockAndUpdate(at,block.defaultBlockState());
            }
        }
        guardian(score,id,id==4);
        if(id==2) {
            camera(-2.8,1,4.9,0,1.5,2);
            steel=score==TrialScore.KHARVOK?TrialStroke.HAMMER:TrialStroke.HALBERD;
            if(pass==Route.WALL) moveTarget(origin.add(0,0,6.41));
        } else camera(-5.4,1.2,4.7,0,1.6,0);
    }

    private void wall(boolean on) {
        for(int h=0;h<7;h++) for(int x=-5;x<=5;x++)
            level.setBlockAndUpdate(center.offset(x,h,4),(on?Blocks.STONE_BRICKS:Blocks.AIR).defaultBlockState());
    }

    @Override protected void verifyTick() {
        if(done) return;
        check(actor.isAlive() && target.isAlive(),score+" lost participant");
        if(began<0) {
            if(move()<2) return;
            check(move()==slot,score+" chose "+move());
            began=level.getGameTime();
            if(route==Route.WALL) wall(true);
        }
        int t=(int)(level.getGameTime()-began);
        if(slot==2) {
            if(t==4 && route==Route.EVADE)
                moveTarget(origin.add(steel==TrialStroke.HAMMER?1.78:4.86,0,2.71));
            if(t==steel.tell-2)
                limit=actor instanceof KharvokBoss k?k.strokeLimit():((VaelkhorBoss)actor).strokeLimit();
            if(steel.armed(t) && target.getHealth()<hp) {
                accepted++;
                admittedAt=t;
            }
            hp=target.getHealth();
            if(t==steel.duration) {
                check(accepted==(route==Route.CONTACT?1:0),score+" "+route+" contacts "+accepted);
                check((limit<steel.through)==(route==Route.WALL),score+" wall limit "+limit);
                done=true;
            }
        } else if(slot==3) {
            if(route==Route.INTERRUPT) {
                if(t==20 || t==59) {
                    var d=VaelkhorRules.CONDUIT_OFFSETS[next()];
                    camera(d[0]*.42,1.96,d[1]*.42,d[0],1.3,d[1]);
                }
                if(t==48 || t==74) press();
                if(t==74) {
                    check(move()==0 && ((TrialBoss)actor).staggered(),score+" not interrupted");
                    done=true;
                }
            } else if(move()==0) {
                check(target.getHealth()<HEALTH,score+" missed timeout");
                done=true;
            }
        } else {
            if(t==8 && route==Route.REFUGE) {
                var d=VaelkhorRules.SOAK_OFFSETS[0];
                moveTarget(origin.add(d[0],0,d[1]));
            }
            if(target.getHealth()<HEALTH) {
                boolean held=((TrialBoss)actor).soakFilledMask()!=0;
                check(held==(route==Route.REFUGE),score+" refuge state");
                done=true;
            }
        }
    }

    private int next() {
        int mask=switch(actor) {
            case KharvokBoss k -> k.ventMask();
            case NyxaraBoss n -> n.prismMask();
            case VaelkhorBoss v -> v.conduitMask();
            default -> throw new AssertionError();
        };
        check(mask!=0,score+" no lit station");
        return Integer.numberOfTrailingZeros(mask);
    }

    private boolean use(BlockPos pos) {
        return switch(score) {
            case KHARVOK -> CrucibleVentBlock.interactVent(level,pos,target);
            case NYXARA -> AstralPrismBlock.interactPrism(level,pos,target);
            case VAELKHOR -> LeylineConduitBlock.interactConduit(level,pos,target);
        };
    }

    private void press() {
        int i=next();
        BlockPos pos=station(i);
        var d=VaelkhorRules.CONDUIT_OFFSETS[i];
        moveTarget(origin.add(d[0]*.86,0,d[1]*.86));
        check(use(pos) && !use(pos),score+" duplicate station use");
        if(pylon==null) pylon=Vec3.atCenterOf(pos);
    }

    private static boolean action(String key) {
        return EVENTS.contains(key) && !key.equals(STEP.key);
    }

    private void hear(SoundCheck watch,String label) {
        var requests=watch.requested().stream().filter(TrialResponseTest::action).toList();
        var channels=watch.active().stream().filter(c -> action(c.key())).toList();
        var heard=channels.stream().map(SoundCheck.Cue::key).toList();
        check(requests.equals(heard),label+" dropped or duplicated "+requests+" heard "+heard);
        List<TrialSound> expected=switch(route) {
            case WALL -> List.of(score==TrialScore.KHARVOK?LIFT:BRACE,OBSTACLE);
            case EVADE,CONTACT -> score==TrialScore.KHARVOK?List.of(LIFT,SWING,PLANT,FISSURE)
                :List.of(BRACE,CLEAVE,route==Route.CONTACT?BITE:FOLLOW_THROUGH);
            case INTERRUPT -> switch(score) {
                case KHARVOK -> List.of(SHACKLES,QUENCH,FREE);
                case NYXARA -> List.of(PRISMS,ALIGN,SHATTER);
                case VAELKHOR -> List.of(CONDUITS,TOLL_ONE,TOLL_TWO,DAMPEN,TOLL_THREE,SILENCE);
            };
            case EXPIRE -> switch(score) {
                case KHARVOK -> List.of(SHACKLES,SCALD);
                case NYXARA -> List.of(PRISMS,REFRACT);
                case VAELKHOR -> List.of(CONDUITS,TOLL_ONE,TOLL_TWO,TOLL_THREE,TOLL_LAST,OVERLOAD);
            };
            case REFUGE,EXPOSED -> switch(score) {
                case KHARVOK -> List.of(MELTDOWN,route==Route.REFUGE?VENTED:ERUPT);
                case NYXARA -> List.of(ECLIPSE,route==Route.REFUGE?FILTERED:BLACKOUT);
                case VAELKHOR -> List.of(CATACLYSM,route==Route.REFUGE?GROUNDED:RUPTURE);
            };
        };
        var wanted=expected.stream().map(c -> c.key).toList();
        // The hilt can already be inside the target before the tip whistles
        // past. A wall may catch a weapon either before or after that whistle.
        if(route==Route.CONTACT && score==TrialScore.VAELKHOR && admittedAt<steel.tell+3)
            wanted=List.of(BRACE.key,BITE.key,CLEAVE.key);
        if(route==Route.WALL && limit>=steel.tell+3)
            wanted=List.of(wanted.getFirst(),score==TrialScore.KHARVOK?SWING.key:CLEAVE.key,OBSTACLE.key);
        check(wanted.equals(heard),label+" expected "+wanted+" heard "+heard);
        if(pylon!=null) {
            int response=score==TrialScore.VAELKHOR?3:1;
            check(channels.get(response).source().distanceTo(pylon)<.24,label+" displaced station");
        }
        System.out.println("TRIAL RESPONSE "+label+" confirmed "+channels);
    }
}
