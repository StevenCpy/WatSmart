
data class UserState(
    var currentUser: String = "",
    var isLoggedIn: Boolean = false,
    var backgroundColor1: Long = Colors.GRAY.hex,
    var backgroundColor2: Long = Colors.BLACK.hex,
    var textColor: Long = Colors.WHITE.hex,
    var textColorBold: Long = Colors.CYAN.hex
)