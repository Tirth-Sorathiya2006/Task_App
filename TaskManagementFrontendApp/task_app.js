// ==================== CONFIGURATION ====================
const API_BASE_URL = "https://task-management-backend-k6zm.onrender.com/api/v1";

// Adjust these if your Java TaskStatus enum uses different names (e.g., "TODO" instead of "PENDING")
const STATUS_REMAINING = "PENDING";
const STATUS_COMPLETED = "COMPLETED";

// ==================== APPLICATION STATE ====================
let state = {
    user: null,         // { id, email }
    authHeader: null,   // Basic Auth header
    currentFilter: "ALL",
    tasks: []
};

// ==================== DOM ELEMENTS ====================
const authView = document.getElementById("auth-view");
const dashboardView = document.getElementById("dashboard-view");
const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");
const authSubtitle = document.getElementById("auth-subtitle");

const sidebar = document.getElementById("sidebar");
const sidebarOverlay = document.getElementById("sidebar-overlay");
const viewTitle = document.getElementById("view-title");
const tasksSection = document.getElementById("tasks-section");
const settingsSection = document.getElementById("settings-section");
const taskListEl = document.getElementById("task-list");
const emptyStateEl = document.getElementById("empty-state");
const loadingSpinner = document.getElementById("loading-spinner");

// Modals
const taskModal = document.getElementById("task-modal");
const taskForm = document.getElementById("task-form");
const confirmModal = document.getElementById("confirm-modal");

// ==================== INITIALIZATION ====================
document.addEventListener("DOMContentLoaded", () => {
    initTheme();
    initPasswordToggles();
    restoreSession();
});

function restoreSession() {
    const savedUser = sessionStorage.getItem("taskflow_user");
    const savedAuth = sessionStorage.getItem("taskflow_auth");

    if (savedUser && savedAuth) {
        state.user = JSON.parse(savedUser);
        state.authHeader = savedAuth;
        enterDashboard();
    } else {
        showAuthView();
    }
}

// ==================== THEME MANAGEMENT ====================
function initTheme() {
    const savedTheme = localStorage.getItem("taskflow_theme") || "light";
    applyTheme(savedTheme);

    document.getElementById("auth-theme-toggle").addEventListener("click", toggleTheme);
    document.getElementById("dash-theme-toggle").addEventListener("click", toggleTheme);
}

function toggleTheme() {
    const current = document.documentElement.getAttribute("data-theme");
    const next = current === "dark" ? "light" : "dark";
    applyTheme(next);
}

function applyTheme(theme) {
    document.documentElement.setAttribute("data-theme", theme);
    localStorage.setItem("taskflow_theme", theme);
    document.querySelectorAll(".theme-icon").forEach(icon => {
        icon.textContent = theme === "dark" ? "☀️" : "🌙";
    });
}

// ==================== PASSWORD EYE TOGGLE ====================
function initPasswordToggles() {
    document.querySelectorAll(".toggle-password").forEach(btn => {
        btn.addEventListener("click", () => {
            const input = document.getElementById(btn.dataset.target);
            if (input.type === "password") {
                input.type = "text";
                btn.textContent = "🙈";
            } else {
                input.type = "password";
                btn.textContent = "👁️";
            }
        });
    });
}

// ==================== API HELPER ====================
async function apiFetch(endpoint, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        ...(state.authHeader ? { "Authorization": state.authHeader } : {}),
        ...options.headers
    };

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers
    });

    if (!response.ok) {
        let errorMsg = `Error ${response.status}`;
        try {
            const errData = await response.json();
            errorMsg = errData.message || errData.error || errorMsg;
        } catch (_) {
            const text = await response.text();
            if (text) errorMsg = text;
        }
        throw new Error(errorMsg);
    }

    const contentType = response.headers.get("content-type");
    if (contentType && contentType.includes("application/json")) {
        return response.json();
    }
    return response.text();
}

// ==================== AUTHENTICATION FLOW ====================
document.getElementById("show-register").addEventListener("click", (e) => {
    e.preventDefault();
    loginForm.classList.add("hidden");
    registerForm.classList.remove("hidden");
    authSubtitle.textContent = "Create a new account to get started";
});

document.getElementById("show-login").addEventListener("click", (e) => {
    e.preventDefault();
    registerForm.classList.add("hidden");
    loginForm.classList.remove("hidden");
    authSubtitle.textContent = "Sign in to manage your tasks";
});

// Register Submit
registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = document.getElementById("reg-email").value.trim();
    const password = document.getElementById("reg-password").value;

    try {
        await apiFetch("/users/register", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });
        showToast("Account created! Please sign in.");
        registerForm.reset();
        document.getElementById("show-login").click();
        document.getElementById("login-email").value = email;
    } catch (err) {
        showToast(err.message, true);
    }
});

// Login Submit
loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = document.getElementById("login-email").value.trim();
    const password = document.getElementById("login-password").value;

    try {
        const userDto = await apiFetch("/users/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });

        state.user = userDto;
        state.authHeader = "Basic " + btoa(`${email}:${password}`);

        sessionStorage.setItem("taskflow_user", JSON.stringify(state.user));
        sessionStorage.setItem("taskflow_auth", state.authHeader);

        loginForm.reset();
        enterDashboard();
        showToast("Welcome back!");
    } catch (err) {
        showToast(err.message, true);
    }
});

