package dev.wildercord.client;

import dev.wildercord.Wildercord;
import dev.wildercord.content.RuneItem;
import dev.wildercord.spell.Runes;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Draw actual baked stacks through the game GUI, including component-selected rune art. */
public final class TreasuryGalleryTest implements FabricClientGameTest {
    private record Entry(String label, ItemStack item) {}
    private static final int COLUMNS = 10;
    private static final int PAGE = COLUMNS*5;
    private static final List<String> METHODS = List.of("crimson","dawn","dune","echo","ember","gale",
        "hollow","hourglass","iron","rime","starlit","stone","thunder","tide","venom","verdant");

    private static final class Tray extends Screen {
        private final List<Entry> items;
        private final int page;

        Tray(String heading, List<Entry> entries, int number) {
            super(Component.literal(heading));
            items = entries;
            page = number;
        }

        @Override public boolean isPauseScreen() { return false; }

        @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
            g.fill(0,0,width,height,0xFF11101D);
            int left = (width-620)/2, top = (height-330)/2;
            g.text(font,"WILDERCORD    /    " + title.getString(),left+3,top+1,0xFFFFCE77,false);
            g.text(font,(page+1) + " / " + ((items.size()+PAGE-1)/PAGE),left+570,top+1,0xFFF4EDE1,false);
            for (int i=0; i<PAGE && page*PAGE+i<items.size(); i++) {
                Entry e = items.get(page*PAGE+i);
                int x = left + i%COLUMNS*62, y = top + 19 + i/COLUMNS*63;
                g.fill(x,y,x+60,y+61,0xFF25273A);
                g.pose().pushMatrix();
                g.pose().translate(x+14,y+4);
                g.pose().scale(2,2);
                g.item(e.item,0,0);
                g.pose().popMatrix();
                var lines = font.split(Component.literal(e.label),58);
                for (int l=0; l<Math.min(2,lines.size()); l++) {
                    var line = lines.get(l);
                    g.text(font,line,x+30-font.width(line)/2,y+40+9*l,0xFFE4E6F4,false);
                }
            }
        }
    }

    private static void verify(Minecraft mc, Entry entry) {
        var stack = entry.item;
        var id = stack.get(DataComponents.ITEM_MODEL);
        var manager = mc.getModelManager();
        if (id==null || manager.getItemModel(id)==manager.getItemModel(Wildercord.id("missing_visual_probe")))
            throw new AssertionError("Missing model for " + entry.label + " " + id);
        var random = RandomSource.create(21);
        for (var view : List.of(ItemDisplayContext.GUI, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                ItemDisplayContext.THIRD_PERSON_LEFT_HAND, ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, ItemDisplayContext.GROUND)) {
            var state = new ItemStackRenderState();
            mc.getItemModelResolver().updateForLiving(state,stack,view,mc.player);
            if(id.getPath().startsWith("master_blade/") && view!=ItemDisplayContext.GUI){
                String school=id.getPath().substring("master_blade/".length());
                var mesh=dev.wildercord.aura.world.SwordMesh.SCHOOL.get(school);
                if(mesh==null)throw new AssertionError("Unexpected school "+school);
                int[] count={0};
                state.visitExtents(p->{
                    if(!p.isFinite())throw new AssertionError("Invalid position "+school+" "+view);
                    count[0]++;
                });
                int expected=mesh.positions().length/3;
                if(count[0]!=expected)throw new AssertionError(school+" "+view+" expected "+expected+" forged points, got "+count[0]);
            }
            var mat = state.isEmpty() ? null : state.pickParticleMaterial(random);
            if (mat==null || mat.sprite().contents().name().getPath().equals("missingno"))
                throw new AssertionError("Missing baked material for " + entry.label + " " + view);
        }
    }

    private static void pages(ClientGameTestContext c, String name, List<Entry> entries) {
        c.runOnClient(mc -> entries.forEach(e -> verify(mc,e)));
        for (int p=0; p*PAGE<entries.size(); p++) {
            int index = p;
            c.runOnClient(mc -> mc.gui.setScreen(new Tray(name,entries,index)));
            c.waitTicks(4);
            c.takeScreenshot(TestScreenshotOptions.of("treasury_"+name.toLowerCase(java.util.Locale.ROOT)
                +"_"+String.format(java.util.Locale.ROOT,"%02d",p+1)).disableCounterPrefix());
        }
        c.runOnClient(mc -> mc.gui.setScreen(null));
    }

    @Override public void runTest(ClientGameTestContext c) {
        try (var world = c.worldBuilder().create()) {
            c.waitTicks(30);
            var server = world.getServer();
            server.runCommand("gamerule spawn_mobs false");
            server.runCommand("fill -12 180 -5 12 180 12 minecraft:deepslate_tiles");
            server.runCommand("fill -12 181 9 12 190 9 minecraft:gray_concrete");
            server.runCommand("tp @a 0 181 0 0 6");
            server.runCommand("time set noon");
            var items = new ArrayList<Entry>();
            var runes = new ArrayList<Entry>();
            c.runOnClient(mc -> {
                mc.getWindow().setWindowed(1280,720);
                mc.options.guiScale().set(2);
                mc.resizeGui();
                for (String method : METHODS) {
                    var blade = new ItemStack(Items.NETHERITE_SWORD);
                    blade.set(DataComponents.ITEM_MODEL,Wildercord.id("master_blade/"+method));
                    items.add(new Entry(method+" blade",blade));
                }
                BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals("wildercord"))
                    .sorted().forEach(id -> {
                        var item = new ItemStack(BuiltInRegistries.ITEM.getValue(id));
                        items.add(new Entry(id.getPath().replace("_spawn_egg","").replace('_',' '),item));
                    });
                for (var rune : Runes.all()) {
                    if (rune.id().startsWith("wildercord:"))
                        runes.add(new Entry(rune.path().replace('_',' '),RuneItem.stack(rune)));
                }
                // Some rewards are a custom ITEM_MODEL on a vanilla stack. These
                // definitions are valid even though there is no same-named Item.
                int registered = items.size()-METHODS.size();
                var models = new java.util.HashSet<net.minecraft.resources.Identifier>();
                for (var e : items) models.add(e.item.get(DataComponents.ITEM_MODEL));
                var definitions = mc.getResourceManager().listResources("items",id ->
                    id.getNamespace().equals("wildercord") && id.getPath().endsWith(".json"));
                for (var resource : definitions.keySet().stream().sorted().toList()) {
                    String path = resource.getPath();
                    String name = path.substring(6,path.length()-5);
                    var model = Wildercord.id(name);
                    if (!models.add(model)) continue;
                    var item = new ItemStack(Items.PAPER);
                    item.set(DataComponents.ITEM_MODEL,model);
                    items.add(new Entry(name.replace('_',' '),item));
                    Wildercord.LOGGER.info("TREASURY_MODEL_OVERRIDE {}",name);
                }
                Wildercord.LOGGER.info("TREASURY_GALLERY registered={} definitions={} stacks={} runes={}",
                    registered,definitions.size(),items.size(),runes.size());
                if (registered==0 || definitions.size()<356 || models.size()<definitions.size()
                    || runes.size()!=dev.wildercord.presentation.RuneStroke.count())
                    throw new AssertionError("Incomplete inventory. See TREASURY_GALLERY for counts");
            });
            c.waitTicks(8);
            pages(c,"Treasury",items);
            pages(c,"Runes",runes);
            // The sash belongs in the gear tray. The other 23 wearables are
            // rendered in their real armor slots, in complete or mixed sets.
            for (String[] outfit : List.of(
                    new String[]{"emberweave","emberweave_helmet","emberweave_chestplate","emberweave_leggings","emberweave_boots"},
                    new String[]{"rimebound","rimebound_helmet","rimebound_chestplate","rimebound_leggings","rimebound_boots"},
                    new String[]{"stonebound","stonebound_helmet","stonebound_chestplate","stonebound_leggings","stonebound_boots"},
                    new String[]{"diving","abyssal_diving_helm","bathysphere_chestplate","kelp_weave_greaves","trench_boots"},
                    new String[]{"forest","mossveil_cowl","mirror_thread_mantle","","rootbound_greaves"},
                    new String[]{"court","sovereign_crown","sovereigns_mantle","","reedwater_waders"},
                    new String[]{"dewglass","dewglass_spectacles","","",""})) {
                int index = 0;
                for (String slot : List.of("head","chest","legs","feet")) {
                    String item = outfit[++index];
                    server.runCommand("item replace entity @a armor."+slot+" with "
                        +(item.isEmpty() ? "minecraft:air" : "wildercord:"+item));
                }
                for (boolean back : List.of(false,true)) {
                    c.runOnClient(mc -> {
                        mc.options.setCameraType(back ? net.minecraft.client.CameraType.THIRD_PERSON_BACK
                            : net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
                        mc.gui.toastManager().clear();
                        mc.gui.hud.getChat().clearMessages(false);
                    });
                    c.waitTicks(10);
                    c.takeScreenshot(TestScreenshotOptions.of("armor_"+outfit[0]+(back?"_back":"")).disableCounterPrefix());
                }
            }
            server.runCommand("item replace entity @a armor.head with minecraft:air");
            c.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
            var hands = new ArrayList<>(List.of("sovereign_halberd","crucible_maul","eclipse_twinblade",
                "fetchblade","lumenedge","bulwark_maul","skyrend_glaive","oathkeeper","leviathan_glaive",
                "tide_cleaver_harpoon","tidecaller_conch"));
            for (String element : List.of("fire","frost","earth","arcane","storm","wind","life","void","time","blood")) {
                hands.add(element+"_staff");
                hands.add("greater_"+element+"_staff");
            }
            for (String method : METHODS) hands.add(method+" blade");
            for (String name : hands) {
                var stack = items.stream().filter(e -> e.label.equals(name.replace('_',' '))).findFirst().orElseThrow().item;
                server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND,stack.copy()));
                // A heavy weapon takes longer to reach its idle hand height than a sword.
                c.waitTicks(42);
                c.runOnClient(mc -> {
                    mc.gui.toastManager().clear();
                    mc.gui.hud.getChat().clearMessages(false);
                });
                c.waitTicks(2);
                c.takeScreenshot(TestScreenshotOptions.of("held_"+name.replace(' ','_')).disableCounterPrefix());
            }
            for(String school:METHODS){
                var held=new ItemStack(Items.NETHERITE_SWORD);
                held.set(DataComponents.ITEM_MODEL,Wildercord.id("master_blade/"+school));
                held.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE,true);
                server.runOnServer(s -> {
                    var p=s.getPlayerList().getPlayers().getFirst();
                    p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                    p.setItemInHand(InteractionHand.OFF_HAND,held);
                });
                c.waitTicks(18);
                c.takeScreenshot(TestScreenshotOptions.of("left_"+school+"_blade").disableCounterPrefix());
            }
        }
    }
}
