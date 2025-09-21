package io.github.toshiki428.taskreports

/**
 * 作業の種類を表すenumクラス。
 */
enum class CategoryMode(val id: Int) {
    /**
     * 実装。種類番号は1。
     */
    IMPLEMENTATION(1),

    /**
     * 打ち合わせ。種類番号は2。
     */
    MEETING(2),

    /**
     * 資料作成。種類番号は3。
     */
    DOCUMENTATION(3),

    /**
     * 顧客対応。種類番号は4。
     */
    CUSTOMER_SUPPORT(4),

    /**
     * 設計。種類番号は5。
     */
    DESIGN(5),

    /**
     * その他。種類番号は6。
     */
    OTHER(6)
}

fun CategoryMode.toStringResId(): Int {
    return when(this) {
        CategoryMode.IMPLEMENTATION -> R.string.category_implementation
        CategoryMode.MEETING -> R.string.category_meeting
        CategoryMode.DOCUMENTATION -> R.string.category_documentation
        CategoryMode.CUSTOMER_SUPPORT -> R.string.category_customer_support
        CategoryMode.DESIGN -> R.string.category_design
        CategoryMode.OTHER -> R.string.category_other
    }
}
