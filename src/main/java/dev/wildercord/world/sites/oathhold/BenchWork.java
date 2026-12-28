package dev.wildercord.world.sites.oathhold;

/** The apron, two-handed work and conversation travel with the artisan.
 * A visiting worker need not have a guild address. */
public interface BenchWork extends Procession {
    GuildSquare.Trade craft();
    int trim();
    int rhythm();
    boolean speaking(double time);
    default int duty(){return 0;}
    default boolean bench(){return duty()<2;}
}
