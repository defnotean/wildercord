package dev.wildercord.aura.world;

import dev.wildercord.aura.world.Friendship.Part;
import dev.wildercord.world.sites.oathhold.EighthTurn;
import dev.wildercord.world.sites.oathhold.SixPrints;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/** The two answers to each story lead to different acts of help.
 * The chosen request stays the same even if the visitor rereads the
 * story. Exchange one specified item, in the main hand, on confirmation. */
final class SectVisits {
    record Request(Item meal,Item a,Item b){
        Item item(int choice){return choice==2?b:a;}
    }
    static Request request(SectCast who){
        return switch(who){
            case NOVICE -> new Request(Items.BREAD,Items.STRING,Items.WHEAT);
            case COPYIST -> new Request(Items.MELON_SLICE,Items.OAK_SIGN,Items.FEATHER);
            case ORCHARD -> new Request(Items.APPLE,Items.OAK_FENCE,Items.BONE_MEAL);
            case SPRINTER -> new Request(Items.CARROT,Items.COPPER_INGOT,Items.WOOL.white());
            case VOTARY -> new Request(Items.BAKED_POTATO,Items.MOSS_BLOCK,Items.STONE_SLAB);
            case RUNNER -> new Request(Items.COOKIE,Items.WOOL.red(),Items.LANTERN);
            case SLEEPER -> new Request(Items.PUMPKIN_PIE,Items.BRICK,Items.LADDER);
            case DANCER -> new Request(Items.SWEET_BERRIES,Items.STICK,Items.PAPER);
            case HERBALIST -> new Request(Items.DRIED_KELP,Items.BAMBOO,Items.CHARCOAL);
            case WANDERER -> new Request(Items.COOKED_MUTTON,Items.CHEST,Items.LEATHER);
            case ANGLER -> new Request(Items.COOKED_COD,Items.STRING,Items.GLASS);
            case READER -> new Request(Items.COOKED_SALMON,Items.OAK_PLANKS,Items.WOOL.white());
            case INTERMEDIATE -> new Request(Items.COOKED_BEEF,Items.SPRUCE_PLANKS,Items.GRAVEL);
            case INNER -> new Request(Items.GOLDEN_CARROT,Items.DYE.red(),Items.PAPER);
            case RINGER -> new Request(Items.BEETROOT,Items.STICK,Items.COPPER_INGOT);
            case SENTINEL -> new Request(Items.COOKED_CHICKEN,Items.TORCH,Items.LANTERN);
            case INSTRUCTOR -> new Request(Items.BREAD,Items.CLAY_BALL,Items.BOOK);
            case ELDER -> new Request(Items.APPLE,Items.GOLD_NUGGET,Items.DYE.blue());
            case ARCHIVIST -> new Request(Items.MELON_SLICE,Items.INK_SAC,Items.FEATHER);
            case SWEEPER -> new Request(Items.BAKED_POTATO,Items.SAND,Items.OAK_LOG);
            case GARDENER -> new Request(Items.SWEET_BERRIES,Items.BONE_MEAL,Items.DANDELION);
        };
    }
    static final int COMPANY=20, HELP=21, PROMISE=22, DELIVER=23, FOOD=24, FEED=25,
        WALK=26, PRACTICE=27, CONFIDE=28, CIRCLE=29, PACK=30, GIVE=31, TROUBLE=32, RELIEF=33, NEWS=34,
        STARS=35, REASON=36, INVITE=37, PEER=38, TABLE=39;
    private final SectMember m;
    private final ServerPlayer guest;
    private final Friendship.Memory memory;
    private final int chapter;
    private final String rig;
    private final Request request;
    private final long day;

    SectVisits(SectMember member,ServerPlayer player,VisitorBook history){
        m=member;
        guest=player;
        memory=Friendship.of(player,m);
        rig=m.person().rig();
        day=Friendship.day(m);
        chapter=history.find(m.visitorKey(m.person()));
        request=request(m.person());
    }

    private static Component t(String word,Object... args){
        return Component.translatable("sect.wildercord.company."+word,args);
    }
    static Choice ask(String key,int route){return new Choice(t("ask."+key),route);}
    private static String lower(Enum<?> e){return e.name().toLowerCase(Locale.ROOT);}
    private Component own(String topic){return t(topic+"."+rig,m.person().friend().nameIn(m.campus()));}
    private static final Choice BACK=ask("back",0), HERE=ask("company",COMPANY);

