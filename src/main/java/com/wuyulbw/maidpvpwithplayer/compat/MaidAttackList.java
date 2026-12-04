package com.wuyulbw.maidpvpwithplayer.compat;

import com.wuyulbw.maidpvpwithplayer.MaidPvpWithPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * 用反射读车万女仆里每只女仆的攻击列表（敌对 / 中立 / 友好）
 * 全走反射是为了只依赖 NeoForge 编译 女仆 mod 改了内部类名时最多丢掉攻击列表支持 不会崩游戏
 * 数据在 {@code EntityMaid#getData(InitTaskData.ATTACK_LIST)} 里 类型是
 * {@code Map<ResourceLocation, MonsterType>}
 */
public final class MaidAttackList {
    private static final String ENTITY_MAID_CLASS =
            "com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid";
    private static final String INIT_TASK_DATA_CLASS =
            "com.github.tartaricacid.touhoulittlemaid.init.InitTaskData";
    private static final String TASK_DATA_KEY_CLASS =
            "com.github.tartaricacid.touhoulittlemaid.api.entity.data.TaskDataKey";

    private static volatile boolean resolved;
    @Nullable
    private static Field attackListKeyField;
    @Nullable
    private static Method getDataMethod;
    // attackGroups() 的所在类只有拿到数据对象才知道 所以第一次读到时缓存 进程内只解析一次 失败不重试
    @Nullable
    private static volatile Method attackGroupsMethod;
    private static volatile boolean attackGroupsMissing;
    private static volatile boolean readFailureLogged;

    private MaidAttackList() {
    }

    public static ResourceLocation playerId() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.PLAYER);
    }

    /**
     * @return 该实体类型的攻击列表项 没配置或读不出来时为 null
     */
    @Nullable
    public static AttackListType getAttackListType(TamableAnimal maid, ResourceLocation entityId) {
        if (!resolve()) {
            return null;
        }
        try {
            Object key = attackListKeyField.get(null);
            if (key == null) {
                return null;
            }
            Object data = getDataMethod.invoke(maid, key);
            if (data == null) {
                return null;
            }
            Method reader = attackGroupsReader(data);
            if (reader == null) {
                return null;
            }
            if (!(reader.invoke(data) instanceof Map<?, ?> groups)) {
                return null;
            }
            if (groups.get(entityId) instanceof Enum<?> monsterType) {
                return AttackListType.byName(monsterType.name());
            }
        } catch (Exception e) {
            // 女仆选目标每个 tick 都会走到这里 生产环境默认看不到 debug 日志 所以只提醒一次
            if (!readFailureLogged) {
                readFailureLogged = true;
                MaidPvpWithPlayer.LOGGER.warn(
                        "[Maid PvP with Player] Could not read the maid attack list, "
                                + "the maid attack list will be ignored.", e);
            }
        }
        return null;
    }

    /**
     * attackGroups() 只有拿到数据对象才能按它的类解析 失败一次就不再试
     */
    @Nullable
    private static Method attackGroupsReader(Object data) {
        if (attackGroupsMissing) {
            return null;
        }
        Method cached = attackGroupsMethod;
        if (cached != null) {
            return cached;
        }
        synchronized (MaidAttackList.class) {
            if (attackGroupsMethod != null) {
                return attackGroupsMethod;
            }
            if (attackGroupsMissing) {
                return null;
            }
            try {
                attackGroupsMethod = data.getClass().getMethod("attackGroups");
                return attackGroupsMethod;
            } catch (NoSuchMethodException e) {
                attackGroupsMissing = true;
                MaidPvpWithPlayer.LOGGER.warn(
                        "[Maid PvP with Player] Touhou Little Maid has no attackGroups() method, "
                                + "the maid attack list will be ignored.", e);
                return null;
            }
        }
    }

    private static boolean resolve() {
        if (resolved) {
            return attackListKeyField != null && getDataMethod != null;
        }
        synchronized (MaidAttackList.class) {
            if (resolved) {
                return attackListKeyField != null && getDataMethod != null;
            }
            try {
                Class<?> initTaskData = Class.forName(INIT_TASK_DATA_CLASS);
                Class<?> taskDataKey = Class.forName(TASK_DATA_KEY_CLASS);
                Class<?> entityMaid = Class.forName(ENTITY_MAID_CLASS);

                attackListKeyField = initTaskData.getField("ATTACK_LIST");
                getDataMethod = entityMaid.getMethod("getData", taskDataKey);
            } catch (Throwable t) {
                MaidPvpWithPlayer.LOGGER.warn(
                        "[Maid PvP with Player] Touhou Little Maid attack list is unavailable, "
                                + "the maid attack list will be ignored.", t);
            }
            resolved = true;
            return attackListKeyField != null && getDataMethod != null;
        }
    }
}
