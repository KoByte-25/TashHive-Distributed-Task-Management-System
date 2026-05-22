package client;

import org.omg.CORBA.ORB;
import taskhive.*;

public class TaskClientContext {
    public static ORB orb;
    public static UserService userService;
    public static TaskService taskService;
    public static User currentUser;
}
