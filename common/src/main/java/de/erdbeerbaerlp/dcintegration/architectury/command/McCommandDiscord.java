package de.erdbeerbaerlp.dcintegration.architectury.command;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.erdbeerbaerlp.dcintegration.architectury.util.ServerInterface;
import de.erdbeerbaerlp.dcintegration.common.DiscordIntegration;
import de.erdbeerbaerlp.dcintegration.common.minecraftCommands.MCSubCommand;
import de.erdbeerbaerlp.dcintegration.common.minecraftCommands.McCommandRegistry;
import de.erdbeerbaerlp.dcintegration.common.storage.Configuration;
import de.erdbeerbaerlp.dcintegration.common.util.MinecraftPermission;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.*;
import java.net.URI;

public class McCommandDiscord {
    public static boolean isAllowed(Entity entity) {
        return !(entity instanceof ServerPlayer player) || DiscordIntegration.INSTANCE == null || ((ServerInterface) DiscordIntegration.INSTANCE.getServerInterface())
                .playerHasPermissions(player, MinecraftPermission.USER, MinecraftPermission.RUN_DISCORD_COMMAND);
    }

    public McCommandDiscord(CommandDispatcher<CommandSourceStack> dispatcher, Predicate<CommandSourceStack> requirement) {
        final LiteralArgumentBuilder<CommandSourceStack> l = Commands.literal("discord");

        if (Configuration.instance().ingameCommand.enabled) {
            l.executes((ctx) -> {
                MutableComponent base = Component.literal(Configuration.instance().ingameCommand.message);
                MutableComponent hover = Component.literal(Configuration.instance().ingameCommand.hoverMessage);
                URI url = URI.create(Configuration.instance().ingameCommand.inviteURL);

                MutableComponent full = base.withStyle(style -> style
                        .withClickEvent(new ClickEvent.OpenUrl(url))
                        .withHoverEvent(new HoverEvent.ShowText(hover))
                );

                ctx.getSource().sendSuccess(() -> full, false);
                return 0;
            }).requires(requirement);
        }

        for (final MCSubCommand cmd : McCommandRegistry.getCommands()) {
            l.then(Commands.literal(cmd.getName()));
        }

        dispatcher.register(l);
    }
}
