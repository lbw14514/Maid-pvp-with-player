package com.wuyulbw.maidpvpwithplayer.compat;

import org.jetbrains.annotations.Nullable;

/**
 * 车万女仆 MonsterType 的镜像 这样不必把女仆 mod 当编译依赖
 */
public enum AttackListType {
    /**
     * 总是攻击
     */
    HOSTILE,
    /**
     * 被挑衅后才反击
     */
    NEUTRAL,
    /**
     * 永不攻击
     */
    FRIENDLY;

    @Nullable
    public static AttackListType byName(String name) {
        for (AttackListType type : values()) {
            if (type.name().equals(name)) {
                return type;
            }
        }
        return null;
    }
}
