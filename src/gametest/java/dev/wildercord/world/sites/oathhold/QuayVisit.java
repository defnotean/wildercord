package dev.wildercord.world.sites.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/** Barriers and observations for the two supervised shop visitors.
 * The rendezvous carries no choices, commands or simulated players. */
final class QuayVisit {
    static final String CASES="two_readers,one_promise,return_to_curios";
    static final String LOOP="127.0.0.1";
    static final UUID OWNER=UUID.fromString("de9c2fe8-3188-30b6-a721-9ed8940474eb");
    static final UUID GUEST=UUID.fromString("315e5fc2-3894-3190-83b4-ab47825b72ac");
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    private static String property(String key){
        return java.util.Objects.requireNonNull(System.getProperty("wildercord.mp."+key),key);
    }
    final ClientGameTestContext client;
    final String role=property("role");
    final boolean owner=role.equals("host");
    final UUID viewer=owner?OWNER:GUEST,other=owner?GUEST:OWNER;
    private final Path ipc;
    private final Properties identity=new Properties();
    private int port;

    QuayVisit(ClientGameTestContext client){
        this.client=client;
        Path home=Path.of("").toAbsolutePath().normalize();
        ipc=Path.of(property("directory")).toAbsolutePath().normalize();
        check((owner || role.equals("peer")) && home.getFileName().toString().equals(role)
            && ipc.equals(home.resolveSibling("ipc")) && Files.isDirectory(ipc) && !Files.isSymbolicLink(ipc),
            "Use the supervised quay launcher");
        for(String key:List.of("nonce","suite","sourceHead","checkoutSha","prHeadSha","descriptorSha256",
                               "hostUuid","peerUuid","runIdentity"))identity.setProperty(key,property(key));
        check(property("suite").equals("quay") && property("sourceHead").matches("[a-f0-9]{40}")
            && property("sourceHead").equals(property("checkoutSha"))
            && property("hostUuid").equals(OWNER.toString()) && property("peerUuid").equals(GUEST.toString())
            && UUID.fromString(property("nonce")).toString().equals(property("nonce")),"wrong run or profiles");
        client.waitForScreen(TitleScreen.class);
        client.runOnClient(mc->{
            check(mc.getConnection()==null && mc.level==null && mc.getUser().getProfileId().equals(viewer),
                "expected offline "+viewer+" got "+mc.getUser().getProfileId());
            mc.options.renderDistance().set(5);
            mc.options.fov().set(64);
            mc.options.guiScale().set(2);
        });
    }

    private Properties details(){
        var data=new Properties();
        data.putAll(identity);
        data.setProperty("role",role);
        data.setProperty("pid",Long.toString(ProcessHandle.current().pid()));
        return data;
    }

    private void send(String name,Properties data){
        System.out.println("QUAY "+role+" sent "+name);
        try{
            var draft=Files.createTempFile(ipc,"cue-",".part");
            try(var out=Files.newOutputStream(draft)){data.store(out,null);}
            Files.move(draft,ipc.resolve(name+".properties"),StandardCopyOption.ATOMIC_MOVE);
        }catch(IOException ex){throw new UncheckedIOException(ex);}
    }

    void mark(String name,long number){
        var data=details();
        data.setProperty("value",Long.toString(number));
        send(name,data);
    }

    long await(String name){
        Path cue=ipc.resolve(name+".properties");
        System.out.println("QUAY "+role+" waiting for "+name);
        client.waitFor(mc->Files.isRegularFile(cue),5000);
        var data=new Properties();
        try(var in=Files.newInputStream(cue)){
            check(Files.size(cue)<4096 && !Files.isSymbolicLink(cue),"invalid cue");
            data.load(in);
        }catch(IOException ex){throw new UncheckedIOException(ex);}
        check(data.entrySet().containsAll(identity.entrySet())
            && data.getProperty("role").equals(owner?"peer":"host"),"wrong sender "+name);
        return Long.parseLong(data.getProperty("value"));
    }

    void terminal(String name){
        var data=details();
        data.setProperty("cases",CASES);
        send(name,data);
    }

    void join(int value){
        check(!owner && value>=1024 && value<=65535,"loopback port");
        port=value;
        client.runOnClient(mc->{
            var returnTo=new TitleScreen();
            var server=new ServerData("Quay",LOOP+":"+value,ServerData.Type.OTHER);
            ConnectScreen.startConnecting(returnTo,mc,new ServerAddress(LOOP,value),server,false,null);
        });
        connected();
    }

