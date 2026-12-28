package dev.wildercord.world.sites.oathhold;

import net.minecraft.server.level.ServerPlayer;

/** The combat fixture is outside town. FerrymanTest earns the same
 * state in a separate world through both practice halls and Ollie. */
public final class GloveOutfit {
    private GloveOutfit(){}
    public static void dress(ServerPlayer p,int color){
        FerryKnot.save(p,FerryKnot.book(p).record(-1,4).record(1,4).knot(color));
    }
}
