package dev.wildercord.folk;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.compat.McEntities;
import dev.wildercord.content.WildercordItems;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.RoadBook.Stop;
import dev.wildercord.lore.Postbag;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The hands on a trade route have a conversation separate from their
 * trades. Only an answer offered in one nearby conversation is accepted.
 * A job is shared between workshops. A personal meeting is not. */
public record RoadVoice(LivingEntity resident,Stop work) implements FolkTalk.Speaker {
    private static final int HOME=0,VISIT=1,CHOICE=2,A=3,B=4,READ=5,SEND=6,PAY=7,NEWS=8,SIGNAL=9;
    public static RoadVoice find(LivingEntity entity){
        if(entity.isBaby() || entity.isSleeping())return null;
        var field=RoadHand.look(entity);
        var shore=HarborPerson.look(entity);
        var local=LocalFolk.look(entity);
        if(field==null && shore==null && local==LocalFolk.NONE)return null;
        Stop role=RoadBook.job(field!=null?field.id:shore!=null?shore.id:local.id);
        return role==null?null:new RoadVoice(entity,role);
    }

    public static boolean writing(ItemStack held){
        return held.is(Items.FEATHER) || held.is(Postbag.CASE);
    }

    public static Component line(String key,Object... args){return Component.translatable("road.wildercord."+key,args);}
    private static Component words(Stop s,String key){return Component.translatable(s.label(key));}
    private static Choice ask(String label,int route){return new Choice(line(label),route);}
    private static final Choice BACK=ask("back",HOME);

    public static Component address(Stop from){
        return line("address",words(from.next(),"name"),words(from.next(),"place"));
    }
    public static Component cargo(Stop s,RoadBook state){
        return words(s,state.second(s)?"b":"a");
    }
    public static Component result(Stop s,RoadBook state){
        return words(s,state.second(s)?"received_b":"received_a");
    }
    @Override public String key(){return "road/"+work.role()+"/"+resident.getUUID();}
    @Override public long context(){
        var field=RoadHand.look(resident);
        if(field!=null)return RoadCompany.turn(resident)^((long)(field.ordinal()+1)<<56);
        var post=WayRole.of(resident);
        return post!=null && resident instanceof Mob m?WayLife.context(m)^((long)(post.ordinal()+18)<<56):0;
    }
    private WayVoice post(ServerPlayer p){
        var job=WayRole.of(resident);
        return job!=null && resident instanceof Mob m?new WayVoice(m,job,p):null;
    }
    private RoadStories stories(ServerPlayer p){
        var field=RoadHand.look(resident);
        return field!=null && resident instanceof Mob m?new RoadStories(m,field,p):null;
    }
    @Override public Component place(){return line("circle."+work.circuit());}
    @Override public Page page(int route,VisitorBook memory){return new Page(words(work,"hello"),0,BACK);}
    @Override public void listen(ServerPlayer guest,boolean first,boolean finished){
        if(!(resident instanceof Mob mob))return;
        var local=post(guest);
        if(local!=null){
            WayLife.listen(mob,guest,finished);
            if(first && !finished)local.greet();
        }else if(RoadHand.look(mob)!=null)WayLife.counter(mob,finished);
        if(finished){
            if(RoadHand.look(mob)==RoadHand.COURIER)WayLife.clearEntrance(mob);
            return;
        }
        var visit=stories(guest);
        if(first && visit!=null)visit.greet();
        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(guest,35,35);
        LocalFolk.greet(resident,first);
    }

