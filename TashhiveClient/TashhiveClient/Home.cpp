#include "Home.h"
#include "TaskClientContext.h"
#include "LoginWindow.h"

#include <QScrollArea>
#include <QHBoxLayout>
#include <QVBoxLayout>
#include <QMessageBox>
#include <QDialog>
#include <QLineEdit>
#include <QTextEdit>
#include <QComboBox>
#include <QCheckBox>
#include <QPushButton>
#include <QLabel>
#include <QFrame>
#include <QPixmap>
#include <QIcon>

Home::Home(QWidget* parent)
    : QWidget(parent)
{
    setWindowTitle("TaskHive - Home");
    setMinimumSize(900, 600);
    setStyleSheet("background-color: #f5f5f5;");

    mainLayout = new QVBoxLayout(this);
    mainLayout->setContentsMargins(20, 20, 20, 20);

    // ====== Top bar with right-aligned user info ======
    QHBoxLayout* topBar = new QHBoxLayout();
    topBar->addStretch(); // push everything to right

    // User panel with username and buttons stacked vertically
    QWidget* userPanel = new QWidget();
    QVBoxLayout* userPanelLayout = new QVBoxLayout(userPanel);
    userPanelLayout->setSpacing(5);
    userPanelLayout->setContentsMargins(0, 0, 0, 0);

    // Username label
    usernameLabel = new QLabel(TaskClientContext::currentUser.username.c_str());
    usernameLabel->setStyleSheet("font-weight: bold; font-size: 14px; color: #333;");
    usernameLabel->setAlignment(Qt::AlignCenter);
    userPanelLayout->addWidget(usernameLabel);

    // Create task button (+ icon style)
    createTaskBtn = new QPushButton("+");
    createTaskBtn->setFont(QFont("Arial", 20, QFont::Bold));
    createTaskBtn->setFixedSize(40, 40);
    createTaskBtn->setStyleSheet(
        "QPushButton {"
        "background-color: #4CAF50;"
        "color: white;"
        "border-radius: 20px;"
        "border: none;"
        "}"
        "QPushButton:hover {"
        "background-color: #45a049;"
        "}"
    );
    createTaskBtn->setToolTip("Create a new task");
    userPanelLayout->addWidget(createTaskBtn, 0, Qt::AlignCenter);

    // Logout button
    logoutBtn = new QPushButton("Logout");
    logoutBtn->setStyleSheet(
        "QPushButton {"
        "background-color: #f44336;"
        "color: white;"
        "border: none;"
        "padding: 5px 15px;"
        "border-radius: 4px;"
        "}"
        "QPushButton:hover {"
        "background-color: #d32f2f;"
        "}"
    );
    userPanelLayout->addWidget(logoutBtn, 0, Qt::AlignCenter);

    topBar->addWidget(userPanel);
    mainLayout->addLayout(topBar);

    // ====== Scrollable task cards area (Grid layout) ======
    QScrollArea* scrollArea = new QScrollArea();
    scrollArea->setWidgetResizable(true);
    scrollArea->setStyleSheet("QScrollArea { border: none; background-color: #f5f5f5; }");

    taskListContainer = new QWidget();
    taskListLayout = new QGridLayout(taskListContainer);
    taskListLayout->setSpacing(20);
    taskListLayout->setAlignment(Qt::AlignTop);

    scrollArea->setWidget(taskListContainer);
    mainLayout->addWidget(scrollArea);

    // ====== Connect signals ======
    connect(createTaskBtn, &QPushButton::clicked, this, &Home::showCreateTaskDialog);
    connect(logoutBtn, &QPushButton::clicked, this, [=]() {
        try {
            TaskClientContext::userService->logout(TaskClientContext::currentUser.id);
        }
        catch (...) {}

        this->close();  // Close home window

        // Create and show login window
        LoginWindow* loginWindow = new LoginWindow();
        loginWindow->show();
        });
    // ====== Load tasks ======
    loadTasks();
}

