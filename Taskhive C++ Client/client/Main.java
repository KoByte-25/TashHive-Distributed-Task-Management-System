// package client;

// import org.omg.CORBA.ORB; // CORBA ORB
// import taskhive.UserService;
// import taskhive.UserServiceHelper;
// import taskhive.TaskService;
// import taskhive.TaskServiceHelper;
// import javax.swing.JFrame;
// import javax.swing.JLabel;
// import javax.swing.SwingUtilities;

// import java.util.Properties;

// public class Main {

//     public static void main(String[] args) {
//     Properties props = new Properties();
//     props.put("org.omg.CORBA.ORBInitialPort", "1050");
//     props.put("org.omg.CORBA.ORBInitialHost", "192.168.100.39");
//     props.put("java.rmi.server.hostname", "192.168.100.39"); // optional

//     String host = System.getProperty("ORBInitialHost");
//     System.out.println("Connecting to ORB host: " + host);
//     // init ORB
//     TaskClientContext.orb = ORB.init(args, props);

//     org.omg.CORBA.Object objRef =
//             TaskClientContext.orb.string_to_object("corbaname::192.168.100.39:1050#UserService");
//     TaskClientContext.userService = UserServiceHelper.narrow(objRef);

//     objRef = TaskClientContext.orb.string_to_object("corbaname::192.168.100.39:1050#TaskService");
//     TaskClientContext.taskService = TaskServiceHelper.narrow(objRef);

//     // Launch login
//     javax.swing.SwingUtilities.invokeLater(() -> new Login().setVisible(true));

    
//     }
// }

package client;

import org.omg.CORBA.ORB; // CORBA ORB
import taskhive.UserService;
import taskhive.UserServiceHelper;
import taskhive.TaskService;
import taskhive.TaskServiceHelper;

import java.util.Properties;

public class Main {

    public static void main(String[] args) {
        // --- 1. Setup ORB properties ---
        Properties props = new Properties();

        // Default host and port if not passed from command line
        String host = "10.114.106.127";  // server LAN IP
        String port = "1050";            // ORB port

        // Override host and port from command-line arguments if provided
        for (int i = 0; i < args.length; i++) {
            if (args[i].equalsIgnoreCase("-ORBInitialHost") && i + 1 < args.length) {
                host = args[i + 1];
            } else if (args[i].equalsIgnoreCase("-ORBInitialPort") && i + 1 < args.length) {
                port = args[i + 1];
            }
        }

        props.put("org.omg.CORBA.ORBInitialHost", host);
        props.put("org.omg.CORBA.ORBInitialPort", port);

        System.out.println("Connecting to ORB host: " + host + ", port: " + port);

        // --- 2. Initialize ORB ---
        TaskClientContext.orb = ORB.init(args, props);

        try {
            // --- 3. Lookup CORBA services ---
            org.omg.CORBA.Object objRef = TaskClientContext.orb.string_to_object(
                    "corbaname::" + host + ":" + port + "#UserService");
            TaskClientContext.userService = UserServiceHelper.narrow(objRef);

            objRef = TaskClientContext.orb.string_to_object(
                    "corbaname::" + host + ":" + port + "#TaskService");
            TaskClientContext.taskService = TaskServiceHelper.narrow(objRef);

            System.out.println("Connected to UserService and TaskService successfully!");

        } catch (Exception e) {
            System.err.println("Failed to connect to CORBA services:");
            e.printStackTrace();
            System.exit(1);
        }

        // --- 4. Launch login UI ---
        javax.swing.SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}