const API_BASE = "http://localhost:8080/api";

function setCurrentUser(user) {
    localStorage.setItem("rentAnythingUser", JSON.stringify(user));
}

function getCurrentUser() {
    const userStr = localStorage.getItem("rentAnythingUser");
    return userStr ? JSON.parse(userStr) : null;
}

function logout() {
    localStorage.removeItem("rentAnythingUser");
    localStorage.removeItem("currentUser");
    localStorage.removeItem("user");
    window.location.href = "/login.html";
}

// Universal Navbar renderer with profile image support across all pages
document.addEventListener("DOMContentLoaded", () => {
    const navActions = document.getElementById("nav-actions");
    if (navActions) {
        const user = getCurrentUser();
        if (user) {
            const displayName = user.fullName || user.name || user.email || "User";
            
            let avatarHtml = `<i class="fa-solid fa-user-circle text-info fs-5"></i>`;
            if (user.profileImage && user.profileImage.trim() !== "") {
                avatarHtml = `<img src="${user.profileImage}" alt="Profile" style="width: 28px; height: 28px; border-radius: 50%; object-fit: cover; border: 1.5px solid #38bdf8;">`;
            }

            navActions.innerHTML = `
                <a class="nav-link dropdown-toggle text-light fw-semibold d-flex align-items-center gap-2" href="#" role="button" data-bs-toggle="dropdown">
                    ${avatarHtml} Hi, ${displayName.split(' ')[0]}
                </a>
                <ul class="dropdown-menu dropdown-menu-end shadow border-0 rounded-3 mt-2">
                    <li><a class="dropdown-item py-2 fw-medium" href="/profile.html"><i class="fa-solid fa-user me-2 text-primary"></i>Profile</a></li>
                    <li><a class="dropdown-item py-2 fw-medium" href="/edit-profile.html"><i class="fa-solid fa-user-pen me-2 text-warning"></i>Edit Profile</a></li>
                    <li><hr class="dropdown-divider"></li>
                    <li><button class="dropdown-item py-2 fw-medium text-danger" onclick="logout()"><i class="fa-solid fa-right-from-bracket me-2"></i>Logout</button></li>
                </ul>
            `;
        } else {
            navActions.innerHTML = `
                <a href="/login.html" class="btn btn-outline-light btn-sm px-3 rounded-pill fw-semibold">Login</a>
            `;
        }
    }
});