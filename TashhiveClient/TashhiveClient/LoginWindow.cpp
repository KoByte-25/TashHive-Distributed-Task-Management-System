#include "LoginWindow.h"
#include "TaskClientContext.h"
#include <QVBoxLayout>
#include <QHBoxLayout>
#include <QFormLayout>
#include <QMessageBox>
#include <QRegularExpression>
#include "Home.h"

LoginWindow::LoginWindow(QWidget* parent)
    : QWidget(parent)
{
    setWindowTitle("TaskHive Login");
    setMinimumSize(600, 400);

    stackedWidget = new QStackedWidget(this);

    // Initialize login and register panels
    loginPanel = new QWidget();
    registerPanel = new QWidget();

    setupLoginPanel();
    setupRegisterPanel();
    // Add panels to stacked widget
    stackedWidget->addWidget(loginPanel);
    stackedWidget->addWidget(registerPanel);

    QVBoxLayout* mainLayout = new QVBoxLayout(this);
    mainLayout->addWidget(stackedWidget);
    setLayout(mainLayout);

    showLoginPanel(); // show login first
}

void LoginWindow::setupLoginPanel() {
    QVBoxLayout* layout = new QVBoxLayout(loginPanel);

    QLabel* userLabel = new QLabel("Username:", loginPanel);
    loginUsername = new QLineEdit(loginPanel);

    QLabel* passLabel = new QLabel("Password:", loginPanel);
    loginPassword = new QLineEdit(loginPanel);
    loginPassword->setEchoMode(QLineEdit::Password);

    loginButton = new QPushButton("Login", loginPanel);
    switchToRegisterLabel = new QLabel("Don't have an account? <a href='#'>Register</a> now!", loginPanel);
    switchToRegisterLabel->setTextFormat(Qt::RichText);
    switchToRegisterLabel->setTextInteractionFlags(Qt::TextBrowserInteraction);
    switchToRegisterLabel->setOpenExternalLinks(false);

    layout->addWidget(userLabel);
    layout->addWidget(loginUsername);
    layout->addWidget(passLabel);
    layout->addWidget(loginPassword);
    layout->addWidget(loginButton);
    layout->addWidget(switchToRegisterLabel);
    layout->addStretch();

    // Connect signals
    connect(loginButton, &QPushButton::clicked, this, &LoginWindow::handleLogin);
    connect(switchToRegisterLabel, &QLabel::linkActivated, this, &LoginWindow::showRegisterPanel);
}

void LoginWindow::setupRegisterPanel() {
    QVBoxLayout* layout = new QVBoxLayout(registerPanel);

    QLabel* userLabel = new QLabel("Username (email):", registerPanel);
    regUsername = new QLineEdit(registerPanel);

    QLabel* passLabel = new QLabel("Password:", registerPanel);
    regPassword = new QLineEdit(registerPanel);
    regPassword->setEchoMode(QLineEdit::Password);

    QLabel* confirmLabel = new QLabel("Confirm Password:", registerPanel);
    regConfirmPassword = new QLineEdit(registerPanel);
    regConfirmPassword->setEchoMode(QLineEdit::Password);

    registerButton = new QPushButton("Register", registerPanel);
    switchToLoginLabel = new QLabel("Already have an account? <a href='#'>Back to Login</a>", registerPanel);
    switchToLoginLabel->setTextFormat(Qt::RichText);
    switchToLoginLabel->setTextInteractionFlags(Qt::TextBrowserInteraction);
    switchToLoginLabel->setOpenExternalLinks(false);

    layout->addWidget(userLabel);
    layout->addWidget(regUsername);
    layout->addWidget(passLabel);
    layout->addWidget(regPassword);
    layout->addWidget(confirmLabel);
    layout->addWidget(regConfirmPassword);
    layout->addWidget(registerButton);
    layout->addWidget(switchToLoginLabel);
    layout->addStretch();

    // Connect signals
    connect(registerButton, &QPushButton::clicked, this, &LoginWindow::handleRegister);
    connect(switchToLoginLabel, &QLabel::linkActivated, this, &LoginWindow::showLoginPanel);
}

void LoginWindow::showLoginPanel()
{
    stackedWidget->setCurrentWidget(loginPanel);
}

void LoginWindow::showRegisterPanel()
{
    stackedWidget->setCurrentWidget(registerPanel);
}

void LoginWindow::handleLogin() {
    QString username = loginUsername->text();
    QString password = loginPassword->text();

    if (username.isEmpty() || password.isEmpty()) {
        QMessageBox::warning(this, "Login", "Please enter username and password.");
        return;
    }

    try {
        taskhive::User* userPtr = TaskClientContext::userService->loginUser(
            username.toStdString().c_str(),
            password.toStdString().c_str()
        );

        if (!userPtr) {
            QMessageBox::critical(this, "Login", "Server returned null user!");
            return;
        }

        if (userPtr->id < 0) {
            QString msg = (userPtr->id == -1) ? "Username does not exist" : "Incorrect password";
            QMessageBox::warning(this, "Login Failed", msg);
            return;
        }

        // Successful login
        TaskClientContext::currentUser.id = userPtr->id;
        TaskClientContext::currentUser.username = std::string(userPtr->username.in());
        TaskClientContext::currentUser.email = std::string(userPtr->email.in());

        Home* home = new Home();
        home->show();
        this->close();
    }
    catch (const CORBA::Exception& e) {
        QMessageBox::critical(this, "CORBA Error", "ORB exception during login");
    }
}

void LoginWindow::handleRegister() {
    QString email = regUsername->text();
    QString password = regPassword->text();
    QString confirm = regConfirmPassword->text();

    if (email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
        QMessageBox::warning(this, "Register", "All fields are required.");
        return;
    }

    if (password != confirm) {
        QMessageBox::warning(this, "Register", "Passwords do not match.");
        return;
    }

    // Strong password rule:
// At least 1 uppercase, 1 lowercase, 1 digit, 1 special char, min 8 length
    QRegularExpression strongPassword(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-={}\\[\\]:;\"'<>,.?/]).{8,}$"
    );

    if (!strongPassword.match(password).hasMatch()) {
        QMessageBox::warning(this,
            "Weak Password",
            "Password must be at least 8 characters long and contain:\n"
            "- 1 uppercase letter\n"
            "- 1 lowercase letter\n"
            "- 1 number\n"
            "- 1 special character"
        );
        return;
    }
    try {
        taskhive::User* userPtr = TaskClientContext::userService->registerUser(
            email.toStdString().c_str(),
            password.toStdString().c_str()
        );

        if (!userPtr || userPtr->id < 0) {
            QMessageBox::warning(this, "Register Failed", "Email already exists or registration failed.");
            return;
        }

        // Successful registration
        TaskClientContext::currentUser.id = userPtr->id;
        TaskClientContext::currentUser.username = userPtr->username;
        TaskClientContext::currentUser.email = userPtr->email;

        Home* home = new Home();
        home->show();
        this->close();
    }
    catch (const CORBA::Exception& e) {
        QMessageBox::critical(this, "CORBA Error", "ORB exception during registration");
    }
}