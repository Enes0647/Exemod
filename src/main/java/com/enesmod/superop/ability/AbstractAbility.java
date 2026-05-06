package com.enesmod.superop.ability;

import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractAbility {
    protected final String name;
    protected boolean isActive;
    protected long lastUseTime;

    public AbstractAbility(String name) {
        this.name = name;
        this.isActive = false;
        this.lastUseTime = 0;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return isActive;
    }

    // Toggle yetenekler için
    public void toggle(ServerPlayer player) {
        this.isActive = !this.isActive;
        if (this.isActive) {
            onActivate(player);
        } else {
            onDeactivate(player);
        }
    }

    // Anlık kullanım için
    public void use(ServerPlayer player) {
        this.lastUseTime = player.serverLevel().getGameTime();
        onUse(player);
    }

    // Basılı tutma için
    public void hold(ServerPlayer player) {
        onHold(player);
    }

    // Release için
    public void release(ServerPlayer player) {
        onRelease(player);
    }

    // Her tick'te çağrılır
    public void tick(ServerPlayer player) {
        if (isActive) {
            onTick(player);
        }
    }

    protected abstract void onActivate(ServerPlayer player);
    protected abstract void onDeactivate(ServerPlayer player);
    protected abstract void onUse(ServerPlayer player);
    protected void onHold(ServerPlayer player) {}
    protected void onRelease(ServerPlayer player) {}
    protected void onTick(ServerPlayer player) {}

    public void forceDeactivate(ServerPlayer player) {
        if (isActive) {
            isActive = false;
            onDeactivate(player);
        }
    }
}