function showAuthView() {
    dashboardView.classList.add("hidden");
    authView.classList.remove("hidden");
}

function enterDashboard() {
    authView.classList.add("hidden");
    dashboardView.classList.remove("hidden");

    document.getElementById("sidebar-user-email").textContent = state.user.email;
    document.getElementById("profile-email").textContent = state.user.email;
    document.getElementById("profile-id").textContent = `#${state.user.id}`;

    selectFilter("ALL");
}

function logout() {
    state.user = null;
    state.authHeader = null;
    state.tasks = [];
    sessionStorage.removeItem("taskflow_user");
    sessionStorage.removeItem("taskflow_auth");
    showAuthView();
}

document.getElementById("logout-btn").addEventListener("click", logout);

// ==================== NAVIGATION & DRAWER ====================
document.querySelectorAll(".nav-item[data-filter]").forEach(btn => {
    btn.addEventListener("click", () => {
        selectFilter(btn.dataset.filter);
        closeMobileSidebar();
    });
});

document.getElementById("open-sidebar").addEventListener("click", () => {
    sidebar.classList.add("open");
    sidebarOverlay.classList.remove("hidden");
});

document.getElementById("close-sidebar").addEventListener("click", closeMobileSidebar);
sidebarOverlay.addEventListener("click", closeMobileSidebar);

function closeMobileSidebar() {
    sidebar.classList.remove("open");
    sidebarOverlay.classList.add("hidden");
}

function selectFilter(filter) {
    state.currentFilter = filter;

    document.querySelectorAll(".nav-item[data-filter]").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.filter === filter);
    });

    const titles = {
        ALL: "All Tasks",
        REMAINING: "Remaining Tasks",
        COMPLETED: "Completed Tasks",
        EASY: "Easy Tasks",
        MEDIUM: "Medium Tasks",
        HARD: "Hard Tasks",
        SETTINGS: "Account Settings"
    };
    viewTitle.textContent = titles[filter] || "Tasks";

    const addBtn = document.getElementById("open-add-task-btn");

    if (filter === "SETTINGS") {
        tasksSection.classList.add("hidden");
        settingsSection.classList.remove("hidden");
        addBtn.classList.add("hidden");
    } else {
        settingsSection.classList.add("hidden");
        tasksSection.classList.remove("hidden");
        addBtn.classList.remove("hidden");
        loadTasks();
    }
}

// ==================== LOAD & RENDER TASKS ====================
async function loadTasks() {
    loadingSpinner.classList.remove("hidden");
    taskListEl.innerHTML = "";
    emptyStateEl.classList.add("hidden");

    let endpoint = "/tasks";
    const filter = state.currentFilter;

    if (filter === "COMPLETED") {
        endpoint = `/tasks/status?taskStatus=${STATUS_COMPLETED}`;
    } else if (filter === "REMAINING") {
        endpoint = `/tasks/status?taskStatus=${STATUS_REMAINING}`;
    } else if (["EASY", "MEDIUM", "HARD"].includes(filter)) {
        endpoint = `/tasks/difficulty?difficulty=${filter}`;
    }

    try {
        const tasks = await apiFetch(endpoint);
        state.tasks = tasks || [];
        renderTasks();
    } catch (err) {
        showToast(err.message, true);
    } finally {
        loadingSpinner.classList.add("hidden");
    }
}

function renderTasks() {
    taskListEl.innerHTML = "";

    if (state.tasks.length === 0) {
        emptyStateEl.classList.remove("hidden");
        return;
    }

    emptyStateEl.classList.add("hidden");

    state.tasks.forEach(task => {
        const isCompleted = task.taskStatus === STATUS_COMPLETED;
        const card = document.createElement("div");
        card.className = `task-card ${isCompleted ? "completed" : ""}`;

        card.innerHTML = `
            <div class="task-card-top">
                <input type="checkbox" class="task-checkbox" ${isCompleted ? "checked" : ""} aria-label="Toggle task completion">
                <div class="task-info">
                    <div class="task-title">${escapeHtml(task.title)}</div>
                    ${task.description ? `<div class="task-desc">${escapeHtml(task.description)}</div>` : ""}
                </div>
            </div>
            <div class="task-card-footer">
                <span class="badge ${task.difficulty}">${task.difficulty}</span>
                <div class="task-actions">
                    <button class="edit-btn" title="Edit Task">✏️</button>
                    <button class="delete-btn" title="Delete Task">🗑️</button>
                </div>
            </div>
        `;

        // Toggle Strikeout & Status via PUT /api/v1/tasks/{taskId}
        const checkbox = card.querySelector(".task-checkbox");
        checkbox.addEventListener("change", () => toggleTaskStatus(task, checkbox.checked));

        // Edit Task
        card.querySelector(".edit-btn").addEventListener("click", () => openTaskModal(task));

        // Delete Task
        card.querySelector(".delete-btn").addEventListener("click", () => {
            openConfirmModal(
                "Delete Task",
                `Are you sure you want to delete "${task.title}"?`,
                () => deleteTask(task.id)
            );
        });

        taskListEl.appendChild(card);
    });
}

