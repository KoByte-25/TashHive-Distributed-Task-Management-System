#pragma once

#include <QWidget>
#include <QVBoxLayout>
#include <QGridLayout>
#include <QPushButton>
#include <QLabel>
#include <QScrollArea>
#include <QFrame>

#include "TaskService.hh"

class Home : public QWidget
{
    Q_OBJECT

public:
    explicit Home(QWidget* parent = nullptr);

private:
    QVBoxLayout* mainLayout;
    QWidget* taskListContainer;
    QGridLayout* taskListLayout;
    QPushButton* createTaskBtn;
    QPushButton* logoutBtn;
    QLabel* usernameLabel;

    void loadTasks();
    int calculateGridColumns();
    void addTaskCard(const taskhive::Task& task, bool isCompleted, const QString& checkboxLabel, int row, int col);
    void showCreateTaskDialog();
    void showEditTaskDialog(taskhive::Task task);
};