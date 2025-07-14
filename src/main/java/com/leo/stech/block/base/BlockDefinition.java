package com.leo.stech.block.base;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Interaction;

import java.util.Objects;

public abstract class BlockDefinition {
    private final String id;
    private final Component name;

    public BlockDefinition(String id, Component name) {
        this.id = id;
        this.name = name;
    }

    public String id() {
        return id;
    }

    public Component name() {
        return name;
    }

    public void onPlace(Interaction entity, ServerPlayer player, ServerLevel level, Direction dir) {
    }

    public void onBreak(Interaction entity, ServerPlayer player, ServerLevel level, Direction dir) {
    }

    public void interact(Interaction entity, ServerPlayer player, ServerLevel level, Direction dir) {
    }

    public void tick(Interaction entity, ServerLevel level) {
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (BlockDefinition) obj;
        return Objects.equals(this.id, that.id) &&
            Objects.equals(this.name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "BlockDefinition[" +
            "id=" + id + ", " +
            "name=" + name;
    }
}