    private Page handbook(){
        var menu=new ArrayList<Choice>();
        if(m.rank().sword()){
            boolean known=memory.shared(Part.PRACTICE) && TrainingNotes.last(m,guest)!=null;
            menu.add(ask("practice",known?REVIEW:PRACTICE));
        }
        menu.add(ask("walk",WALK));
        menu.add(ask("food",FOOD));
        menu.add(ask("circle",CIRCLE));
        menu.add(ask(memory.affinity()>=33?"confide":"news",memory.affinity()>=33?CONFIDE:NEWS));
        menu.add(BACK);
        var text=t("company",t("bond."+lower(memory.bond())),t("mood."+m.life().mood(m.level().getGameTime()).id()),
            memory.walks(),memory.practices(),memory.defences());
        Component last=shared();
        // The compact menu may fit only one line. Lead with what we
        // did together. The bond and history counts remain on the next page.
        if(last!=null)text=last.copy().append("\n").append(text);
        return new Page(text,menu,0);
    }

    /** Only this guest's own pages can recall a shared walk or lesson. */
    private Component shared(){
        var book=Life.history(m).memories();
        var who=Life.identity(guest);
        for(int i=book.size()-1;i>=0;i--){
            var note=book.get(i);
            if(!note.other().equals(who))continue;
            var gathering=SchoolCompany.recall(note.subject());
            if(gathering!=null)return gathering;
            var learned=CourtCoach.recall(note.subject());
            if(learned!=null)return learned;
            var visit=SchoolVisit.recall(note.subject());
            if(visit!=null)return visit;
            switch(note.what()){
                case TRIP->{
                    var stop=CourtWalk.Visit.parse(note.subject());
                    if(stop!=null)return Component.literal(stop.recall());
                }
                case TRAINED->{
                    var mark=TrainingNotes.Mark.parse(note.subject());
                    if(mark!=null){
                        var report=ReturnLesson.Report.parse(memory.practiceNote());
                        if(report!=null)return Component.literal(report.recall());
                        var latest=TrainingNotes.Mark.parse(memory.practiceNote());
                        return Component.literal((latest==null?mark:latest).recall());
                    }
                }
                default->{}
            }
        }
        return null;
    }

    private Page news(){
        if(m.sparring().rounds()>0 && m.seat()>=12 && m.seat()<=15){
            return new Page(t("bouts",SectCast.at(m.seat()^1).nameIn(m.campus()),m.sparring().rounds(),
                m.sparring().wins(),m.sparring().contacts()),0,HERE,ask("circle",CIRCLE),BACK);
        }
        return table();
    }
    private Page table(){
        var peer=m.friends();
        var other=peer.latest();
        String said=peer.recall();
        Component note;
        if(!said.isEmpty())note=t("friends",other.nameIn(m.campus()),t(said));
        else if(peer.meetings(other)>0)note=t("meeting",other.nameIn(m.campus()));
        else note=own("wait");
        if(m.sparring().rounds()>0 && m.seat()>=12 && m.seat()<=15)
            return new Page(note,0,HERE,ask("circle",CIRCLE),BACK,ask("bouts",NEWS));
        return new Page(note,0,HERE,ask("circle",CIRCLE),BACK);
    }

    private static Page response(Component msg){return new Page(msg,0,HERE,BACK);}

    private Page help(){
        var choices=new ArrayList<Choice>();
        if(m.plan().event()!=SectDay.Incident.NONE && !SpareLesson.owns(m))choices.add(ask("trouble",TROUBLE));
        Component words;
        if(memory.shared(Part.HELP)){
            words=own(memory.request()==2?"thanks_b":"thanks_a");
        }else if(memory.request()>0){
            var token=request.item(memory.request());
            words=t("wanted",own(memory.request()==2?"b":"a"),token.getDefaultInstance().getHoverName());
            choices.add(ask("deliver",DELIVER));
        }else if(chapter!=4 && chapter!=5){
            words=t("meet");
            choices.add(ask("story",chapter==0?1:chapter));
        }else{
            var token=request.item(chapter==5?2:1);
            words=t("offer",own(chapter==5?"b":"a"),token.getDefaultInstance().getHoverName());
            choices.add(ask("accept",PROMISE));
        }
        if(memory.shared(Part.HELP) && !memory.shared(Part.PACK))choices.add(ask("pack",PACK));
        choices.add(ask("food",FOOD));
        if(m.resident())choices.add(SectOutingTalk.topic());
        choices.add(BACK);
        return new Page(words,choices,0);
    }

    static boolean ordinary(ItemStack held,Item item){
        return !held.isEmpty() && ItemStack.isSameItemSameComponents(held,item.getDefaultInstance());
    }
    private boolean carries(Item item){return ordinary(guest.getMainHandItem(),item);}
    private Page deliver(){
        if(memory.request()==0 || memory.shared(Part.HELP))return help();
        var token=request.item(memory.request());
        if(!carries(token))return response(t("empty",token.getDefaultInstance().getHoverName()));
        if(!Friendship.record(guest,m,Part.HELP,21,0))return help();
        guest.getMainHandItem().consume(1,guest);
        m.friends().adjust(m.person().friend(),6);
        m.life().improve(250,m.level().getGameTime());
        m.updateFitness();
        return new Page(own(memory.request()==2?"thanks_b":"thanks_a"),0,ask("pack",PACK),HERE,BACK);
    }