// ======================== Load tasks ========================
void Home::loadTasks()
{
    // Clear grid
    QLayoutItem* child;
    while ((child = taskListLayout->takeAt(0)) != nullptr) {
        if (child->widget()) {
            child->widget()->deleteLater();
        }
        delete child;
    }

    try {
        taskhive::TaskSeq_var list = TaskClientContext::taskService->getAllTasks(TaskClientContext::currentUser.id);

        if (list.operator->() == nullptr || list->length() == 0) {
            // Show empty state message in center
            QLabel* emptyLabel = new QLabel("There are no tasks created yet. You can create one using the + button.");
            emptyLabel->setAlignment(Qt::AlignCenter);
            emptyLabel->setStyleSheet("color: #999; font-size: 14px; padding: 40px;");
            taskListLayout->addWidget(emptyLabel, 0, 0, 1, 3, Qt::AlignCenter);
            return;
        }

        // Separate pending and completed
        std::vector<taskhive::Task> pending;
        std::vector<taskhive::Task> completed;

        taskhive::TaskSeq* seq = list.operator->();
        for (CORBA::ULong i = 0; i < seq->length(); ++i) {
            taskhive::Task t = (*seq)[i];
            QString status = QString::fromUtf8(t.status.in());
            if (status.compare("completed", Qt::CaseInsensitive) == 0) {
                completed.push_back(t);
            }
            else {
                pending.push_back(t);
            }
        }

        // Calculate grid columns based on width
        int columns = calculateGridColumns();

        // Add pending tasks first
        int row = 0, col = 0;
        for (const auto& task : pending) {
            addTaskCard(task, false, "Complete", row, col);
            col++;
            if (col >= columns) {
                col = 0;
                row++;
            }
        }

        // Add completed tasks after
        for (const auto& task : completed) {
            addTaskCard(task, true, "Completed", row, col);
            col++;
            if (col >= columns) {
                col = 0;
                row++;
            }
        }
    }
    catch (const CORBA::Exception& e) {
        QMessageBox::critical(this, "Error", QString("Failed to load tasks: %1").arg(e._name()));
    }
    catch (...) {
        QMessageBox::critical(this, "Error", "Failed to load tasks");
    }
}

int Home::calculateGridColumns()
{
    int cardWidth = 280;
    int containerWidth = taskListContainer->width();
    if (containerWidth <= 0) return 3; // default

    int columns = qMax(1, containerWidth / (cardWidth + 20));
    return qMin(columns, 5); // cap at 5 columns
}

void Home::addTaskCard(const taskhive::Task& task, bool isCompleted, const QString& checkboxLabel, int row, int col)
{
    // Card frame
    QFrame* card = new QFrame();
    card->setFixedSize(280, 200);
    card->setFrameShape(QFrame::StyledPanel);

    if (isCompleted) {
        card->setStyleSheet(
            "QFrame {"
            "border: 1px solid #ddd;"
            "border-radius: 8px;"
            "background-color: #e6e6e6;"
            "}"
        );
    }
    else {
        card->setStyleSheet(
            "QFrame {"
            "border: 1px solid #ddd;"
            "border-radius: 8px;"
            "background-color: white;"
            "}"
        );
    }

    // Main layout
    QVBoxLayout* layout = new QVBoxLayout(card);
    layout->setContentsMargins(10, 10, 10, 10);
    layout->setSpacing(8);

    // ===== TOP PANEL: Title + Edit/Delete buttons =====
    QHBoxLayout* topLayout = new QHBoxLayout();

    // Title
    QLabel* titleLabel = new QLabel(QString("<b>%1</b>").arg(QString::fromUtf8(task.title.in())));
    titleLabel->setWordWrap(true);
    titleLabel->setStyleSheet("font-size: 14px; color: #333;");

    // Action buttons (Edit/Delete)
    QHBoxLayout* actionLayout = new QHBoxLayout();
    actionLayout->setSpacing(5);

    QPushButton* editBtn = new QPushButton();
    QPushButton* deleteBtn = new QPushButton();

    // Use built-in Qt icons
    QIcon editIcon = style()->standardIcon(QStyle::SP_FileDialogDetailedView);
    QIcon deleteIcon = style()->standardIcon(QStyle::SP_TrashIcon);

    // Style buttons as icons (using text as fallback if icons not available)
    editBtn->setIcon(editIcon);
    deleteBtn->setIcon(deleteIcon);

    editBtn->setIconSize(QSize(24, 24));
    deleteBtn->setIconSize(QSize(24, 24));

    // Style buttons with no border
    editBtn->setStyleSheet("QPushButton { border: none; background-color: transparent; }");
    deleteBtn->setStyleSheet("QPushButton { border: none; background-color: transparent; }");

    editBtn->setToolTip("Edit task");
    deleteBtn->setToolTip("Delete task");

    actionLayout->addWidget(editBtn);
    actionLayout->addWidget(deleteBtn);

    topLayout->addWidget(titleLabel);
    topLayout->addStretch();
    topLayout->addLayout(actionLayout);

    // ===== CENTER: Description =====
    QLabel* descLabel = new QLabel(QString::fromUtf8(task.description.in()));
    descLabel->setWordWrap(true);
    descLabel->setStyleSheet("color: #666; font-size: 12px;");
    descLabel->setFixedHeight(80);

    // ===== BOTTOM: Checkbox =====
    QHBoxLayout* bottomLayout = new QHBoxLayout();
    QCheckBox* statusCheck = new QCheckBox(checkboxLabel);
    statusCheck->setChecked(isCompleted);
    statusCheck->setStyleSheet(
        "QCheckBox {"
        "color: #333;"
        "font-size: 12px;"
        "}"
    );
    bottomLayout->addWidget(statusCheck);
    bottomLayout->addStretch();

    // Add all sections to card
    layout->addLayout(topLayout);
    layout->addWidget(descLabel);
    layout->addLayout(bottomLayout);

    // Add to grid
    taskListLayout->addWidget(card, row, col, Qt::AlignTop);

    // ===== CONNECTIONS =====

    // Checkbox toggles status
    connect(statusCheck, &QCheckBox::toggled, this, [this, task, statusCheck](bool checked) {
        try {
            taskhive::Task updatedTask = task;
            updatedTask.status = CORBA::string_dup(checked ? "completed" : "pending");
            TaskClientContext::taskService->updateTask(updatedTask);
            loadTasks(); // Reload to reorder
        }
        catch (const CORBA::Exception& e) {
            QMessageBox::warning(this, "Error", QString("Failed to update status: %1").arg(e._name()));
            statusCheck->setChecked(!checked); // revert
        }
        });

    // Delete button
    connect(deleteBtn, &QPushButton::clicked, this, [this, card, task]() {
        // Then set stylesheet on the message box (you'll need to create it manually instead)
        QMessageBox msgBox(this);
        msgBox.setWindowTitle("Confirm Delete");
        msgBox.setText("Are you sure you want to delete this task?");
        msgBox.setStandardButtons(QMessageBox::Yes | QMessageBox::No);
        msgBox.setStyleSheet("QLabel { color: Red; } QPushButton { color: black; }");
        int reply = msgBox.exec();

        if (reply == QMessageBox::Yes) {
            try {
                TaskClientContext::taskService->deleteTask(task.id);
                loadTasks();
            }
            catch (const CORBA::Exception& e) {
                QMessageBox::warning(this, "Error", QString("Failed to delete task: %1").arg(e._name()));
            }
        }
        });

    // Edit button
    connect(editBtn, &QPushButton::clicked, this, [this, task]() {
        showEditTaskDialog(task);
        });
}

