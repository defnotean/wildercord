package dev.wildercord.folk;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Quilt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.NumberNine.*;
import static dev.wildercord.folk.NumberNineMap.*;
import static dev.wildercord.folk.RoadTrip.id;

/** Her first choice comes from the patch at the time of asking. Turning
 * the quilt later never rewrites an address already given to the clerk. */
record NumberNineBed(OathholdCitizen actor,ServerPlayer p) {
    static final int OPEN=21000;
    private static final int ASK=OPEN+1,PAST=OPEN+2,READ=OPEN+3,LESSON=OPEN+4,NEXT=OPEN+5,
        WAIT=OPEN+6,SHARE=OPEN+7,STORY=OPEN+8,FIRST=OPEN+10;
    private static final List<Sign> MARKS=List.of(Sign.BELL,Sign.BLOSSOM,Sign.FIRE,Sign.HIVE);
    private static final Choice HOME=button("bed_back",0),BACK=button("our_door",OPEN),USE=button("use",LESSON);
    private long tick(){return p.level().getGameTime();}
    private long day(){return RoadTale.day(p);}
    private static Page answer(String key,Object... args){return new Page(words(key,args),0,BACK,HOME);}
    private static String clerk(NumberNineMap map){return RoadHand.SURVEYOR.name(map.hut().writer());}
    private void rustle(){
        p.level().playSound(null,actor.blockPosition(),SoundEvents.BOOK_PAGE_TURN,SoundSource.NEUTRAL,.37F,.88F);
    }
    private Page begin(int route){
        boolean number=Quilt.read(p).turned(Keepsake.WHORL);
        if(route==PAST)return new Page(words(number?"brother":"paint"),0,button("accept",ASK),HOME);
        if(route!=ASK)return new Page(words(number?"wait_nine":"wait_blue"),0,
            button("accept",ASK),button("more",PAST),HOME);
        var map=NumberNineMap.start(actor.workplace(),number,day(),tick());
        save(p,map);
        memory(actor,p,CONFIDENCE,number?"number":"door");
        guide(p,map);
        return answer("directions");
    }
    private Page letter(NumberNineMap map,int route){
        if(route!=READ)return new Page(words(map.lettered()?"arrived":"folded",clerk(map)),0,
            button(map.lettered()?"open_letter":"open_frame",READ),HOME);
        var next=map.deliver(actor.workplace(),day(),tick());
        if(next==map)return answer("changed");
        var compass=NumberNineCompass.find(p,map);
        if(compass.isEmpty())return answer("missing_letter");
        save(p,next);
        NumberNineCompass.update(p,next,compass,Bearing.DOOR);
        memory(actor,p,KEPT,next.lettered()?"received":"picture");
        rustle();
        guide(p,next);
        String key=(next.lettered()?"read":"saw")+(next.numeral()?"_nine":"_blue");
        return new Page(words(key),0,USE,button("talk",STORY),HOME);
    }
    private Page requests(NumberNineMap map){
        var options=new ArrayList<Choice>();
        for(int i=0;i<MARKS.size();i++){
            var sign=MARKS.get(i);
            if(map.last().isPresent() && map.last().get().mark()==sign)continue;
            options.add(button("take."+id(sign),FIRST+i));
        }
        options.add(HOME);
        return new Page(words("window"),options,0);
    }
    private Page postcard(NumberNineMap map,int route){
        var sign=map.requested().orElseThrow();
        if(map.copy().isPresent()){
            var where=map.copy().get();
            if(route!=SHARE)return new Page(words("show",words("sign."+id(sign)),where.getX(),where.getZ()),0,
                button("give",SHARE),HOME);
            var next=map.share(actor.workplace(),day(),tick());
            if(next==map)return answer("changed");
            var needle=NumberNineCompass.find(p,map);
            if(needle.isEmpty())return answer("missing_letter");
            save(p,next);
            NumberNineCompass.update(p,next,needle,Bearing.CARD);
            memory(actor,p,SHARED,"card."+id(sign));
            rustle();
            return answer("thanks."+id(sign));
        }
        if(route==WAIT){
            save(p,map.defer());
            return answer("all_right");
        }
        return new Page(words("ask."+id(sign)),0,button("defer",WAIT),USE,HOME);
    }
    private Page after(NumberNineMap map,int route){
        if(route==LESSON)return new Page(words("lesson"),0,button("talk",STORY),BACK,HOME);
        if(route==STORY){
            if(map.last().isEmpty())return answer(map.lettered()?"after_text":"after_frame");
            var last=map.last().get();
            return answer("recall."+id(last.mark()),last.at().getX(),last.at().getZ());
        }
        if(map.requested().isPresent())return postcard(map,route);
        if(map.canAsk(day(),tick())){
            if(route==NEXT)return requests(map);
            if(route>=FIRST && route<FIRST+MARKS.size()){
                var next=map.invite(MARKS.get(route-FIRST),day(),tick());
                if(next==map)return answer("changed");
                save(p,next);
                guide(p,next);
                return postcard(next,OPEN);
            }
        }
        var options=new ArrayList<Choice>();
        if(map.canAsk(day(),tick()))options.add(button("what_next",NEXT));
        options.add(button("talk",STORY));
        options.add(USE);
        options.add(HOME);
        var changed=Quilt.read(p).turned(Keepsake.WHORL)!=map.numeral();
        String key=changed?"turned":map.day()>=day()?"later":map.lettered()?"again_words":"again_image";
        return new Page(words(key,clerk(map)),options,0);
    }
    Page page(int route){
        var map=survey(p);
        if(map==null)return begin(route);
        return switch(map.step()){
            case ASK -> answer("directions");
            case FIELD -> answer("road");
            case TRACE,DRY -> answer("waiting");
            case SEALED -> letter(map,route);
            case READ -> after(map,route);
        };
    }
}
