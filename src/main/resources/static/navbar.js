// navbar.js
document.addEventListener("DOMContentLoaded", () => {
  const navbarContainer = document.getElementById("global-navbar");
 
  if (!navbarContainer) {
    console.warn("Global navbar target placeholder element (#global-navbar) was not found on this page layout.");
    return;
  }
 
  // Detect Active User Session Contexts from local storage structures
  const sessionData = localStorage.getItem("loggedInDoctor");
  let actionButtonHtml = "";
 
  if (sessionData) {
    // User is logged in -> Show the authenticated context Logout action button
    actionButtonHtml = `
      <button class="btn btn-secondary-theme btn-sm" id="logoutBtn">
        <i class="fa-solid fa-sign-out-alt me-1"></i>aLogout
      </button>
    `;
  } else {
    // User is anonymous -> Show standard navigation pathways targeting authentication entry points
    actionButtonHtml = `
      <a href="/login.html" class="btn btn-primary-theme btn-sm text-decoration-none px-3" style="font-size: 0.85rem;">
        <i class="fa-solid fa-right-to-bracket me-1"></i>Doctor Login
      </a>
    `;
  }
 
  // Inject the universal template matrix safely across your system layers
  navbarContainer.innerHTML = `
    <nav class="navbar navbar-expand-lg bg-white border-bottom shadow-sm mb-4">
      <div class="container">
        <a class="navbar-brand">
          <i class="fa-solid fa-house-medical me-2 text-primary"></i>Medicare
        </a>
        <div class="d-flex align-items-center gap-2">
          ${actionButtonHtml}
        </div>
      </div>
    </nav>
  `;
 
  // Bind the self-contained security lifecycle termination block dynamically
  const logoutButton = document.getElementById("logoutBtn");
  if (logoutButton) {
    logoutButton.addEventListener("click", () => {
      localStorage.removeItem("loggedInDoctor");
      window.location.href = "/login.html";
    });
  }
});
 