    void connected(){
        client.waitFor(mc->mc.gui.screen() instanceof net.minecraft.client.gui.screens.DisconnectedScreen
            || mc.player!=null && mc.level!=null && mc.gui.screen()==null,1800);
        client.runOnClient(mc->{
            check(mc.getConnection()!=null && mc.level!=null && mc.player!=null,
                "test server declined the connection "+viewer);
            var link=mc.getConnection().getConnection();
            check(link.getRemoteAddress() instanceof InetSocketAddress remote
                && remote.getAddress().isLoopbackAddress() && (owner || remote.getPort()==port)
                && mc.player.getUUID().equals(viewer),"not a loopback client "+viewer+" "+link.getRemoteAddress());
            mc.options.broadcastOptions();
        });
    }

    void leave(){
        client.runOnClient(mc->{
            mc.level.disconnect(net.minecraft.network.chat.Component.translatable("multiplayer.status.quitting"));
            mc.disconnect(new TitleScreen(),false);
        });
        client.waitFor(mc->mc.player==null && mc.level==null && mc.gui.screen() instanceof TitleScreen,400);
    }

    void ready(int n){
        client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen menu && menu.answerCount()==n,200);
    }

    void choice(int index,int answers){
        // Allow a full display frame for the new page before sending
        // another number, including when both visitors reply together.
        client.waitTicks(4);
        long id=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer());
        int key=InputConstants.KEY_1+index;
        try{client.getInput().pressKey(key);client.waitTicks(2);}
        finally{client.getInput().releaseKey(key);}
        try{
            client.waitFor(mc->!(mc.gui.screen() instanceof ConversationScreen menu) || menu.offer()!=id,160);
            int actual=client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen ui?ui.answerCount():-1);
            System.out.println("QUAY "+role+" choice "+index+" got "+actual);
            check(actual==answers,"expected "+answers+" replies, saw "+actual+" for "+index);
        }catch(AssertionError ex){
            client.takeScreenshot(TestScreenshotOptions.of("answer_"+index).disableCounterPrefix());
            throw ex;
        }
    }

    void closePage(){
        client.runOnClient(mc->((ConversationScreen)mc.gui.screen()).onClose());
        client.waitFor(mc->mc.gui.screen()==null,120);
    }

    void observe(String story,long tick,UUID promised){
        boolean returned=story.equals("return_to_curios");
        if(!story.equals("one_promise")){
            client.waitFor(mc->mc.level!=null && mc.player!=null && mc.gui.screen()==null
                && Playbill.watching(mc.player)!=null && mc.level.getEntity(other)!=null
                && mc.level.getBlockState(SharedCounter.PIN).is(net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_LOG)
                && FerryKnot.book(mc.player).letter()==owner,720);
            client.runOnClient(mc->{
                mc.gui.hud.getChat().clearMessages(false);
                mc.gui.toastManager().clear();
            });
            client.waitTicks(34);
        }else client.waitTicks(9);
        var data=details();
        client.runOnClient(mc->{
            var local=mc.player;
            check(local.getUUID().equals(viewer) && mc.level.getEntity(other) instanceof net.minecraft.world.entity.player.Player,
                "other visitor out of view");
            var neighbour=(net.minecraft.world.entity.player.Player)mc.level.getEntity(other);
            var us=FerryKnot.book(local);
            var them=FerryKnot.book(neighbour);
            check(us.equals(owner?SharedCounter.RETURNED:SecondHand.NEW) && them.equals(SecondHand.NEW),"private book "+us+" / "+them);
            check(mc.level.players().size()==2 && local.distanceToSqr(neighbour)<20,"not together");
            check(Playbill.watching(local).origin().equals(SharedCounter.HOME),"wrong city");
            data.setProperty("viewer",local.getUUID().toString());
            data.setProperty("other",neighbour.getUUID().toString());
            data.setProperty("ownLetter",Boolean.toString(us.letter()));
            data.setProperty("otherLetter",Boolean.toString(them.letter()));
            data.setProperty("actors",Integer.toString(mc.level.players().size()));
        });
        data.setProperty("case",story);
        data.setProperty("link",returned?"2":"1");
        data.setProperty("tick",Long.toString(tick));
        if(promised!=null){
            data.setProperty("promised",promised.toString());
            data.setProperty("rejected",GUEST.toString());
        }
        String stem=role+"-"+story;
        var pic=client.takeScreenshot(TestScreenshotOptions.of(stem).disableCounterPrefix());
        var out=ipc.resolve(stem+".png");
        try{
            Files.copy(pic,out);
            var hash=MessageDigest.getInstance("SHA-256");
            data.setProperty("picture",HexFormat.of().formatHex(hash.digest(Files.readAllBytes(out))));
        }catch(IOException ex){throw new UncheckedIOException(ex);}
        catch(java.security.NoSuchAlgorithmException ex){throw new IllegalStateException(ex);}
        send(stem,data);
    }
}
