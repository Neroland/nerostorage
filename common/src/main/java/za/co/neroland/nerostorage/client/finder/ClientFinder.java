package za.co.neroland.nerostorage.client.finder;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.client.notify.HudNotification;
import za.co.neroland.nerolandcore.client.notify.NeroNotifications;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.network.StorageNetwork;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.registry.ModItems;
import za.co.neroland.nerostorage.storage.FinderRules;
import za.co.neroland.nerostorage.storage.SearchFilter;

/**
 * The Item Finder on the client: turns what the player typed into item ids (names are in their language here), asks
 * the server, and remembers the last search until they leave the world. Client only; nothing is saved.
 */
public final class ClientFinder {

    private static final int AMBER = 0xFFFFA940;

    /** The last search, for sneak-use with an empty other hand. Memory only. */
    @Nullable
    private static StoragePayloads.FinderSearch last;
    private static String lastText = "";

    private ClientFinder() {
    }

    /** One item kind a search can name. */
    record Entry(int id, ItemStack stack, String name, String namespace) {
    }

    /** Every item with its name in the player's language. Built when the screen opens. */
    static List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR) {
                ItemStack stack = new ItemStack(item);
                out.add(new Entry(BuiltInRegistries.ITEM.getId(item), stack,
                        stack.getHoverName().getString() + " " + BuiltInRegistries.ITEM.getKey(item).getPath(),
                        Stacks.namespace(stack)));
            }
        }
        return out;
    }

    /** The entries a query names. */
    static List<Entry> matches(List<Entry> entries, String query) {
        SearchFilter filter = SearchFilter.of(query);
        return filter.isEmpty() ? List.of()
                : entries.stream().filter(e -> filter.matches(e.name(), e.namespace())).toList();
    }

    static String lastText() {
        return lastText;
    }

    /** Asks for {@code items}, and for anything named {@code text} on an anvil. */
    static void search(String text, List<Entry> items) {
        lastText = text;
        last = new StoragePayloads.FinderSearch(false, text, items.stream().map(Entry::id).toList());
        StorageNetwork.sendToServer(last);
    }

    /** This player used the finder in {@code hand}. */
    public static void use(Player player, InteractionHand hand) {
        Minecraft mc = Minecraft.getInstance();
        if (player != mc.player) {
            return;
        }
        ItemStack other = player.getItemInHand(
                hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        FinderRules.SneakUse action = player.isShiftKeyDown()
                ? FinderRules.sneakUse(!other.isEmpty(), last != null) : FinderRules.SneakUse.OPEN;
        switch (action) {
            case SAMPLE -> {
                StorageNetwork.sendToServer(new StoragePayloads.FinderSearch(true, "", List.of()));
                last = new StoragePayloads.FinderSearch(false, "",
                        List.of(BuiltInRegistries.ITEM.getId(other.getItem())));
            }
            case REPEAT -> StorageNetwork.sendToServer(last);
            default -> setScreen(mc, new FinderScreen());
        }
    }

    static void setScreen(Minecraft mc, @Nullable net.minecraft.client.gui.screens.Screen screen) {
        //? if >=26.2 {
        mc.gui.setScreen(screen);
        //?} else {
        /*mc.setScreen(screen);
        *///?}
    }

    /** Containers to outline arrived. */
    public static void show(StoragePayloads.Highlight p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        Highlights.show(p.spots(), p.group());
        if (p.group()) {
            return;
        }
        // Two short lines: the notification stack shows one line of each and cuts what does not fit.
        boolean nothing = p.spots().isEmpty();
        Component title = nothing ? Component.translatable("item.nerostorage.item_finder")
                : Component.translatable("nerostorage.finder.total", p.total());
        Component body = nothing ? Component.translatable("nerostorage.finder.nothing")
                : Component.translatable(p.containers() == 1 ? "nerostorage.finder.found.one" : "nerostorage.finder.found",
                        p.containers(), (int) Math.round(Math.sqrt(
                                p.spots().get(0).pos().distSqr(mc.player.blockPosition()))));
        NeroNotifications.post(HudNotification.builder(NeroStorageCommon.MOD_ID)
                .title(title)
                .body(body)
                .icon(new ItemStack(ModItems.ITEM_FINDER.get()))
                .accent(AMBER)
                .collapseKey("nerostorage:item_finder")
                .build());
    }

    /** Once per client tick. */
    public static void tick() {
        if (Minecraft.getInstance().level == null) {
            last = null;
            lastText = "";
        }
        Highlights.tick();
    }
}
