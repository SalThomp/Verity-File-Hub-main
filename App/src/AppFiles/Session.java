// keeps track of who's logged in so nobody ever has to type their user id.
// (this is the answer to Sal's "make the user id automatic" note)
// every create call in the UI just passes Session.currentUserId
public class Session {
    public static int currentUserId = -1;
    public static String currentUserName = "";

    public static void logIn(int userId, String userName) {
        currentUserId = userId;
        currentUserName = userName;
    }

    public static void logOut() {
        currentUserId = -1;
        currentUserName = "";
    }

    public static boolean isLoggedIn() {
        return currentUserId != -1;
    }
}
