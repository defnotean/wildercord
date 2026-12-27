package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.FairDay.*;

public class IronPeopleTest extends FairWalk {
    private void visit(FairDay fair,String name,int n){
        square(fair);
        String tag=name.toLowerCase(java.util.Locale.ROOT);
        shot("work",-4,3.351,8.49,-4,2.983,6);
        witness(name,tag,n);
        server(()->check(FolkTalk.book(user()).find("dawn/"+name.toUpperCase(java.util.Locale.ROOT))==(1<<n),name));
        witness(name,tag+"_return",1-n);
        server(()->check(FolkTalk.book(user()).find("dawn/"+name.toUpperCase(java.util.Locale.ROOT))==3,name));
    }
    @Override protected void record(){
        visit(WHEEL,"Hedda",0);
        visit(KILNS,"Eri",1);
        visit(KETTLE,"Ommi",1);
        visit(ROOKERY,"Ari",0);
    }
}
