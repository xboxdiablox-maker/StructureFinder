package com.diablo.structurefinder;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class StructureFinderClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("sf")
                .then(literal("help").executes(context -> {
                    context.getSource().sendFeedback(Component.literal(
                        "Structure Finder: /sf village, /sf fortress, /sf ancient_city, /sf mansion, /sf monument, /sf stronghold"
                    ));
                    return 1;
                }))
                .then(argument("structure", StringArgumentType.greedyString()).executes(context -> {
                    String input = StringArgumentType.getString(context, "structure").trim().toLowerCase();
                    String id = switch (input) {
                        case "village", "село" -> "minecraft:village";
                        case "fortress", "фортеця", "незерська фортеця" -> "minecraft:fortress";
                        case "bastion", "бастіон" -> "minecraft:bastion_remnant";
                        case "stronghold", "фортеця ендера" -> "minecraft:stronghold";
                        case "ancient_city", "стародавнє місто" -> "minecraft:ancient_city";
                        case "mansion", "особняк" -> "minecraft:mansion";
                        case "monument", "океанський монумент" -> "minecraft:monument";
                        case "desert_pyramid", "пустельний храм" -> "minecraft:desert_pyramid";
                        case "jungle_pyramid", "храм у джунглях" -> "minecraft:jungle_pyramid";
                        case "trial_chambers", "палати випробувань" -> "minecraft:trial_chambers";
                        case "mineshaft", "шахта" -> "minecraft:mineshaft";
                        default -> input.contains(":") ? input : "minecraft:" + input;
                    };
                    var client = context.getSource().getClient();
                    if (client.player == null || client.getConnection() == null) {
                        context.getSource().sendError(Component.literal("Ти не перебуваєш у світі."));
                        return 0;
                    }
                    client.getConnection().sendCommand("locate structure " + id);
                    context.getSource().sendFeedback(Component.literal("Шукаю структуру: " + id));
                    return 1;
                }))
            )
        );
    }
}
