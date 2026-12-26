package dev.wildercord.lore;

import java.util.Locale;

/** Permanent positions in the owner's record. Slots 0..47 index the
 * satchel. The top sixteen bits encode eight decisions and outcomes.
 * Slots are explicit so reordering code cannot rewrite a save. */
public enum Keepsake {
    TORC(0, "rootcoil_serpent", 0, 26, 0x35DC84),
    LANTERN(1, "lantern_bearer", 1, 32, 0xFFCC3F),
    SPOOL(2, "hollow_matron", 2, 32, 0xB27DFF),
    ANTLERS(3, "ashen_stag", 3, 35, 0xF8783A),
    FLUTE(4, "frost_wyrmling", 4, 26, 0x7BDAFE),
    COLLAR(5, "mojito", 5, 32, 0xFCC467),
    BELL(6, "drowned_bell_warden", 6, 38, 0x65EAD9),
    KEY(7, "gravekeeper", 7, 25, 0xE9DAAA),
    SKIFF(8, "reed_crowned_ferryman", 4, 24, 0x55E4D1),
    DIVIDER(9, "glass_cartographer", 2, 34, 0x8DE8FF),
    FORKS(10, "hollow_bell", 1, 27, 0xCAADFF),
    BELLOWS(11, "kiln_widow", 5, 26, 0xFF8A42),
    LEDGER(12, "archivist", 6, 40, 0xFFE371),
    CUP(13, "cinder_warden", 3, 38, 0xFB6636),
    QUILL(14, "tide_scribe", 2, 26, 0x58CFFA),
    RODS(15, "storm_conductor", 1, 32, 0xA77AFE),
    ECLIPSE(16, "star_eater", 7, 39, 0x9A6CFF),
    CANTEEN(17, "root_guardian", 0, 40, 0xAEF45C),
    GAUNTLET(18, "kharvok", 3, 38, 0xFF703D),
    MASK(19, "nyxara", 7, 31, 0xEC70DC),
    SHIELD(20, "vaelkhor", 5, 39, 0x68EEC5),
    HORN(21, "thalassor", 4, 36, 0x2EDCFE),
    PAW(22, "timbermaul_bear", 0, 25, 0xE6AD64),
    WHORL(23, "sandmaw_wyrm", 6, 30, 0xF0974E),
    PORCELAIN(24, "yuki", 1, 28, 0xEEEFFF),
    MITT(25, "odie", 0, 44, 0xFFAB52),
    FAN(26, "freya", 2, 29, 0xFF8BAD),
    CRESCENT(27, "kuro", 7, 33, 0x9572FF),
    BOOT(28, "giant", 3, 26, 0xB8D4A4),
    SATCHEL(29, "courier_satchel", -1, 0, 0xFFCC63),
    FIREFLIES(30, "favors", -1, 32, 0xEFFF82),
    MILEPOST(31, "post", -1, 25, 0xFFA358),
    EMBER(32, "master_ember", 3, 34, 0xFF8731),
    RIME(33, "master_rime", 5, 34, 0xA9EFFF),
    THUNDER(34, "master_thunder", 1, 31, 0xFFDF68),
    GALE(35, "master_gale", 2, 23, 0xACFFE4),
    STONE(36, "master_stone", 6, 37, 0xBBDE8B),
    VERDANT(37, "master_verdant", 0, 40, 0xA1EF45),
    HOLLOW(38, "master_hollow", 7, 32, 0xBE65EB),
    STARLIT(39, "master_starlit", 6, 36, 0x6FC3FF),
    HOURGLASS(40, "master_hourglass", 2, 39, 0xF7CB67),
    CRIMSON(41, "master_crimson", 5, 33, 0xF03C56),
    TIDE(42, "master_tide", 4, 25, 0x77EAF2),
    IRON(43, "master_iron", 3, 45, 0xC1D1EA),
    DUNE(44, "master_dune", 4, 32, 0xEEB158),
    ECHO(45, "master_echo", 1, 31, 0xE7A9FA),
    DAWN(46, "master_dawn", 7, 40, 0xFFCB77),
    VENOM(47, "master_venom", 0, 33, 0x86F94E);

    public static final long GIFTS=0x0000ffffffffffffL & ~(1L<<29);
    private static final Keepsake[] PAGE=new Keepsake[48];

    static {
        for(var gift:values()){
            if(PAGE[gift.slot]!=null)throw new IllegalStateException("Duplicate "+gift.slot);
            PAGE[gift.slot]=gift;
        }
        for(var gift:PAGE)java.util.Objects.requireNonNull(gift);
    }

    public final int slot,letter,recovery,rgb;
    public final String source;
    public final String id;
    public final long bit;

    Keepsake(int slot,String source,int letter,int seconds,int rgb){
        this.slot=slot;
        this.source=source;
        this.letter=letter;
        this.recovery=seconds*20;
        this.rgb=rgb;
        this.bit=1L<<slot;
        this.id=name().toLowerCase(Locale.ROOT);
    }

    public static Keepsake at(int index){return index>=0 && index<PAGE.length?PAGE[index]:null;}
    public static Keepsake from(String source){
        for(var gift:PAGE)if(gift.source.equals(source))return gift;
        return null;
    }

    public boolean earned(long record){return this!=SATCHEL && (record&bit)!=0;}
    public static int found(long record){return Long.bitCount(record&GIFTS);}
    public static int returned(long record){return Long.bitCount((record>>>48)&255L);}
    public static boolean answered(long record,int n){return n>=0 && n<8 && (record & (1L<<(48+n)))!=0;}
    public static boolean alternative(long record,int n){return answered(record,n) && (record & (1L<<(56+n)))!=0;}
    public static boolean known(long record,int n){
        if(n<0 || n>7)return false;
        for(var gift:PAGE)if(gift.letter==n && gift.earned(record))return true;
        return false;
    }
    public static long answer(long record,int n,boolean second){
        if(!known(record,n) || answered(record,n))return record;
        long choice=1L<<(56+n);
        return (record&~choice) | (1L<<(48+n)) | (second?choice:0L);
    }
    public int ticks(long record){return answered(record,letter)?recovery*4/5:recovery;}
}
