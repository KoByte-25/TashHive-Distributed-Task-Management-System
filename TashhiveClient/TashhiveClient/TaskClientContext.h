#pragma once

#include <CORBA.h>
#include "UserService.hh"
#include "TaskService.hh"
#include <string>

struct User {
    long id = -1;
    std::string username;
    std::string email;
};

class TaskClientContext {
public:
    static CORBA::ORB_var orb;
    static taskhive::UserService_var userService;
    static taskhive::TaskService_var taskService;
    static User currentUser;
};