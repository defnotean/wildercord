package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.Quilt;
import dev.wildercord.world.sites.oathhold.SixPrints;
import dev.wildercord.world.sites.oathhold.WildCamp;
import dev.wildercord.aura.world.Friendship.Part;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** A companion can stop for a moment during a walk. Keep the current
 * invitation alive so they resume the same walk after supper. */
final class CampGuest {
    private long until;
    private ServerPlayer host;
    private boolean supper;
    private BlockPos study;
    private boolean answered;
    private String notice;
    private String lastLine;

    void watch(SectMember m,ServerPlayer p){
        var event=SixPrints.fire(p);
        if(event==null || !m.company().with(p) || !m.company().walking() || !m.isAlive() ||
                p.level()!=m.level() || !event.at().closerToCenterThan(m.position(),8))return;
        long now=m.level().getGameTime();
        var c=WildCamp.ALL.get(event.choice());
        var b=SixPrints.read(p);
        if(!b.done(c) || b.choice()!=c || event.began()!=now)return;
        boolean first=Friendship.record(p,m,Part.STARS,2,0);
        boolean favourite=m.favouriteAnimal()==c;
        boolean wish=favourite && Friendship.record(p,m,Part.WISH,7,0);
        if(wish){
            // The exercise only turns into a permanent lesson once.
            m.life().improve(100,now);
            m.friends().adjust(m.person().friend(),2);
        }
        boolean eat=!m.life().ateRecently(now) && m.life().feed(2+b.finished(),now);
        m.updateFitness();
        settle(p,now,eat);
        study=event.at();
        m.guestAtFire((now+1)<<2|(eat?1:0)|(wish?2:0));
        until=now+169;
        answered=false;
        notice=LittlePromise.moment(c);
        lastLine=wish?LittlePromise.here(m.person()):null;
        String line=wish?"You remembered!":favourite?"It’s coming back!":
            first?"Did you see something in the smoke?":"There it is again.";
        say(m,p,line,now+52);
    }
    private static void say(SectMember m,ServerPlayer p,String line,long end){
        var words=Component.literal(line);
        m.tell(words,end);
        p.sendSystemMessage(m.getName().copy().append("   ").append(words));
    }

    void settle(ServerPlayer p,long now,boolean eating){
        study=null;
        host=p;
        until=now+116;
        supper=eating;
    }
    boolean visit(SectMember m,long now){
        if(host==null)return false;
        var fire=study==null?dev.wildercord.world.sites.oathhold.QuiltFire.at(host):null;
        var print=study==null?null:SixPrints.fire(host);
        boolean here=study==null?fire!=null && fire.hearth().pos().closerToCenterThan(m.position(),6):
            print!=null && print.at().equals(study) && study.closerToCenterThan(m.position(),8) &&
            m.company().walking() && m.company().with(host) && !host.isSpectator();
        if(now>=until || host.isRemoved() || host.level()!=m.level() || !here || m.isSleeping() || m.inCircle()
                || m.company().busy() && (!m.company().walking() || !m.company().with(host))){
            if(study!=null)m.guestAtFire(0);
            host=null;
            return false;
        }
        m.getNavigation().stop();
        if(study!=null && until-now<=119 && notice!=null){
            say(m,host,notice,now+62);
            notice=null;
        }
        if(study!=null && until-now>57){
            m.getLookControl().setLookAt(study.getX()+.5,study.getY()+1.02,study.getZ()+.5,25,21);
        }else{
            m.getLookControl().setLookAt(host,25,21);
            if(study!=null && lastLine!=null && !answered){
                say(m,host,lastLine,now+92);
                answered=true;
            }
        }
        if(supper && (study==null?until-now<51:until-now<=99 && until-now>=65)){
            m.attend(SectDuty.EAT);
            if((until-now)%14==0)m.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT.value(),.31F,1.14F);
        }else m.attend(until-now>=36 || study!=null && lastLine!=null?SectDuty.SOCIAL:SectDuty.LISTEN);
        return true;
    }

    static Component reply(SectCast who,Quilt b){
        boolean air=b.wind();
        String line=switch(who){
            case NOVICE->air?"Do you think I can jump the last stair now?":"I'll leave half for the watch. Well, a third.";
            case COPYIST->air?"Catch my page! That's my whole week's work.":"There's a soup stain right where I signed my name.";
            case ORCHARD->air?"Smell that? Our trees are flowering.":"An apple baked in the ashes would go well with this.";
            case SPRINTER->air?"Race you to the arch when the fire dies.":"Is this my prize for getting here first?";
            case VOTARY->air?"Listen to the little bells under the roof.":"The cook taught me a blessing. Mind if I say it?";
            case RUNNER->air?"I'd have made the morning post with a breeze like that.":"It'll be a long walk home. Let me keep a crust.";
            case SLEEPER->air?"That's a nice breeze. Give me five minutes.":"Promise you'll wake me if my sleeve starts to smoke.";
            case DANCER->air?"These little feet could dance all night.":"I can hear a beat in the way you tap the bowl.";
            case HERBALIST->air?"The scent of mint travels farther than smoke.":"Did you put thyme in this? My nose says yes.";
            case WANDERER->air?"I think I could find the old pass from here.":"There's a fire just like this at the last bend north.";
            case ANGLER->air?"That's enough wind to fill a little sail.":"I know a place where the trout come right up for bread.";
            case READER->air?"Hold the corner for me while I find the right page.":"Read to me while I eat? Just the last bit.";
            case INTERMEDIATE->air?"All week I've been landing on the wrong foot. Watch.":"I turned my wrist yesterday. This helps.";
            case INNER->air?"Keep your heels light. Let the air do the work.":"There's a terrible knot in my shoulder coming loose.";
            case RINGER->air?"Wind in the tower makes an excellent low note.":"For once someone rang the bell for me.";
            case SENTINEL->air?"You can hear the gate all the way up here.":"Take the inside place. I'll keep an eye on the path.";
            case INSTRUCTOR->air?"Hold that feeling for your first cut tomorrow.":"If anyone asks, this counts as stance practice.";
            case ELDER->air?"I remember coming down from the pass on the same wind.":"Ah. I thought my hands would be cold till spring.";
            case ARCHIVIST->air?"If the pages turn themselves, which one do you read?":"Don't tell the library where I learned that recipe.";
            case SWEEPER->air?"There go all my leaves. I'll get them after.":"Let me have the last spoonful and I'll wash up.";
            case GARDENER->air?"I should get my seeds in before the rain comes.":"I grew those little green things in the corner bed.";
        };
        return Component.literal(b.title()+"! "+line);
    }
}
