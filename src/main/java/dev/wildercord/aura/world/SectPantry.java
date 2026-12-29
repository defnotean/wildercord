package dev.wildercord.aura.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** The refectory owns the ingredients. Only the resident who actually
 * reached the larder carries a reserved batch. Unloading the chunk, a
 * second cook or moving the sun never copies a meal. */
public final class SectPantry extends SavedData {
    public enum Supply { WHEAT, WATER, FISH, GAME, GREENS }
    public enum Dish {
        NONE(0), FLATBREAD(7), BROTH(10), FISH_CAKES(13), HOTPOT(14), DUMPLINGS(17);
        public final int food;
        Dish(int food){this.food=food;}
        public String id(){return name().toLowerCase(Locale.ROOT);}
        static Dish read(int id){return id>=0 && id<values().length?values()[id]:NONE;}
    }

    private static final Codec<Integer> COUNT=Codec.intRange(0,96);
    public record Stock(long address,int wheat,int water,int fish,int game,int greens,
                        int portions,Dish dish,int pots,int eaten,int deliveries){
        static final Codec<Stock> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.LONG.fieldOf("address").forGetter(Stock::address),
            COUNT.fieldOf("wheat").forGetter(Stock::wheat),
            COUNT.fieldOf("water").forGetter(Stock::water),
            COUNT.fieldOf("fish").forGetter(Stock::fish),
            COUNT.fieldOf("game").forGetter(Stock::game),
            COUNT.fieldOf("greens").forGetter(Stock::greens),
            COUNT.fieldOf("portions").forGetter(Stock::portions),
            Codec.INT.xmap(Dish::read,Dish::ordinal).fieldOf("menu").forGetter(Stock::dish),
            Codec.INT.fieldOf("pots").forGetter(Stock::pots),
            Codec.INT.fieldOf("eaten").forGetter(Stock::eaten),
            Codec.INT.fieldOf("deliveries").forGetter(Stock::deliveries)
        ).apply(i,Stock::new));

        // Yesterday's buns remain when the party first comes over the ridge.
        public Stock(long address){this(address,6,3,0,0,3,16,Dish.FLATBREAD,0,0,0);}
        public int count(Supply kind){
            return switch(kind){
                case WHEAT->wheat;
                case WATER->water;
                case FISH->fish;
                case GAME->game;
                case GREENS->greens;
            };
        }
        public Dish recipe(){
            if(portions>=24 || wheat<2)return Dish.NONE;
            if(water==0)return Dish.FLATBREAD;
            if(game>0 && fish>0 && greens>0)return Dish.DUMPLINGS;
            if(game>0 && game>=fish)return Dish.HOTPOT;
            if(fish>0)return Dish.FISH_CAKES;
            return greens>0?Dish.BROTH:Dish.FLATBREAD;
        }
        public boolean low(){
            return portions<12 && (wheat<2 || water==0 || greens+game+fish==0);
        }
    }

    private static final Codec<SectPantry> CODEC=Stock.CODEC.listOf().xmap(SectPantry::new,
        pantry->List.copyOf(pantry.stock.values()));
    private static final SavedDataType<SectPantry> TYPE=new SavedDataType<>(
        Wildercord.id("school_pantry"),SectPantry::new,CODEC,null);
    private final Map<Long,Stock> stock=new HashMap<>();

    public SectPantry(){}
    private SectPantry(List<Stock> sites){for(var s:sites)stock.put(s.address,s);}
    public static SectPantry of(ServerLevel level){
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    private void store(Stock s){
        stock.put(s.address,s);
        setDirty();
    }
    public Stock at(long house){return stock.computeIfAbsent(house,Stock::new);}
    public boolean bring(long house,Supply kind,int amount){
        var s=at(house);
        if(amount<=0 || amount>96-s.count(kind))return false;
        store(new Stock(house,s.wheat+(kind==Supply.WHEAT?amount:0),
            s.water+(kind==Supply.WATER?amount:0),s.fish+(kind==Supply.FISH?amount:0),
            s.game+(kind==Supply.GAME?amount:0),s.greens+(kind==Supply.GREENS?amount:0),
            s.portions,s.dish,s.pots,s.eaten,s.deliveries+1));
        return true;
    }
    /** A single delivery. Keep the finished meal and any portion
     * already promised to a pupil. Each ingredient stops at the usual capacity. */
    public void grant(long house,Supply filling){
        var s=at(house);
        store(new Stock(house,Math.min(96,s.wheat+8),Math.min(96,s.water+4),
            Math.min(96,s.fish+(filling==Supply.FISH?4:0)),
            Math.min(96,s.game+(filling==Supply.GAME?4:0)),
            Math.min(96,s.greens+(filling==Supply.GREENS?4:0)),
            s.portions,s.dish,s.pots,s.eaten,s.deliveries+1));
    }

    public Dish reserve(long house){
        var s=at(house);
        var dish=s.recipe();
        if(dish==Dish.NONE)return dish;
        store(new Stock(house,s.wheat-2,s.water-(dish==Dish.FLATBREAD?0:1),
            s.fish-(dish==Dish.DUMPLINGS || dish==Dish.FISH_CAKES?1:0),
            s.game-(dish==Dish.DUMPLINGS || dish==Dish.HOTPOT?1:0),
            s.greens-(dish==Dish.DUMPLINGS || dish==Dish.BROTH?1:0),
            s.portions,s.dish,s.pots,s.eaten,s.deliveries));
        return dish;
    }
    public void finish(long house,Dish meal){
        if(meal==Dish.NONE)return;
        var s=at(house);
        // Yesterday's side dishes join today's table. A poor harvest
        // still gets everyone a small, less filling piece of bread.
        store(new Stock(house,s.wheat,s.water,s.fish,s.game,s.greens,
            Math.min(96,s.portions+22),meal,s.pots+1,s.eaten,s.deliveries));
    }
    /** The pupil takes the larger half in odd portions. A visitor
     * shares the same bowl rather than consuming a second pupil's ration. */
    Dish split(long house,DiscipleLife pupil,long now){
        var s=at(house);
        return take(s,pupil,now,s.dish.food-s.dish.food/2);
    }
    public Dish serve(long house,DiscipleLife guest,long now){
        var s=at(house);
        return take(s,guest,now,s.dish.food);
    }
    private Dish take(Stock s,DiscipleLife guest,long now,int nutrition){
        if(s.portions==0 || guest.ateRecently(now) || !guest.feed(nutrition,now))return Dish.NONE;
        store(new Stock(s.address,s.wheat,s.water,s.fish,s.game,s.greens,s.portions-1,
            s.dish,s.pots,s.eaten+1,s.deliveries));
        return s.dish;
    }
}
