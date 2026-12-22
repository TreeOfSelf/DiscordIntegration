package de.erdbeerbaerlp.dcintegration.architectury.fabriclike;

import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import de.erdbeerbaerlp.dcintegration.architectury.command.McCommandDiscord;
import de.erdbeerbaerlp.dcintegration.architectury.DiscordIntegrationMod;
import de.erdbeerbaerlp.dcintegration.common.DiscordIntegration;
import de.erdbeerbaerlp.dcintegration.common.compat.DynmapListener;
import de.erdbeerbaerlp.dcintegration.common.storage.Configuration;
import me.drex.vanish.api.VanishEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.minecraft.server.MinecraftServer;

public final class DiscordIntegrationFabricLike {
    public static void init() {
        DiscordIntegrationMod.init();
        if (!Configuration.instance().general.botToken.equals("INSERT BOT TOKEN HERE")) {
            CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> new McCommandDiscord(dispatcher,
                    PermissionPredicates.custom(c -> McCommandDiscord.isAllowed(c.get(PermissionContext.ENTITY)), true)));
            ServerLifecycleEvents.SERVER_STARTED.register(DiscordIntegrationMod::serverStarted);
            ServerLifecycleEvents.SERVER_STARTING.register(DiscordIntegrationMod::serverStarting);
            ServerLifecycleEvents.SERVER_STARTING.register(DiscordIntegrationFabricLike::serverStarting);
            ServerLifecycleEvents.SERVER_STOPPED.register(DiscordIntegrationMod::serverStopped);
            ServerLifecycleEvents.SERVER_STOPPING.register(DiscordIntegrationMod::serverStopping);
        } else {
            DiscordIntegration.LOGGER.error("Please check the config file and set an bot token");
        }
    }

    private static void serverStarting(MinecraftServer minecraftServer) {
        if (FabricLoaderImpl.INSTANCE.isModLoaded("dynmap")) {
            new DynmapListener().register();
        }
        if(FabricLoaderImpl.INSTANCE.isModLoaded("melius-vanish")){
            VanishEvents.VANISH_EVENT.register(DiscordIntegrationMod::vanish);
        }
    }


}