    private static boolean eligible(ServerPlayer p){
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    private static void offer(ServerPlayer p,ItemStack stack){
        if(!p.getInventory().add(stack))McEntities.drop(p,stack,false);
    }

    private ItemStack supply(){
        return switch(work.circuit()){
            case 0 -> new ItemStack(Items.GOLDEN_CARROT,6);
            case 1 -> new ItemStack(Items.PRISMARINE_CRYSTALS,9);
            case 2 -> new ItemStack(WildercordItems.BLANK_RUNE,3);
            case 3 -> new ItemStack(Items.FIREWORK_ROCKET,12);
            case 4 -> new ItemStack(Items.DIAMOND,1);
            case 5 -> new ItemStack(Items.EMERALD,5);
            case 6 -> new ItemStack(AuraWorld.AURA_SHARD,4);
            case 7 -> new ItemStack(Items.NAUTILUS_SHELL);
            default -> throw new IllegalArgumentException(work.role());
        };
    }

    @Override public Page page(ServerPlayer p,int route,VisitorBook memory){
        if(route>=RelicTable.OPEN && resident instanceof Mob maker)return new RelicTable(maker,p).page(route);
        if(route>=JoryTeacher.OPEN && resident instanceof Mob tutor)return new JoryTeacher(tutor,p).page(route);
        if(route>=SaucerTeacher.OPEN && resident instanceof Mob teacher)return new SaucerTeacher(teacher,p).page(route);
        if(route>=EsraLookout.OPEN && resident instanceof Mob watch)return new EsraLookout(watch,p).page(route);
        if(route>=IdaWorkshop.OPEN && resident instanceof Mob artisan)return new IdaWorkshop(artisan,p).page(route);
        if(route>=TamiInn.OPEN && resident instanceof Mob station)return new TamiInn(station,p).page(route);
        if(route>=PaxTable.OPEN && resident instanceof Mob m)return new PaxTable(m,p).page(route);
        if(route>=MossWork.OPEN && resident instanceof Mob helper)return new MossWork(helper,p).page(route);
        if(route>=NumberNineDesk.OPEN && resident instanceof Mob who)return NumberNine.desk(who,p,route);
        var replies=resident instanceof Mob m?new RoadReplyVoice(m,p):null;
        if(replies!=null && route>=RoadReplyVoice.OPEN)return replies.page(route);
        var visit=stories(p);
        if(visit!=null && route>=RoadStories.VISIT)return visit.page(route);
        var local=visit==null?post(p):null;
        if(local!=null && route>=WayVoice.VISIT)return local.page(route);
        var state=RoadBook.of(p);
        var origin=work.before();
        int row=work.circuit();
        if(!eligible(p) && (route==PAY || route==A || route==B || route==SEND))
            return new Page(line("observe"),0,BACK);

        if(route==VISIT)return new Page(words(work,"hello"),0,ask("ask",CHOICE),BACK);
        if(route==READ && state.arrived(origin))return new Page(result(origin,state),0,BACK);
        if(route==SIGNAL && work==RoadBook.job("lookout"))
            return new Page(line("fire."+WatchCall.request(p,resident)),0,BACK);
        if(route==NEWS)return new Page(address(work),0,BACK);
        if(route==CHOICE){
            if(state.arrived(work))return new Page(words(work,"later"),0,BACK);
            if(state.started(work))return new Page(line("waiting",cargo(work,state),address(work)),0,BACK);
            return new Page(words(work,"ask"),0,new Choice(words(work,"a"),A),new Choice(words(work,"b"),B),BACK);
        }
        if(route==A || route==B){
            var updated=state.begin(work,route==B);
            if(updated!=state){
                updated.write(p);
                p.sendSystemMessage(address(work).copy().withColor(0xffda93));
                var note=line("waiting",cargo(work,updated),address(work));
                return new Page(note,route,BACK);
            }
        }
        if(route==SEND){
            var updated=state.giveTo(work);
            if(updated!=state){
                updated.write(p);
                p.giveExperiencePoints(35);
                offer(p,new ItemStack(Items.EMERALD,2));
                p.sendSystemMessage(line("progress",place(),updated.count(row),RoadBook.length(row))
                    .copy().withColor(0x9cd3bc));
                if(updated.complete(row)){
                    p.sendSystemMessage(line("stock",place(),supply().getHoverName()).copy().withColor(0xffda93));
                    return new Page(result(origin,updated),VISIT,ask("daily",PAY),BACK);
                }
                return new Page(result(origin,updated),VISIT,ask("ask",CHOICE),BACK);
            }
        }
        if(route==PAY){
            if(!RoadBook.provision(p,row))return new Page(line("later"),0,BACK);
            var stack=supply();
            var note=line("here",stack.getCount(),stack.getHoverName());
            offer(p,stack);
            return new Page(note,0,BACK);
        }
        var menu=new ArrayList<Choice>();
        if(state.pending(origin))menu.add(new Choice(line("bring",words(origin,"name")),SEND));
        menu.add(ask(state.started(work)?"recall":"ask",CHOICE));
        if(state.arrived(origin))menu.add(ask("heard",READ));
        if(work==RoadBook.job("lookout"))menu.add(ask("fire.call",SIGNAL));
        if(state.complete(row))menu.add(ask(RoadBook.ready(p,row)?"daily":"rest",PAY));
        else menu.add(ask("ahead",NEWS));
        String response=state.arrived(work) && memory.find(key())>0?"later":"hello";
        Component welcome=words(work,response);
        if(visit!=null)welcome=visit.greeting(menu,welcome);
        else if(local!=null)welcome=local.greeting(menu,welcome);
        if(replies!=null)replies.greeting(menu);
        if(resident instanceof Mob who){
            if(RelicTable.work(who))new RelicTable(who,p).greeting(menu);
            if(RoadHand.look(who)==RoadHand.HERBALIST)new JoryTeacher(who,p).greeting(menu);
            if(SaucerTeacher.place(who)!=null)new SaucerTeacher(who,p).greeting(menu);
            NumberNine.greeting(who,p,menu);
            if(RoadHand.look(who)==RoadHand.LIGHTKEEPER)new EsraLookout(who,p).greeting(menu);
            if(IdaRain.read(p)!=null)new IdaWorkshop(who,p).greeting(menu);
            if(TamiLatch.read(p)!=null)new TamiInn(who,p).greeting(menu);
            if(RoadHand.look(who)==RoadHand.DELVER)new PaxTable(who,p).greeting(menu);
            if(MossPatch.works(RoadHand.look(who)))new MossWork(who,p).greeting(menu);
        }
        return new Page(welcome,menu,memory.find(key())==0?VISIT:0);
    }
}
