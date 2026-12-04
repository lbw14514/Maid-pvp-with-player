package com.wuyulbw.maidpvpwithplayer.rule;

import com.wuyulbw.maidpvpwithplayer.compat.AttackListType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 按 README 判定优先级表的第 3 5 6 条验攻击列表这一段
 * 期望值手推 不拿被测代码算
 */
class MaidAttackDecisionTest {

    static Stream<Arguments> attackListCases() {
        return Stream.of(
                Arguments.of("未配置玩家项的女仆永不攻击", true, null, false, false),
                Arguments.of("列表设为友好的女仆被挑衅也不攻击", true, AttackListType.FRIENDLY, true, false),
                Arguments.of("列表设为中立的女仆没被挑衅时不还手", true, AttackListType.NEUTRAL, false, false),
                Arguments.of("列表设为中立的女仆被挑衅后还手", true, AttackListType.NEUTRAL, true, true),
                Arguments.of("列表设为敌对的女仆直接攻击", true, AttackListType.HOSTILE, false, true),
                Arguments.of("列表不参与判定时未配置项也照打", false, null, false, true),
                Arguments.of("列表不参与判定时中立设置不再挡", false, AttackListType.NEUTRAL, false, true));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("attackListCases")
    @DisplayName("攻击列表与挑衅决定是否攻击玩家")
    void decidesFromAttackListAndProvocation(String caseName, boolean respectAttackList,
            AttackListType attackListType, boolean provoked, boolean expected) {
        assertEquals(expected, MaidAttackDecision.mayAttackPlayer(respectAttackList, attackListType, provoked),
                caseName);
    }
}
