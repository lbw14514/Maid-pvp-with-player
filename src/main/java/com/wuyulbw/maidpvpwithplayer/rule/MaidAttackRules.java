package com.wuyulbw.maidpvpwithplayer.rule;

import com.wuyulbw.maidpvpwithplayer.compat.AttackListType;
import com.wuyulbw.maidpvpwithplayer.compat.MaidAttackList;
import com.wuyulbw.maidpvpwithplayer.gamerule.MaidPvpGameRules;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 判定 这只女仆能不能打这个玩家
 * 判定不写在 mixin 里 mixin 只留注入
 */
public final class MaidAttackRules {
    private MaidAttackRules() {
    }

    /**
     * @param maidObject 女仆实体 用 Object 传是为了 mixin 不需要女仆类型
     * @param target     女仆想攻击的目标
     * @return null 表示交回车万女仆原版逻辑 否则这个就是强制结果
     */
    @Nullable
    public static Boolean canAttackPlayer(Object maidObject, LivingEntity target) {
        if (!(target instanceof Player player)) {
            return null;
        }
        if (!(maidObject instanceof TamableAnimal maid)) {
            return null;
        }
        Level level = maid.level();
        // 总开关关着 交回车万女仆原版逻辑
        if (!MaidPvpGameRules.attackPlayer(level)) {
            return null;
        }

        AttackListType attackListType = null;
        if (MaidPvpGameRules.respectAttackList(level)) {
            attackListType = MaidAttackList.getAttackListType(maid, MaidAttackList.playerId());
        }

        // 主人保护优先于一切 包括列表
        if (maid.isOwnedBy(player) && !MaidPvpGameRules.attackOwner(level)) {
            return false;
        }

        return MaidAttackDecision.mayAttackPlayer(
                MaidPvpGameRules.respectAttackList(level), attackListType, isProvoked(maid, player));
    }

    /**
     * 沿用车万女仆对中立生物的定义 玩家打过主人 主人打过玩家 或者玩家打过女仆 都算被挑衅
     */
    private static boolean isProvoked(TamableAnimal maid, Player player) {
        if (maid.getOwner() instanceof Player owner) {
            if (player.equals(owner.getLastHurtByMob())) {
                return true;
            }
            if (player.equals(owner.getLastHurtMob())) {
                return true;
            }
        }
        return player.equals(maid.getLastHurtByMob());
    }
}
