package dev.wildercord.cast;

import dev.wildercord.content.dungeons.DungeonAltarBlock;
import dev.wildercord.content.dungeons.DungeonBlocks;
import dev.wildercord.gametest.ScoreGallery;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** The other 24 vault attacks actually pursue, collide with terrain,
 * depend on the flood, or leave hazards. Drive their real server clocks.
 * Bounds below are observation windows, not an alternate hit resolver. */
public final class KeeperReactionsTest extends ScoreGallery {
    private String keeper, name;
    private int tell, first, last, late;
    private boolean wet, basin, rods;
    private List<BlockPos> conductors;
    private static final List<String> HALLS=List.of("tide_scribe","star_eater","storm_conductor","root_guardian");

    @Override protected void record() {
        for(String s:HALLS) {
            keeper=s;
            int top=s.equals("tide_scribe") || s.equals("root_guardian")?9:10;
            for(int id=1;id<=top;id++) {
                if(KeeperDance.of(s,id)==null) runAction(id,null);
            }
        }
        check(expected==24 && hits==expected && dodges==expected,"Reactive coverage "+hits+"/"+dodges+" expected "+expected);
        System.out.println("Vault confirmed "+hits+" contacts and "+dodges+" escapes");
    }

    @Override protected void enter() {
        int hall=HALLS.indexOf(keeper);
        name=switch(hall) {
            case 0 -> switch(slot) {
                case 2 -> "script"; case 3 -> "whirlpool"; case 4 -> "riptide";
                case 8 -> "dive"; default -> "tide_call";
            };
            case 1 -> switch(slot) {
                case 1 -> "volley"; case 2 -> "lance"; case 3 -> "plunge"; case 5 -> "gaze";
                case 6 -> "cage"; case 7 -> "starfall"; default -> "gather";
            };
            case 2 -> switch(slot) {
                case 1 -> "downbeat"; case 4 -> "fermata"; case 7 -> "ball";
                case 8 -> "chord"; default -> "counterpoint";
            };
            default -> switch(slot) {
                case 1 -> "spears"; case 3 -> "seeds"; case 4 -> "sap"; case 5 -> "creep";
                case 7 -> "uproot"; case 8 -> "pollen"; default -> "canopy";
            };
        };
        wet=List.of("whirlpool","riptide","dive").contains(name);
        basin=wet || name.equals("tide_call");
        rods=name.equals("chord") || name.equals("ball") || name.equals("downbeat");
        if(basin) basin(true);
        if(rods) conductors(true);
        Vec3 start=switch(name) {
            case "whirlpool" -> origin.add(1.96,0,-2);
            case "counterpoint" -> origin.add(1,0,5);
            case "pollen" -> origin.add(0,0,3.1);
            case "chord" -> origin.add(3,0,5);
            case "gather" -> origin.add(0,0,3.6);
            case "ball" -> origin.add(0,0,4);
            default -> origin.add(0,0,5);
        };
        challenger(start);
        DungeonBoss boss=switch(hall) {
            case 0 -> DungeonEntities.TIDE_SCRIBE.create(level,EntitySpawnReason.COMMAND);
            case 1 -> DungeonEntities.STAR_EATER.create(level,EntitySpawnReason.COMMAND);
            case 2 -> DungeonEntities.STORM_CONDUCTOR.create(level,EntitySpawnReason.COMMAND);
            default -> DungeonEntities.ROOT_GUARDIAN.create(level,EntitySpawnReason.COMMAND);
        };
        actor=boss;
        boss.snapTo(origin.x,origin.y+(hall==0?.5:hall==1?.63:0),origin.z+(basin?-2:0),0,0);
        boss.setYHeadRot(0);
        boss.setYBodyRot(0);
        boss.setPersistenceRequired();
        level.addFreshEntity(boss);
        boss.setTarget(target);
        boss.home=center;
        if(basin) {
            var scribe=(TideScribe)actor;
            scribe.forceTide(wet);
            check(scribe.flooded()==wet,"Expected wet="+wet);
        }
        if(name.equals("gather")) scatter((StarEater)boss);
        boss.moveTarget=target;
        boss.beginMove(level,slot,target);
        tell=boss.moveTell;
        first=tell+1;
        last=first+switch(name) {
            case "script" -> TideScribeRules.SCRIPT_FUSE;
            case "whirlpool" -> 6;
            case "riptide" -> 7;
            case "dive" -> TideScribeRules.DIVE_HUNT;
            case "tide_call" -> 16;
            case "volley" -> 10;
            case "lance" -> 6;
            case "plunge" -> StarEaterRules.PLUNGE_FALL;
            case "cage" -> StarEaterRules.cageShut(1);
            case "starfall" -> 17;
            case "gather" -> 8;
            case "fermata" -> StormConductorRules.FERM_EVERY;
            case "ball" -> 37;
            case "chord" -> 4;
            case "seeds" -> RootGuardianRules.SEEDS_FLIGHT;
            case "sap" -> 4;
            case "creep" -> 16;
            case "uproot" -> 16;
            case "pollen" -> RootGuardianRules.CLOUD_EVERY;
            default -> 0;
        };
        late=0;
        camera(wet?-8.77:-6.7,wet?6.5:4.6,wet?14.4:12.87,0,name.equals("plunge")?3.25:1.23,2.1);
        System.out.println("Starting "+name+" hit="+damage+" tell="+tell+" through="+last);
    }

