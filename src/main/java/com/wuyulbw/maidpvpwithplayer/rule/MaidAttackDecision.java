package com.wuyulbw.maidpvpwithplayer.rule;

import com.wuyulbw.maidpvpwithplayer.compat.AttackListType;
import org.jetbrains.annotations.Nullable;

/**
 * 攻击列表与挑衅那一段判定
 * 只收布尔和攻击列表类型 不碰任何 Minecraft 类 所以能脱离游戏跑单测
 * 目标类型 总开关 主人保护三条要读游戏规则 留在 MaidAttackRules 里
 */
public final class MaidAttackDecision {
    private MaidAttackDecision() {
    }

    /**
     * @param respectAttackList 攻击列表是否参与判定
     * @param attackListType    玩家这一项的类型 列表不参与判定或没配置该项时为 null
     * @param provoked          玩家是否挑衅过这只女仆
     */
    public static boolean mayAttackPlayer(boolean respectAttackList, @Nullable AttackListType attackListType,
            boolean provoked) {
        // 没配置玩家项按友好处理 见 README 判定优先级第 3 条
        if (respectAttackList && (attackListType == null || attackListType == AttackListType.FRIENDLY)) {
            return false;
        }
        // 中立要先被挑衅 列表不参与判定时这一项不算数
        return !respectAttackList || attackListType != AttackListType.NEUTRAL || provoked;
    }
}