    private Page meal(boolean confirm){
        Item food=request.meal();
        if(!memory.available(Part.MEAL,day))return response(t("ate"));
        if(m.life().full())return response(t("full",food.getDefaultInstance().getHoverName()));
        if(!confirm)return new Page(t("hungry",food.getDefaultInstance().getHoverName()),0,ask("feed",FEED),BACK);
        if(!carries(food))return response(t("empty",food.getDefaultInstance().getHoverName()));
        var morsel=guest.getMainHandItem();
        var nutrition=morsel.get(DataComponents.FOOD);
        if(nutrition==null || !m.life().feed(nutrition.nutrition(),m.level().getGameTime()))return response(t("full",food.getDefaultInstance().getHoverName()));
        morsel.consume(1,guest);
        Friendship.record(guest,m,Part.MEAL,9,0);
        m.company().snack();
        return response(t("fed",food.getDefaultInstance().getHoverName(),m.food()));
    }

    private Page keepsake(boolean take){
        if(!memory.shared(Part.HELP) || memory.shared(Part.PACK))return help();
        if(memory.affinity()<62)return response(t("shy"));
        if(!take)return new Page(t("keepsake"),0,ask("take",GIVE),BACK);
        if(!Friendship.record(guest,m,Part.PACK,0,0))return help();
        var stack=new ItemStack(AuraWorld.AURA_SHARD);
        stack.set(DataComponents.CUSTOM_NAME,t("memento",m.person().nameIn(m.campus())));
        stack.set(DataComponents.LORE,new ItemLore(List.of(own("inscription"),
            Component.translatable("sect.wildercord.school."+MastersRules.schoolId(m.school())))));
        if(!guest.getInventory().add(stack))dev.wildercord.compat.McEntities.drop(guest,stack,false);
        return response(own("inscription"));
    }

    private Page incident(boolean offer,int id){
        if(SpareLesson.owns(m))return TheBandage.gone();
        var plan=m.plan();
        if(plan.event()==SectDay.Incident.NONE || id!=plan.event().ordinal())return response(t("moved"));
        var pair=SectDay.pair(plan.event());
        var partner=pair.pupil()==m.person()?pair.witness():pair.pupil();
        if(!memory.available(Part.EVENT,day))return response(t("settled",partner.nameIn(m.campus())));
        if(offer){
            return new Page(t("problem."+lower(plan.event()),partner.nameIn(m.campus())),0,
                ask("relief",100+id),BACK);
        }
        if(plan.beat()==SectDay.Beat.NONE)return response(t("moved"));
        Friendship.record(guest,m,Part.EVENT,9,0);
        m.friends().adjust(partner,5);
        m.life().improve(110,m.level().getGameTime());
        m.updateFitness();
        return response(t("repair."+lower(plan.event()),partner.nameIn(m.campus())));
    }

    private Page arrange(boolean train){
        if(m.company().busy())return response(t("together"));
        if(!train && memory.affinity()<8)return response(t("stranger"));
        if(!m.company().reserve(m,guest,train?SectCompany.Activity.PRACTICE:SectCompany.Activity.WALK))
            return response(t("busy"));
        var rules=t(train?"rules":"stroll");
        if(train){
            var mark=TrainingNotes.last(m,guest);
            if(mark!=null && mark.repeat())rules=rules.copy().append("\n").append(mark.advice());
        }
        return new Page(rules,List.of(),0);
    }

    private static final int SHOW=40,TEACH=48,REVIEW=56,RETURN=57;
    private Page review(boolean begin){
        if(!memory.shared(Part.PRACTICE) || !m.rank().sword())return handbook();
        var old=TrainingNotes.last(m,guest);
        if(old==null)return handbook();
        if(begin){
            if(!ReturnLesson.armed(guest))return response(Component.literal(
                "Bring a sword in your main hand and stand on the ground. I'll wait."));
            if(!m.company().returnLesson(m,guest))return response(t("busy"));
            return new Page(Component.literal("Stand two blocks away. Tap Sneak to catch my blade or sidestep the cut. "+
                "On my cue, step in and press Use on my jacket. Never attack. Put the sword away to stop. Close to start."),0);
        }
        var report=ReturnLesson.Report.parse(memory.practiceNote());
        String recall=report==null?old.recall():report.recall();
        return new Page(Component.literal(recall+" Shall we try the return? Bring a sword. Three passes, no blows."),
            0,ask("practice",PRACTICE),new Choice(Component.literal("Show me the return."),RETURN),HERE,BACK);
    }
    private Page turn(int route){
        int style=(route-SHOW)%8;
        int card=EighthTurn.card(guest);
        if(!EighthTurn.knows(card,style))return handbook();
        if(route>=TEACH){
            if(memory.affinity()<8)return response(t("stranger"));
            if(!m.company().ribbon(m,guest,style))return response(t("busy"));
            return new Page(Component.literal("Close the page. Face me and copy the four steps. Move a little left or right from where you start. Crouch for the bow and jump when both ribbons lift. Three of four is enough."),0);
        }
        var options=new ArrayList<Choice>();
        options.add(new Choice(Component.literal("Try it together."),TEACH+style));
        for(int j=1;j<8;j++){
            int next=(style+j)%8;
            if(!EighthTurn.knows(card,next))continue;
            options.add(new Choice(Component.literal(EighthTurn.title(next)+" →"),SHOW+next));
            break;
        }
        options.add(HERE);
        String line=(memory.shared(Part.TURN)?"I still remember our first turn. ":"You went dancing at the inn? ")+
            "Let's try "+EighthTurn.title(style)+". Leave room for a step either way. Turn back to me and we can begin.";
        return new Page(Component.literal(line),options,0);
    }

