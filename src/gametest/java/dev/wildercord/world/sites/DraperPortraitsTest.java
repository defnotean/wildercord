package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.FairDay.*;

public class DraperPortraitsTest extends FairWalk {
    @Override protected int fieldOfView(){return 75;}
    private void visit(FairDay fair,String name,int n){
        square(fair);
        String tag=name.toLowerCase(java.util.Locale.ROOT);
        shot("work",-4,3.287,8.771,-4,3.051,6);
        shot("tools",-4.531,3.582,8.017,-4,3.239,6);
        shot("coat",-3.13,3.133,8.414,-4,3.05,6);
        witness(name,tag,n);
        server(()->check(FolkTalk.book(user()).find("dawn/"+name.toUpperCase(java.util.Locale.ROOT))==(1<<n),name));
        witness(name,tag+"_return",1-n);
        server(()->check(FolkTalk.book(user()).find("dawn/"+name.toUpperCase(java.util.Locale.ROOT))==3,name));
    }
    @Override protected void record(){
        visit(LOOM,"Vera",1);
        visit(SPICE,"Bala",0);
        visit(CAKE,"June",1);
        visit(ORCHARD,"Ivo",0);
    }
}
