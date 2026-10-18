package com.github.thejrossdev.alaya_core.network;

import com.github.thejrossdev.alaya_core.common.menu.StatusContainer;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;

import java.util.function.Supplier;

/**
 * Client → server request to switch the open status screen to a given tab.
 *
 * <p>Sent when a tab button is pressed. The server is authoritative: it
 * validates the request and either reopens the vanilla inventory or opens a
 * fresh {@link StatusContainer} for the requested tab.
 */
public class SwitchStatusTabPacket {
	private final StatusTab tab;

	public SwitchStatusTabPacket(StatusTab tab) {
		this.tab = tab;
	}

	public void encode(FriendlyByteBuf buf) {
		buf.writeEnum(tab);
	}

	public static SwitchStatusTabPacket decode(FriendlyByteBuf buf) {
		return new SwitchStatusTabPacket(buf.readEnum(StatusTab.class));
	}

	public void handle(Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer player = ctx.get().getSender();
			if (player == null) {
				return;
			}

			if (tab == StatusTab.INVENTORY) {
				player.doCloseContainer();
			} else {
				NetworkHooks.openScreen(player,
						new SimpleMenuProvider(
								(windowId, inventory, p) -> new StatusContainer(windowId, inventory, tab),
								tab.displayName()),
						buf -> buf.writeEnum(tab));
			}
		});
		ctx.get().setPacketHandled(true);
	}
}