// ======================== Create Task Dialog ========================
void Home::showCreateTaskDialog()
{
    QDialog dialog(this);
    dialog.setWindowTitle("Fill Task Information");
    dialog.setModal(true);
    dialog.setFixedSize(400, 400);

    QVBoxLayout* mainLayout = new QVBoxLayout(&dialog);
    mainLayout->setContentsMargins(20, 20, 20, 20);
    mainLayout->setSpacing(10);

    // Title
    QLabel* titleLabel = new QLabel("Task Title:");
    titleLabel->setStyleSheet("color: black;"); // or whatever color you want
    mainLayout->addWidget(titleLabel);
    QLineEdit* titleEdit = new QLineEdit();
    titleEdit->setStyleSheet("color: black;"); // or whatever color you want
    titleEdit->setPlaceholderText("Enter task title");
    mainLayout->addWidget(titleEdit);

    // Description
    QLabel* descLabel = new QLabel("Description:");
    descLabel->setStyleSheet("color: black;");
    mainLayout->addWidget(descLabel); 
    QTextEdit* descEdit = new QTextEdit();
    descEdit->setStyleSheet("color: black;"); // or whatever color you want
    descEdit->setPlaceholderText("Enter task description");
    descEdit->setMaximumHeight(150);
    mainLayout->addWidget(descEdit);

    // Priority
    QLabel* priorityLabel = new QLabel("Priority:");
    priorityLabel->setStyleSheet("color: black;");
    mainLayout->addWidget(priorityLabel); 
    QComboBox* priorityCombo = new QComboBox();
    priorityCombo->setStyleSheet("color: black;"); // or whatever color you want
    priorityCombo->addItems({ "Very Important", "Major", "Minor" });
    mainLayout->addWidget(priorityCombo);

    mainLayout->addStretch();

    // Create button
    QPushButton* createBtn = new QPushButton("Create Task");
    createBtn->setStyleSheet(
        "QPushButton {"
        "background-color: #4CAF50;"
        "color: white;"
        "border: none;"
        "padding: 10px;"
        "border-radius: 4px;"
        "font-weight: bold;"
        "}"
        "QPushButton:hover {"
        "background-color: #45a049;"
        "}"
    );
    mainLayout->addWidget(createBtn);

    connect(createBtn, &QPushButton::clicked, [&]() {
        if (titleEdit->text().isEmpty()) {
            QMessageBox::warning(&dialog, "Validation", "Title cannot be empty");
            return;
        }

        try {
            // Map priority
            long long priority = 1; // Very Important (1)
            if (priorityCombo->currentIndex() == 1) priority = 2; // Major (2)
            else if (priorityCombo->currentIndex() == 2) priority = 3; // Minor (3)

            TaskClientContext::taskService->createTask(
                titleEdit->text().toStdString().c_str(),
                descEdit->toPlainText().toStdString().c_str(),
                "pending",
                TaskClientContext::currentUser.id,
                priority
            );

            dialog.accept();
            loadTasks();
        }
        catch (const CORBA::Exception& e) {
            QMessageBox::warning(&dialog, "Error", QString("Failed to create task: %1").arg(e._name()));
        }
        });

    dialog.exec();
}

