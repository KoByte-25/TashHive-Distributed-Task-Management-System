package client;

import org.omg.CORBA.ORB;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import taskhive.Task;
import taskhive.TaskService;
import taskhive.TaskServiceHelper;
import taskhive.User;
import taskhive.UserService;
import taskhive.UserServiceHelper;

public class TaskClient {

    public static void main(String[] args) {
        try {
            // 1. Initialize ORB
            ORB orb = ORB.init(args, null);

            // 2. Get Naming Service reference
            org.omg.CORBA.Object objRef =
                    orb.resolve_initial_references("NameService");
            NamingContextExt ncRef =
                    NamingContextExtHelper.narrow(objRef);

            // 3. Lookup services
            UserService userService =
                    UserServiceHelper.narrow(
                            ncRef.resolve_str("UserService"));

            TaskService taskService =
                    TaskServiceHelper.narrow(
                            ncRef.resolve_str("TaskService"));

            System.out.println("Connected to CORBA services!");

            // ============================
            // REGISTER USER
            // ============================
            // User user = userService.registerUser("Wai Lin Aung", "Wai12345");

            // if (user.id == -1) {
            //     System.out.println("Username already exists");
            //     return;
            // }

            // System.out.println("Welcome " + user.username);
            // long userId = user.id;

            // ============================
            // CREATE TASK
            // ============================
            // long taskId = taskService.createTask(
            //         "Test Task",
            //         "This task is created from CORBA client",
            //         "NEW",
            //         userId,
            //         1
            // );

            // System.out.println("Created task ID: " + taskId);

            // ============================
            // Login
            // ============================
            // User user = userService.loginUser("San Ye", "San12345");

            // if (user.id == -1) {
            //     System.out.println("Username does not exist");
            // } else if (user.id == -2) {
            //     System.out.println("Wrong password");
            // } else {
            //     System.out.println("Welcome " + user.username);
            //     long uid = user.id;

            //     // Load tasks for this user
            //     Task[] tasks = taskService.getAllTasks(uid);
            //     System.out.println("Tasks for user " + user.username + ":");
            //     for (Task t : tasks) {
            //         System.out.println(
            //                 "Task ID: " + t.id +
            //                 ", Title: " + t.title +
            //                 ", Status: " + t.status +
            //                 ", Priority: " + t.priority
            //         );
            //     }
            // }

            // ============================
            // GET ALL TASKS FOR USER
            // ============================
            // Task[] tasks = taskService.getAllTasks(userId);

            // System.out.println("Tasks for user " + user.username + ":");
            // for (Task t : tasks) {
            //     System.out.println(
            //             "Task ID: " + t.id +
            //             ", Title: " + t.title +
            //             ", Status: " + t.status +
            //             ", Priority: " + t.priority
            //     );
            // }

            // ============================
            // Update Task
            // ============================
            // Task task = taskService.getTask(12);
            // System.out.println("Before update: " + task.title + ", " + task.description + ", " + task.status + "," + task.priority);    
            // task.title = "Buy Groceries";
            // task.description = "Milk, Bread, Eggs";
            // task.status = "IN_PROGRESS";
            // task.priority = 2;
            // taskService.updateTask(task);
            // Task updatedTask = taskService.getTask(12);
            // System.out.println("After update: " + updatedTask.title + ", " + updatedTask.description + ", " + updatedTask.status + "," + updatedTask.priority);    

            // ============================
            // Delete Task
            // ============================
            //taskService.deleteTask(14);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
