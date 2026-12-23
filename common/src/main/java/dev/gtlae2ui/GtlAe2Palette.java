package dev.gtlae2ui;

/**
 * Canonical Applied Energistics 2 8-Color Cool Lavender-Slate Palette & Dark Terminal HUD Colors.
 * Exact pixel parity with the approved 14-pair GTL -> AE2 overhaul specification.
 */
public final class GtlAe2Palette {
    public static final String MOD_ID = "gtl_ae2_ui";

    // AE2 Canonical 8-Color Cool Lavender-Slate Palette
    public static final int PANEL_FILL     = 0xFFCBCCD4; // #cbccd4 主面板底色
    public static final int SLOT_FILL      = 0xFFADB0C4; // #adb0c4 槽位/凹陷内底
    public static final int HIGHLIGHT      = 0xFFF2F2F2; // #f2f2f2 左上亮斜角 / 槽位右下高光
    public static final int PANEL_SHADOW   = 0xFF9A9FB4; // #9a9fb4 面板右下暗斜角 / 未选中页签金属灰
    public static final int TAB_TOP_LIGHT  = 0xFFBDC1D2; // #bdc1d2 未选中页签左上柔光
    public static final int SLOT_SHADOW    = 0xFF878FA5; // #878fa5 槽位左上内阴影 / 蚀刻箭头底色
    public static final int SLOT_CORNER    = 0xFF696D88; // #696d88 槽位左上深点 / 右页签接触阴影
    public static final int CORNER_AA      = 0xFF4D4D67; // #4d4d67 外框圆角过渡 & 次级文字色
    public static final int OUTLINE        = 0xFF413F54; // #413f54 1px 外轮廓 & 主文字色
    public static final int SELECTION      = 0xFFACE9FF; // #ace9ff 选中电光蓝
    public static final int SELECTION_FILL = 0x667997C4; // 选中槽位半透明钢蓝内衬
    public static final int CARD_BG        = 0xFFBABECE; // #babece 浅色内嵌信息卡底色

    // AE2 Dark Terminal Telemetry Well & Status Pill Colors
    public static final int SCREEN_WELL_BG = 0xFF212432; // #212432 深色遥测终端底色
    public static final int SCREEN_ROW_ALT = 0xFF262A3A; // #262a3a 遥测屏交替微条纹
    public static final int SCREEN_SHADOW  = 0xFF141620; // #141620 遥测屏左上内阴影
    public static final int BADGE_BG       = 0xFF242838; // #242838 顶栏状态胶囊底色
    public static final int SCREEN_HEADER  = 0xFFACE9FF; // #ace9ff 遥测标题电光蓝
    public static final int SCREEN_VALUE   = 0xFFF0F3FA; // #f0f3fa 遥测主数值白
    public static final int SCREEN_MUTED   = 0xFFA6AEC4; // #a6aec4 遥测次级标签灰蓝
    public static final int STATUS_OK      = 0xFF5EEAB8; // #5eeab8 在线/运行中翠绿
    public static final int STATUS_WARN    = 0xFFFFC86B; // #ffc86b 待机/蒸汽琥珀黄
    public static final int STATUS_ERR     = 0xFFFF7A8A; // #ff7a8a 离线/未成型告警红

    // AE2 Fluix Progress Gradient
    public static final int FLUIX_TOP      = 0xFFACE9FF;
    public static final int FLUIX_MID      = 0xFF7B9CEB;
    public static final int FLUIX_BOT      = 0xFF6054A6;

    // Layout Metrics
    public static final int HEADER_HEIGHT     = 15;
    public static final int INV_HEADER_HEIGHT = 12;
    public static final int TOP_TAB_Y         = -21;
    public static final int TOP_TAB_HEIGHT    = 21;
    public static final int TOP_TAB_STRIDE    = 24;
    public static final int TOP_TAB_WIDTH     = 22;

    private GtlAe2Palette() {}
}