// ======================== Edit Task Dialog ========================
void Home::showEditTaskDialog(taskhive::Task task)
{
    QDialog dialog(this);
    dialog.setWindowTitle("Edit Task Information");
    dialog.setModal(true);
    dialog.setFixedSize(400, 350);

    QVBoxLayout* mainLayout = new QVBoxLayout(&dialog);
    mainLayout->setContentsMargins(20, 20, 20, 20);
    mainLayout->setSpacing(10);

    // Title
    QLabel* titleLabel = new QLabel("Title:");
    titleLabel->setStyleSheet("color: black;");
    mainLayout->addWidget(titleLabel); 
    QLineEdit* titleEdit = new QLineEdit(QString::fromUtf8(task.title.in()));
    titleEdit->setStyleSheet("color: black;"); // or whatever color you want
    mainLayout->addWidget(titleEdit);

    // Description
    QLabel* descLabel = new QLabel("Description:");
    descLabel->setStyleSheet("color: black;");
    mainLayout->addWidget(descLabel); 
    QTextEdit* descEdit = new QTextEdit(QString::fromUtf8(task.description.in()));
    descEdit->setStyleSheet("color: black;"); // or whatever color you want
    descEdit->setMaximumHeight(100);
    mainLayout->addWidget(descEdit);

    // Priority
    QLabel* priorityLabel = new QLabel("Priority:");
    priorityLabel->setStyleSheet("color: black;");
    mainLayout->addWidget(priorityLabel); 
    QComboBox* priorityCombo = new QComboBox();
    priorityCombo->setStyleSheet("color: black;"); // or whatever color you want
    priorityCombo->addItems({ "Very Important", "Major", "Minor" });

    // Set current priority (assuming 1=Important, 2=Major, 3=Minor)
    int priorityIndex = qBound(0, (int)task.priority - 1, 2);
    priorityCombo->setCurrentIndex(priorityIndex);
    mainLayout->addWidget(priorityCombo);

    mainLayout->addStretch();

    // Buttons
    QHBoxLayout* buttonLayout = new QHBoxLayout();

    QPushButton* confirmBtn = new QPushButton("Confirm");
    confirmBtn->setStyleSheet(
        "QPushButton {"
        "background-color: #2196F3;"
        "color: white;"
        "border: none;"
        "padding: 8px 20px;"
        "border-radius: 4px;"
        "}"
        "QPushButton:hover {"
        "background-color: #1976D2;"
        "}"
    );

    QPushButton* cancelBtn = new QPushButton("Cancel");
    cancelBtn->setStyleSheet(
        "QPushButton {"
        "background-color: #9e9e9e;"
        "color: white;"
        "border: none;"
        "padding: 8px 20px;"
        "border-radius: 4px;"
        "}"
        "QPushButton:hover {"
        "background-color: #757575;"
        "}"
    );

    buttonLayout->addWidget(confirmBtn);
    buttonLayout->addWidget(cancelBtn);
    mainLayout->addLayout(buttonLayout);

    // Confirm action
    connect(confirmBtn, &QPushButton::clicked, [&]() {
        if (titleEdit->text().isEmpty()) {
            QMessageBox::warning(&dialog, "Validation", "Title cannot be empty");
            return;
        }

        try {
            task.title = CORBA::string_dup(titleEdit->text().toStdString().c_str());
            task.description = CORBA::string_dup(descEdit->toPlainText().toStdString().c_str());
            task.priority = priorityCombo->currentIndex() + 1; // Convert back to 1-3
            task.status = CORBA::string_dup("pending"); // Reset to pending after edit

            TaskClientContext::taskService->updateTask(task);
            dialog.accept();
            loadTasks();
        }
        catch (const CORBA::Exception& e) {
            QMessageBox::warning(&dialog, "Error", QString("Failed to update task: %1").arg(e._name()));
        }
        });

    // Cancel action
    connect(cancelBtn, &QPushButton::clicked, &dialog, &QDialog::reject);

    dialog.exec();
}