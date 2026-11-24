package com.playmonumenta.papermixins.feature;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.ClockNetworkState;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.level.Level;
import org.bukkit.Bukkit;

import java.util.Map;

import static com.playmonumenta.papermixins.util.CommandUtil.*;

public class MusicManager {
    public static final Identifier IDENTIFIER = Identifier.parse("monumenta:music");

    public static final int DEFAULT_STATE = 0;
    public static final int STOP = 1;
    public static final int INTRUDER1 = 2;
    public static final int INTRUDER2 = 3;
    public static final int INTRUDER3 = 4;

    public static void init(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                mcLitPred("musicmanager",
                        Commands.hasPermission(Commands.LEVEL_GAMEMASTERS),
                        lit("set",
                                arg("player", EntityArgument.player(),
                                        arg("music", IntegerArgumentType.integer(1), context -> {
                                            ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                            int music = IntegerArgumentType.getInteger(context, "music");
                                            return sendMusic(player, music);
                                        })
                                )
                        ),
                        lit("stop",
                                arg("player", EntityArgument.player(), context -> {
                                    ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                    return sendMusic(player, STOP);
                                })
                        )
                )
        );
    }

    public static int sendMusic(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        int music = IntegerArgumentType.getInteger(ctx, "music");
        return sendMusic(player, music);
    }

    public static int sendMusic(ServerPlayer player, int music) {
        Holder<WorldClock> clock = MinecraftServer.getServer().registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).get(IDENTIFIER).orElseThrow();
        ClientboundSetTimePacket packet = new ClientboundSetTimePacket(player.level().getGameTime(), Map.of(clock, new ClockNetworkState(music, 0, 0)));
        player.connection.send(packet);
        if (music == STOP) {
            player.connection.send(new ClientboundStopSoundPacket(null, SoundSource.MUSIC));
            player.
        }
        MinecraftServer.getServer().wrapRunnable(() -> {
            ClientboundSetTimePacket packet2 = new ClientboundSetTimePacket(player.level().getGameTime(), Map.of(clock, new ClockNetworkState(DEFAULT_STATE, 0, 0)));
            player.connection.send(packet2);
        });
        return 1;
    }

    public void idk(ServerPlayer recipient) {
        recipient.sendSystemMessage(Component.literal("bgm: "));
        Level level = recipient.level();
        var system = level.environmentAttributes();
        var attribute = EnvironmentAttributes.BACKGROUND_MUSIC;
        var value = system.getValue(attribute, recipient.position());
        String name = value.defaultMusic().map(music -> music.sound().value().location().toShortString()).orElse("[nothing]");
        recipient.sendSystemMessage(Component.literal(name));
    }
}
