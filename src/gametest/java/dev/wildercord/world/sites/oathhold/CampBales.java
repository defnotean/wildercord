package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Postbag;
import net.minecraft.server.level.ServerPlayer;

/** Camp fixtures skip the conversations, never the proof, payment or
 * choice checks. FourPillowsTest drives the real menus for each slot. */
public final class CampBales {
    private CampBales(){}
    public static void bring(ServerPlayer p,int n,boolean wind){
        if(n<1 || n>45 || Quilt.read(p).size()!=0)throw new IllegalArgumentException();
        for(int i=1;i<n;i++)square(p,i,i%2==0);
        square(p,45,wind);
    }
    private static void square(ServerPlayer p,int i,boolean wind){
        var f=WardFolk.get(i);
        var k=f.story().gift();
        if(!Postbag.grant(p,k))throw new AssertionError("missing proof "+k);
        Quilt.visit(p,f,1);
        Quilt.visit(p,f,wind?3:2);
    }
}