// ==================== TASK CRUD OPERATIONS ====================
async function toggleTaskStatus(task, isChecked) {
    const newStatus = isChecked ? STATUS_COMPLETED : STATUS_REMAINING;
    const payload = {
        title: task.title,
        description: task.description || "",
        difficulty: task.difficulty,
        taskStatus: newStatus
    };

    try {
        await apiFetch(`/tasks/${task.id}`, {
            method: "PUT",
            body: JSON.stringify(payload)
        });
        loadTasks();
    } catch (err) {
        showToast(err.message, true);
        loadTasks(); // Revert UI checkbox on failure
    }
}

// Open Modal for Create or Edit
document.getElementById("open-add-task-btn").addEventListener("click", () => openTaskModal());
document.getElementById("empty-add-btn").addEventListener("click", () => openTaskModal());
document.getElementById("close-task-modal").addEventListener("click", closeTaskModal);
document.getElementById("cancel-task-modal").addEventListener("click", closeTaskModal);

function openTaskModal(task = null) {
    const modalTitle = document.getElementById("modal-title");
    document.getElementById("task-id").value = task ? task.id : "";
    document.getElementById("task-title").value = task ? task.title : "";
    document.getElementById("task-desc").value = task ? (task.description || "") : "";
    document.getElementById("task-difficulty").value = task ? task.difficulty : "MEDIUM";
    document.getElementById("task-status").value = task ? task.taskStatus : STATUS_REMAINING;

    modalTitle.textContent = task ? "Edit Task" : "Create New Task";
    taskModal.classList.remove("hidden");
}

function closeTaskModal() {
    taskModal.classList.add("hidden");
    taskForm.reset();
}

taskForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const id = document.getElementById("task-id").value;
    const payload = {
        title: document.getElementById("task-title").value.trim(),
        description: document.getElementById("task-desc").value.trim(),
        difficulty: document.getElementById("task-difficulty").value,
        taskStatus: document.getElementById("task-status").value
    };

    try {
        if (id) {
            await apiFetch(`/tasks/${id}`, {
                method: "PUT",
                body: JSON.stringify(payload)
            });
            showToast("Task updated!");
        } else {
            await apiFetch("/tasks", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            showToast("Task created!");
        }
        closeTaskModal();
        loadTasks();
    } catch (err) {
        showToast(err.message, true);
    }
});

async function deleteTask(taskId) {
    try {
        await apiFetch(`/tasks/${taskId}`, { method: "DELETE" });
        showToast("Task deleted.");
        loadTasks();
    } catch (err) {
        showToast(err.message, true);
    }
}

// ==================== SETTINGS: UPDATE PASSWORD & DELETE USER ====================
document.getElementById("update-password-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const newPassword = document.getElementById("new-password").value;

    try {
        // Matches UserRequestDTO (@Valid email + password)
        await apiFetch("/users/password", {
            method: "PUT",
            body: JSON.stringify({
                email: state.user.email,
                password: newPassword
            })
        });

        // Update stored Basic Auth header with new password
        state.authHeader = "Basic " + btoa(`${state.user.email}:${newPassword}`);
        sessionStorage.setItem("taskflow_auth", state.authHeader);

        document.getElementById("update-password-form").reset();
        showToast("Password updated successfully!");
    } catch (err) {
        showToast(err.message, true);
    }
});

document.getElementById("delete-account-btn").addEventListener("click", () => {
    openConfirmModal(
        "Delete Account",
        "Are you sure you want to permanently delete your profile? This action cannot be undone.",
        async () => {
            try {
                await apiFetch("/users", { method: "DELETE" });
                showToast("Account deleted.");
                logout();
            } catch (err) {
                showToast(err.message, true);
            }
        }
    );
});

// ==================== CONFIRMATION MODAL HELPER ====================
let confirmCallback = null;

function openConfirmModal(title, message, onYes) {
    document.getElementById("confirm-title").textContent = title;
    document.getElementById("confirm-message").textContent = message;
    confirmCallback = onYes;
    confirmModal.classList.remove("hidden");
}

function closeConfirmModal() {
    confirmModal.classList.add("hidden");
    confirmCallback = null;
}

document.getElementById("close-confirm-modal").addEventListener("click", closeConfirmModal);
document.getElementById("confirm-cancel-btn").addEventListener("click", closeConfirmModal);
document.getElementById("confirm-yes-btn").addEventListener("click", () => {
    if (confirmCallback) confirmCallback();
    closeConfirmModal();
});

// ==================== UTILITIES ====================
function showToast(message, isError = false) {
    const container = document.getElementById("toast-container");
    const toast = document.createElement("div");
    toast.className = `toast ${isError ? "error" : ""}`;
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => {
        toast.remove();
    }, 3500);
}

function escapeHtml(str) {
    const div = document.createElement("div");
    div.textContent = str;
    return div.innerHTML;
}