    @Override protected int move() { return ((DungeonBoss)actor).currentMove(); }
    @Override protected void photograph() {
        until(() -> age()>=tell-3,75);
        shot("tell_"+name);
        until(() -> done || age()>=last,105);
        shot("hit_"+name);
    }

    @Override protected void reactive() {
        int t=age();
        check(level.getEntitiesOfClass(DungeonBoss.class,actor.getBoundingBox().inflate(30)).size()==1,
            name+" overlapping encounters");
        if(damage) {
            if(t==tell-5 && name.equals("sap")) moveTarget(origin.add(-1.39,0,4.8));
            if(t==first+1 && name.equals("fermata")) moveTarget(origin.add(1.6,0,5));
        } else {
            boolean away=switch(name) {
                case "script" -> t==first+2;
                case "whirlpool","riptide","tide_call","pollen","chord","counterpoint","gather" -> t==2;
                case "volley" -> t==first;
                case "dive" -> t==first+26;
                case "fermata","sap" -> false;
                case "ball" -> t==tell+8;
                case "downbeat" -> t==2;
                case "creep" -> t==tell+3;
                default -> t==tell-2;
            };
            if(away) {
                var to=switch(name) {
                    case "tide_call" -> origin.add(0,0,-6);
                    case "downbeat" -> origin.add(-5,0,4.31);
                    case "ball" -> origin.add(-7,0,7);
                    case "counterpoint" -> origin.add(-1,0,5);
                    case "chord" -> origin.add(-3,0,-5);
                    case "whirlpool","riptide","dive" -> origin.add(7,0,5);
                    default -> origin.add(9.33,0,-7.64);
                };
                moveTarget(to);
            }
        }
        if(target.getHealth()<HEALTH) {
            check(t>=first,name+" early hit at "+t);
            check(target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==actor,
                name+" wrong owner at "+t+" "+target.getLastDamageSource());
            confirmed(true,name+" at "+t);
            late=t;
            done=true;
        } else if(t>=last) {
            confirmed(false,name+" at "+t+" move="+move());
            done=true;
        }
    }

    @Override protected void leave() {
        if(basin) {
            ((TideScribe)actor).forceTide(false);
            basin(false);
        }
        if(rods) conductors(false);
        System.out.println("VAULT "+name+" hit="+damage+" at="+late+" hp="+target.getHealth());
    }

    private void conductors(boolean add) {
        conductors=List.of(center.offset(-5,0,5),center.offset(1,0,5),center.offset(6,0,5));
        // The two quiet rods are on the far side. Keep them off the
        // chase route when testing the ball's touch.
        if(name.equals("ball")) conductors=List.of(center.offset(-5,0,-5));
        if(name.equals("downbeat")) conductors=List.of(center.offset(-5,0,5));
        for(var at:conductors) level.setBlockAndUpdate(at,
            add?Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState():Blocks.AIR.defaultBlockState());
    }

    private void basin(boolean add) {
        for(int x=-13;x<=13;x++) for(int z=-13;z<=13;z++) {
            int r=x*x+z*z;
            if(r<=144 || r>169) continue;
            for(int y=0;y<2;y++) level.setBlockAndUpdate(center.offset(x,y,z),
                (add?Blocks.DARK_PRISMARINE:Blocks.AIR).defaultBlockState());
        }
        level.setBlockAndUpdate(center,add?DungeonBlocks.ALTAR.defaultBlockState()
            .setValue(DungeonAltarBlock.KIND,DungeonAltarBlock.Kind.TIDE)
            .setValue(DungeonAltarBlock.AWAKE,true):Blocks.AIR.defaultBlockState());
    }

    /** A deterministic shard on the far side, left over from a broken
     * shield. The Star-Eater itself recalls, moves and collides with it. */
    @SuppressWarnings("unchecked")
    private void scatter(StarEater star) {
        star.setState(DungeonBoss.EXPOSED,true);
        try {
            var field=StarEater.class.getDeclaredField("strewn");
            field.setAccessible(true);
            var fallen=(List<Vec3>)field.get(star);
            fallen.add(origin.add(0,0,7));
        } catch(ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
