package server;

import org.omg.CORBA.*;
import org.omg.PortableServer.*;
import org.omg.CosNaming.*;

import java.util.Properties;
import taskhive.*;

public class TaskServer {

    public static void main(String[] args) {
        try {
            
            Properties props = new Properties();
            props.put("org.omg.CORBA.ORBInitialHost", "10.114.106.203");
            props.put("org.omg.CORBA.ORBInitialPort", "1050");

            String hostname = System.getProperty("ORBInitialHost");
            System.out.println("Server hostname: " + hostname);

            ORB orb = ORB.init(args, props);
            // Get reference to RootPOA and activate the POA manager
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();

            //Create instances of services
            UserServiceImpl userServiceImpl = new UserServiceImpl();
            TaskServiceImpl taskServiceImpl = new TaskServiceImpl();

            //Get CORBA object references for the services
            org.omg.CORBA.Object userRef = rootpoa.servant_to_reference(userServiceImpl);
            UserService userService = UserServiceHelper.narrow(userRef);

            org.omg.CORBA.Object taskRef = rootpoa.servant_to_reference(taskServiceImpl);
            TaskService taskService = TaskServiceHelper.narrow(taskRef);

            //Get naming context
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);

            //Bind services to naming service
            NameComponent[] userName = ncRef.to_name("UserService");
            ncRef.rebind(userName, userService);

            NameComponent[] taskName = ncRef.to_name("TaskService");
            ncRef.rebind(taskName, taskService);

            System.out.println("CORBA Server is ready and running...");

            //Keep the server running
            orb.run();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
