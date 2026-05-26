Project Description

"TaskHive" is a distributed client-server task management system. The server is implemented in Java using CORBA (Common Object Request Broker Architecture), which enables clients to be developed in different programming languages for maximum flexibility.

Client Implementation:
For demonstration purposes, I developed two client applications: one in Java and another in C++. This showcases CORBA's cross-language compatibility and the system's distributed architecture.

Functionality:
Clients can create user accounts, with all registration logic handled securely by the server. Once registered, users can create, view, update, and delete their personal tasks. The server processes all task operations—including creation, updates, and deletions—and ensures that each client only sees their own tasks. This centralized approach maintains data consistency and security across all connected clients.

Architecture:
The server acts as the central coordinator, managing authentication, task operations, and data persistence. All client requests are processed server-side, ensuring consistent business logic regardless of which client platform is used.
