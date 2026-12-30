package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import static dev.wildercord.world.sites.oathhold.ProofSheet.*;

/** Exchange one genuinely unused book and quill for a signed workshop
 * notebook, in the same slot. A visitor's own pages are never touched. */
final class ProofCopy {
    private ProofCopy(){}
    private static Component folio(String title,String text){
        return Component.literal(title+"\n\n").withColor(0x893225).append(Component.literal(text).withColor(0x252939));
    }
    static List<Component> pages(ProofSheet page){
        var g=page.square();
        var s=ProofStory.of(g);
        int method=page.pattern();
        return List.of(folio(s.title(),g.name()+"\n\n"+GuildHand.assigned(g,1).name()+"\n\nCarried by "+GuildHand.assigned(g,4).name()),
            folio("The find",s.found()+"\n\n"+s.purpose()),
            folio("On watch",s.stake()+"\n\n"+s.question()),
            folio("Our drawing",s.choice(method)+"\n\n"+(method==FIRST?s.planA():s.planB())),
            folio("At the press",s.test()+"\n\n"+s.answer(method)),
            folio("Back at the bench",s.teach(method)+"\n\n"+s.last()));
    }
    static ItemStack print(ProofSheet paper){
        var g=paper.square();
        var item=new ItemStack(Items.WRITTEN_BOOK);
        var content=new WrittenBookContent(Filterable.passThrough(ProofStory.of(g).title()),
            GuildHand.assigned(g,1).name(),0,pages(paper).stream().map(Filterable::passThrough).toList(),true);
        item.set(DataComponents.WRITTEN_BOOK_CONTENT,content);
        return item;
    }
    static ProofPromise bind(ProofPromise invite,ProofSheet page,UUID visitor,Container bag){
        var next=invite.printed(visitor);
        if(next==invite || page.stage()!=TAUGHT || !page.valid())return invite;
        var blank=new ItemStack(Items.WRITABLE_BOOK);
        for(int i=0;i<Math.min(36,bag.getContainerSize());i++){
            var original=bag.getItem(i);
            if(original.getCount()!=1 || !ItemStack.isSameItemSameComponents(original,blank))continue;
            bag.setItem(i,print(page));bag.setChanged();return next;
        }
        return invite;
    }
}
