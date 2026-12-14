package za.co.neroland.nerostorage.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import za.co.neroland.nerostorage.NeroStorageCommon;

/** {@code /nerostorage}: for now only the operator gallery. Each loader calls {@link #register}. */
public final class StorageCommands {

    private StorageCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(NeroStorageCommon.MOD_ID);
        StorageGallery.register(root);
        dispatcher.register(root);
    }
}
