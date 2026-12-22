package com.george.progreso;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ProgresoCliente implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ArmaduraRender.registrar();
        KeyMapping tecla = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.progreso.abrir", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.progreso"));

        ClientPlayNetworking.registerGlobalReceiver(Red.Datos.TYPE, (payload, context) ->
                context.client().execute(() -> context.client().setScreen(new PantallaProgreso(payload.tag()))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (tecla.consumeClick()) {
                if (client.player == null) continue;
                if (ClientPlayNetworking.canSend(Red.Pedir.TYPE)) {
                    ClientPlayNetworking.send(new Red.Pedir());
                } else {
                    client.player.displayClientMessage(
                            Component.literal("El servidor no tiene instalado el mod de progreso."), true);
                }
            }
        });
    }
}
