package dev.wildercord.aura.world;

import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.FolkTalk.Speaker;
import dev.wildercord.folk.VisitorBook;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Each seat has an introduction, a story, an open question and two
 * endings. Friends refer to each other by the same names as on the
 * school roll. A private answer never changes a different visitor's story. */
public record SectVoice(SectMember student) implements Speaker {
    private static final int HOME=0, STORY=1, TURN=2, ASK=3, YES=4, NO=5, FRIEND=6, TODAY=7,
        SCHOOL=8, REMEMBER=9, TRIAL=10, RESPONSE=11;

    private static Component text(String key,Object... args){
        return Component.translatable("sect.wildercord.talk."+key,args);
    }

    private SectCast pupil(){return student.person();}
    @Override public String key(){return student.visitorKey(pupil());}
    @Override public long context(){return student.exchange().context(student);}
    @Override public boolean admits(ServerPlayer guest){
        return !student.talkingWithAnother(guest) && student.outing.permits(guest)
            && student.exchange().admits(student,guest)
            && (!student.company().busy() || student.company().with(guest));
    }
    @Override public Component place(){return Component.translatable("sect.wildercord.school."+house());}
    private String house(){return MastersRules.schoolId(student.school());}

    private Component mine(String key){
        return text(pupil().rig()+"."+key,pupil().friend().nameIn(student.campus()),place());
    }

    private Choice button(String label,int target){
        return new Choice(text("ask."+label),target);
    }

    @Override public void listen(ServerPlayer player,boolean first,boolean finished){
        student.speak(player,first,finished);
        if(student.resident())dev.wildercord.world.sites.oathhold.CourtMap.visit(player,student);
        if(first && student.resident())dev.wildercord.lore.KeepsakePowers.remember(player,student.blockPosition());
    }

    private Component current(SectDay.Plan plan){
        if(plan.event()==SectDay.Incident.NONE){
            return text("doing."+lower(plan.duty()),place());
        }
        var pair=SectDay.pair(plan.event());
        boolean witness=pair.witness()==pupil();
        String other=(witness?pair.pupil():pair.witness()).nameIn(student.campus());
        return text(lower(plan.event())+"."+lower(plan.beat())+(witness?".witness":".pupil"),other);
    }

    private static String lower(Enum<?> value){return value.name().toLowerCase(Locale.ROOT);}

    @Override public int meters(ServerPlayer guest){
        return 1<<28 | student.food() | student.energy()<<7 | student.strength()<<14
            | Friendship.of(guest,student).affinity()<<21;
    }

    @Override public Page page(ServerPlayer guest,int route,VisitorBook book){
        if(!student.outing.permits(guest))return new Page(Component.literal("I'm helping someone else just now."),0);
        if(student.resident() && SchoolVisit.accepts(route))return student.exchange().answer(student,guest,route);
        if(route!=HOME)student.exchange().aside(student,guest);
        if(student.resident() && SectOutingTalk.accepts(route))return SectOutingTalk.page(student,guest,route);
        if(TheBandage.accepts(route)){
            var lesson=TheBandage.find(student,guest);
            return lesson==null?TheBandage.gone():lesson.choose(route);
        }
        if(route>=dev.wildercord.lore.RoadLetters.POST)
            return dev.wildercord.lore.RoadLetters.read(guest,student,route,
                ()->Friendship.record(guest,student,Friendship.Part.LETTER,16,0));
        if(student.resident() && SchoolPledge.accepts(route))return SchoolPledge.answer(guest,student,route);
        if(student.resident() && dev.wildercord.world.sites.oathhold.FeatherPost.accepts(route))
            return new dev.wildercord.world.sites.oathhold.FeatherPost(guest,student).answer(route);
        if(student.resident() && CourtStory.accepts(route))return new CourtStory(guest,student).reply(route);
        if(route>=SectVisits.COMPANY)return new SectVisits(student,guest,book).choose(route);
        if(route==YES || route==NO)Friendship.record(guest,student,Friendship.Part.STORY,11,0);
        var page=page(route,book);
        if(route==SCHOOL && student.resident()){
            dev.wildercord.world.sites.oathhold.SeventhPane.learn(guest,student,house());
            var letter=dev.wildercord.lore.RoadLetters.offer(page);
            var bird=dev.wildercord.world.sites.oathhold.FeatherPost.offer(guest,student,letter);
            return SchoolPledge.offer(guest,student,bird);
        }
        if(route!=HOME || !student.resident())return page;
        Friendship.record(guest,student,Friendship.Part.CHAT,2,0);
        var menu=new java.util.ArrayList<>(page.menu());
        var injury=TheBandage.find(student,guest);
        if(injury!=null)menu.replaceAll(option->option.next()==TODAY?injury.topic():option);
        else if(student.exchange().offer(student,guest))menu.replaceAll(option->option.next()==TODAY?SchoolVisit.ask():option);
        menu.add(SectVisits.ask("company",SectVisits.COMPANY));
        menu.add(SectVisits.ask("help",SectVisits.HELP));
        return new Page(page.words(),menu,page.remember());
    }

    @Override public Page page(int route,VisitorBook book){
        int step=book.find(key());
        SectCast friend=pupil().friend();
        int met=book.find(student.visitorKey(friend));
        var plan=student.plan();
        var back=button("back",HOME);
        var today=button(plan.event()==SectDay.Incident.NONE?"doing":"happened",TODAY);
        var local=button("school",SCHOOL);
        var talk=button(step==0?"story":step<YES?"continue":"last",step==0?STORY:step<YES?step:REMEMBER);
        var about=new Choice(text("ask.friend",friend.nameIn(student.campus())),FRIEND);
        return switch(route){
            case STORY -> new Page(mine("start"),step==0?STORY:0,button("more",TURN),back);
            case TURN -> new Page(mine("turn"),step<TURN?TURN:0,button("then",ASK),back);
            case ASK -> new Page(mine("question"),step<ASK?ASK:0,
                new Choice(mine("yes"),YES),new Choice(mine("no"),NO),back);
            case YES,NO -> new Page(mine(route==YES?"answer_a":"answer_b"),route,about,today,back);
            case REMEMBER -> new Page(mine(step==YES?"later_a":"later_b"),0,
                button("repeat",STORY),about,back);
            case FRIEND -> new Page(mine("friend"),0,met>=YES?button("heard",RESPONSE):talk,today,back);
            case RESPONSE -> new Page(text(friend.rig()+(met==YES?".report_a":".report_b"),
                friend.nameIn(student.campus())),0,talk,back);
            case TODAY -> student.resident()?new Page(current(plan),0,talk,about,CourtStory.topic(house()),back,SectOutingTalk.topic()):
                new Page(current(plan),0,talk,about,back);
            case SCHOOL -> new Page(text("home."+house()),0,button("duel",TRIAL),
                student.resident()?CourtStory.topic(house()):today,back);
            case TRIAL -> new Page(text("trial"),0,local,back);
            default -> {
                var welcome=mine(step==0?"hello":step<YES?"again":step==YES?"later_a":"later_b");
                yield new Page(welcome,0,talk,today,about,local);
            }
        };
    }
}
