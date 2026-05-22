#ifndef LOGINWINDOW_H
#define LOGINWINDOW_H

#include <QWidget>
#include <QLineEdit>
#include <QPushButton>
#include <QLabel>
#include <QStackedWidget>

class LoginWindow : public QWidget {
    Q_OBJECT

public:
    explicit LoginWindow(QWidget* parent = nullptr);

private:
    // Stacked widget to switch login/register
    QStackedWidget* stackedWidget;

    // Login widgets
    QWidget* loginPanel;
    QLineEdit* loginUsername;
    QLineEdit* loginPassword;
    QPushButton* loginButton;
    QLabel* switchToRegisterLabel;

    // Register widgets
    QWidget* registerPanel;
    QLineEdit* regUsername;
    QLineEdit* regPassword;
    QLineEdit* regConfirmPassword;
    QPushButton* registerButton;
    QLabel* switchToLoginLabel;

private slots:
    void showRegisterPanel();
    void showLoginPanel();
    void handleLogin();
    void handleRegister();

    // helper functions to create UI layouts
    void setupLoginPanel();
    void setupRegisterPanel();
};

#endif // LOGINWINDOW_H