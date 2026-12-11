package com.simplescrolltooltips;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemLore;
import java.util.stream.IntStream;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ScrollTooltipGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            var connection = world.getConnection();
            var server = world.getServer();
            server.runOnServer(instance -> {
                var contents = new SimpleContainer(27);
                var book = new ItemStack(Items.BOOK);
                book.set(DataComponents.LORE, new ItemLore(IntStream.range(0, 60)
                        .mapToObj(i -> (Component) Component.literal("Tooltip line " + i)).toList()));
                contents.setItem(0, book);
                contents.setItem(1, new ItemStack(Items.APPLE));
                connection.getServerPlayer().openMenu(new SimpleMenuProvider(
                        (id, inventory, player) -> ChestMenu.threeRows(id, inventory, contents),
                        Component.literal("Test chest")));
            });
            context.waitForScreen(ContainerScreen.class);
            context.waitFor(client -> ((ContainerScreen) client.gui.screen()).getMenu().getSlot(0).hasItem());
            var session = SimpleScrollToolTipsClient.getInstance().scrollSession();
            hoverSlot(context, 0);
            context.waitFor(client -> session.hasItemRendering() && session.isTooltipOverflowing());
            context.getInput().scroll(-1);
            context.waitFor(client -> session.verticalAmount() != 0);
            int wheelOffset = context.computeOnClient(client -> session.verticalAmount());
            context.getInput().pressKey(InputConstants.KEY_DOWN);
            context.waitFor(client -> session.verticalAmount() != wheelOffset);
            hoverSlot(context, 1);
            context.waitFor(client -> session.lastSlotRendered() != null
                    && session.lastSlotRendered().getItem().is(Items.APPLE) && !session.hasScrollOffset());
        }
    }

    private static void hoverSlot(ClientGameTestContext context, int index) {
        double[] cursor = context.computeOnClient(client -> {
            var screen = (ContainerScreen) client.gui.screen();
            var window = client.getWindow();
            // The three-row chest is 176 by 168 GUI pixels. Aim at the slot center.
            double x = (screen.width - 176) / 2 + 16 + index * 18;
            double y = (screen.height - 168) / 2 + 26;
            return new double[] {x * window.getWidth() / window.getGuiScaledWidth(),
                    y * window.getHeight() / window.getGuiScaledHeight()};
        });
        context.getInput().setCursorPos(cursor[0], cursor[1]);
        context.waitTicks(3);
    }
}
