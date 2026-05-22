#include "TaskClientContext.h"

// Initialize static members
CORBA::ORB_var TaskClientContext::orb = nullptr;
taskhive::UserService_var TaskClientContext::userService = nullptr;
taskhive::TaskService_var TaskClientContext::taskService = nullptr;
User TaskClientContext::currentUser;