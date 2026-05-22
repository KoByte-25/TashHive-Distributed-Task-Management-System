#include <iostream>
#include <omniORB4/CORBA.h>       // omniORB ORB
#include "TaskClientContext.h"
#include "LoginWindow.h"           // <-- include your login form
#include <QApplication>            // <-- Qt application

int main(int argc, char* argv[]) {

    QApplication app(argc, argv);  // Qt application

    try {
        // --- 1. Initialize ORB ---
        TaskClientContext::orb = CORBA::ORB_init(argc, argv);

        // Default host/port
        std::string host = "10.114.106.127";
        std::string port = "1050";

        // Process command-line args for ORBInitialHost/Port
        for (int i = 1; i < argc; i++) {
            if (std::string(argv[i]) == "-ORBInitialHost" && i + 1 < argc) {
                host = argv[i + 1];
            }
            else if (std::string(argv[i]) == "-ORBInitialPort" && i + 1 < argc) {
                port = argv[i + 1];
            }
        }

        std::cout << "Connecting to ORB host: " << host << ", port: " << port << std::endl;

        // --- 2. Obtain service references ---
        CORBA::Object_var objRef;

        objRef = TaskClientContext::orb->string_to_object(
            ("corbaname::" + host + ":" + port + "#UserService").c_str()
        );
        TaskClientContext::userService = taskhive::UserService::_narrow(objRef);

        objRef = TaskClientContext::orb->string_to_object(
            ("corbaname::" + host + ":" + port + "#TaskService").c_str()
        );
        TaskClientContext::taskService = taskhive::TaskService::_narrow(objRef);

        std::cout << "UserService obtained successfully!" << std::endl;
        std::cout << "TaskService obtained successfully!" << std::endl;

    }
    catch (CORBA::Exception& e) {
        std::cerr << "CORBA exception: " << e._name() << std::endl;
        return 1;
    }
    catch (std::exception& e) {
        std::cerr << "STD exception: " << e.what() << std::endl;
        return 1;
    }

    // --- 3. Launch the login GUI ---
    LoginWindow loginWindow;
    loginWindow.show();

    return app.exec();   // start Qt event loop
}