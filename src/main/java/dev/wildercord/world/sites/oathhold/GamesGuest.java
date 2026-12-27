package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.MastersRules;
import static dev.wildercord.aura.world.SectCast.*;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;

/** One guest in the colours of each school. The extra two walkers
 * under each arch have their own city jobs and routes on market days. */
public record GamesGuest(int school,SectCast role,String name) {
    private static final SectCast[] GROUP={COPYIST,SPRINTER,INSTRUCTOR,ORCHARD,HERBALIST,ELDER,ANGLER,READER,
        ARCHIVIST,DANCER,WANDERER,SENTINEL,GARDENER,RUNNER,INNER,VOTARY};
    private static final GamesGuest[] VISITORS=visitors();
    private static GamesGuest[] visitors(){
        var list=new GamesGuest[GROUP.length];
        for(int i=0;i<list.length;i++){
            var student=GROUP[i];
            list[i]=new GamesGuest(i,student,student.nameIn(17+257*i));
        }
        return list;
    }
    public static GamesGuest find(int index){
        int place=GamesRoad.position(index);
        if(index<0 || place<21 || place>28)return null;
        int school=place-21+(GamesRoad.road(index)==MOON?8:0);
        return VISITORS[school];
    }
    public String banner(){
        String word=MastersRules.schoolId(school);
        return Character.toUpperCase(word.charAt(0))+word.substring(1);
    }
    public static String title(int index){
        var road=GamesRoad.road(index);
        int seat=GamesRoad.position(index);
        if(seat<2)return TrialPair.name(road,seat);
        if(road==MOON && seat==11)return "Enna Halden";
        var guest=find(index);
        return guest==null?null:guest.name();
    }
}