    private Page stars(int route){
        if(memory.affinity()<8)return response(t("stranger"));
        var animal=m.favouriteAnimal();
        var b=SixPrints.read(guest);
        boolean wish=memory.shared(Part.WISH);
        String line=route==REASON?LittlePromise.reason(m.person()):
            LittlePromise.tonight(memory,day)?LittlePromise.here(m.person()):
            LittlePromise.ask(m.person(),m.campus(),b,wish);
        if(route==INVITE){
            if(!b.done(animal))return handbook();
            if(!SectCompany.free(m) || m.company().busy())return response(t("busy"));
            if(!SixPrints.choose(guest,animal))return handbook();
            return arrange(false);
        }
        var menu=new ArrayList<Choice>();
        if(route!=REASON)menu.add(new Choice(Component.literal("Why that one?"),REASON));
        else menu.add(new Choice(Component.literal("Tell me again."),STARS));
        if(b.done(animal))menu.add(new Choice(Component.literal("Walk with the "+LittlePromise.animal(animal)+"."),INVITE));
        menu.add(HERE);menu.add(BACK);
        return new Page(Component.literal(line),menu,0);
    }

    Page choose(int route){
        if(route>=SHOW && route<TEACH+8)return turn(route);
        if(route>100)return incident(false,route-100);
        return switch(route){
            case COMPANY -> handbook();
            case REVIEW,RETURN -> review(route==RETURN);
            case STARS,REASON,INVITE -> stars(route);
            case FOOD,FEED -> meal(route==FEED);
            case WALK,PRACTICE -> arrange(route==PRACTICE);
            case CIRCLE -> {
                var friend=m.friends().dearest();
                var link=m.friends().tie(friend);
                var words=t("circle",friend.nameIn(m.campus()),t("link."+lower(link)),m.person().friend().nameIn(m.campus()));
                int style=EighthTurn.selected(EighthTurn.card(guest));
                var options=new ArrayList<>(List.of(ask(m.friends().recall().isEmpty()?"news":"memory",TABLE),HERE,BACK));
                if(style>=0)options.add(new Choice(Component.literal("A turn from the inn."),SHOW+style));
                if(memory.affinity()>=8)options.add(new Choice(Component.literal(memory.shared(Part.WISH)?
                    "Remember our little guest?":"Who would you invite to a fire?"),STARS));
                options.add(new Choice(t("ask.relation",friend.nameIn(m.campus()),m.friends().affinity(friend)),PEER));
                yield new Page(words,options,0);
            }
            case TABLE -> table();
            case PEER -> {
                var peer=m.friends();
                var friend=peer.dearest();
                yield new Page(t("tie",friend.nameIn(m.campus()),t("link."+lower(peer.tie(friend))),
                    peer.affinity(friend),peer.meetings(friend)),0,ask("circle",CIRCLE),HERE,BACK);
            }
            case NEWS -> news();
            case CONFIDE -> {
                if(memory.affinity()<33)yield news();
                Friendship.record(guest,m,Part.TRUST,7,0);
                yield new Page(own("trust"),0,ask("help",HELP),HERE,BACK);
            }
            case HELP -> help();
            case PROMISE -> {
                if(chapter!=4 && chapter!=5 || memory.request()!=0 || memory.shared(Part.HELP))yield help();
                int path=chapter==5?2:1;
                Friendship.write(guest,memory.accept(path));
                yield new Page(t("promise",request.item(path).getDefaultInstance().getHoverName()),0,ask("deliver",DELIVER),BACK);
            }
            case DELIVER -> deliver();
            case PACK,GIVE -> keepsake(route==GIVE);
            case TROUBLE -> incident(true,m.plan().event().ordinal());
            default -> handbook();
        };
    }
}
