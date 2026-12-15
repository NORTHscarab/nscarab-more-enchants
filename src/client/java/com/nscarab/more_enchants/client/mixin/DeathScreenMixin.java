package com.nscarab.more_enchants.client.mixin;

import com.nscarab.more_enchants.playing_possum.PlayingPossumEnchantment;
import com.nscarab.more_enchants.playing_possum.network.PlayingPossumPayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 死亡界面注入
 * 当玩家穿戴带有诈尸附魔的头盔时，在原有按钮下方增加【诈尸】选项
 */
@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin extends Screen {

    @Shadow
    @Final
    private LocalPlayer player;

    @Shadow
    @Final
    private List<Button> exitButtons;

    protected DeathScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void nscarab$addPlayingPossumButton(CallbackInfo ci) {
        if (this.player == null || !PlayingPossumEnchantment.isEligible(this.player)) {
            return;
        }

        Button reviveButton = Button.builder(
                Component.translatable("deathScreen.nscarab-more-enchants.playing_possum"),
                button -> {
                    button.active = false;
                    ClientPlayNetworking.send(PlayingPossumPayloads.REVIVE_REQUEST);
                }
        ).bounds(this.width / 2 - 100, this.height / 4 + 120, 200, 20).build();
        reviveButton.active = false;
        this.addRenderableWidget(reviveButton);
        this.exitButtons.add(reviveButton);
    }
}
