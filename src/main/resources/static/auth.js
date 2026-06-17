const BASE_URL = 'http://localhost:8081/api';

// ═══════════════════════════════════════
//  AUTH UTILITIES
// ═══════════════════════════════════════

function getLoggedInUser() {
  return JSON.parse(localStorage.getItem('user'));
}

function requireLogin() {
  if (!getLoggedInUser()) {
    window.location.href = 'login.html';
  }
}

function logout() {
  fetch(`${BASE_URL}/auth/logout`, {
    method: 'POST',
    credentials: 'include'
  }).finally(() => {
    // Purge all old active sessions 
    localStorage.clear();
    window.location.href = 'login.html';
  });
}

/**
 * Global Interceptor for Authenticated API Pipeline calls.
 * Emits silent diagnostic warning triggers instead of blocking alert strings.
 */
async function authFetch(url, options = {}) {
  if (!getLoggedInUser()) {
    window.location.href = 'login.html';
    return;
  }

  options.credentials = 'include';
  options.headers = {
    ...options.headers,
    'Content-Type': 'application/json'
  };

  try {
    const res = await fetch(url, options);

    if (res.status === 401 || res.status === 403) {
      console.warn('Session invalidated or context rejected by server.');
      localStorage.clear();
      window.location.href = 'login.html';
      return;
    }

    return res;
  } catch (err) {
    console.error('Network failure executing core interceptor call:', err);
    throw err;
  }
}

// ═══════════════════════════════════════
//  REGISTER — Dynamic Fields
// ═══════════════════════════════════════

const roleSelect = document.getElementById('role');
const extraFields = document.getElementById('extraFields');

if (roleSelect && extraFields) {
  roleSelect.addEventListener('change', () => {
    const role = roleSelect.value;

    if (role === 'PATIENT') {
      extraFields.innerHTML = `
        <div class="mb-2">
          <input type="text" class="form-control" id="phone" placeholder="Phone" required>
        </div>
        <div class="mb-2">
          <input type="text" class="form-control" id="address" placeholder="Address" required>
        </div>
        <div class="mb-2">
          <label class="form-label">Date of Birth</label>
          <input type="date" class="form-control" id="dob" required>
        </div>
      `;
    }
    else if (role === 'DOCTOR') {
      extraFields.innerHTML = `
        <div class="mb-2">
          <input type="tel" class="form-control" id="phone" placeholder="Phone" minlength="10" maxlength="10" pattern="\\d{10}" required>
        </div>
        <div class="mb-2">
          <input type="text" class="form-control" id="specialization" placeholder="Specialization" required>
        </div>
        <div class="mb-2">
          <input type="number" class="form-control" id="experience" placeholder="Experience (in Years)" min="0" required>
        </div>
        <div class="mb-2">
          <label class="form-label">Start Time</label>
          <input type="time" class="form-control" id="start" required>
        </div>
        <div class="mb-2">
          <label class="form-label">End Time</label>
          <input type="time" class="form-control" id="end" required>
        </div>
      `;
    }
    else if (role === 'ADMIN') {
      extraFields.innerHTML = `
        <div class="mb-2">
          <input type="text" class="form-control" id="adminRole" placeholder="Admin Role" required>
        </div>
      `;
    } else {
      extraFields.innerHTML = '';
    }
  });

  // Execute initial change notification matching second design architecture
  roleSelect.dispatchEvent(new Event('change'));
}

// ═══════════════════════════════════════
//  REGISTER SUBMIT
// ═══════════════════════════════════════

const registerForm = document.getElementById('registerForm');

if (registerForm) {
  registerForm.addEventListener('submit', async (e) => {
    e.preventDefault();

    const role = document.getElementById('role').value;
    const msg  = document.getElementById('message');

    if (!role || role === 'ROLE') {
      msg.innerText = 'Please select a role!';
      msg.className = 'message error';
      return;
    }

    let data = {
      name:     document.getElementById('name').value.trim(),
      email:    document.getElementById('email').value.trim(),
      password: document.getElementById('password').value.trim(),
      role:     role.toUpperCase()
    };

    if (role === 'PATIENT') {
      data.phone   = document.getElementById('phone').value.trim();
      data.address = document.getElementById('address').value.trim();
      data.dob     = document.getElementById('dob').value;
    }
    else if (role === 'DOCTOR') {
      data.phone          = document.getElementById('phone').value.trim();
      data.specialization = document.getElementById('specialization').value.trim();
      data.experience     = parseInt(document.getElementById('experience').value, 10);
      data.startTime      = document.getElementById('start').value;
      data.endTime        = document.getElementById('end').value;
    }
    else if (role === 'ADMIN') {
      data.adminRole = document.getElementById('adminRole') ? document.getElementById('adminRole').value.trim() : data.role;
    }

    try {
      const res = await fetch(`${BASE_URL}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });

      if (res.ok) {
        msg.innerText = 'Registration successful!';
        msg.className = 'message success';
        registerForm.reset();
        if (roleSelect) {
          roleSelect.value = '';
          roleSelect.dispatchEvent(new Event('change'));
        }
      } else {
        const errorText = await res.text();
        try {
          const errorObj = JSON.parse(errorText);
          msg.innerText = errorObj.message || 'Registration failed!';
        } catch (jsonParseError) {
          msg.innerText = errorText || 'Registration failed!';
        }
        msg.className = 'message error';
      }
    } catch (e) {
      console.error('Full Error context log:', e);
      msg.innerText = 'Network error! Unable to connect to the database server.';
      msg.className = 'message error';
    }
  });
}

// ═══════════════════════════════════════
//  LOGIN SUBMIT
// ═══════════════════════════════════════

const loginForm = document.getElementById('loginForm');

if (loginForm) {
  loginForm.addEventListener('submit', async (e) => {
    e.preventDefault();

    const msg = document.getElementById('loginMessage');

    const data = {
      email:    document.getElementById('loginEmail').value.trim(),
      password: document.getElementById('loginPassword').value.trim(),
      role:     document.getElementById('loginRole').value
    };

    if (!data.role) {
      msg.innerText = 'Select a role';
      msg.className = 'message error';
      return;
    }

    try {
      const res = await fetch(`${BASE_URL}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data)
      });

      const result = await res.text();

      if (res.ok) {
        msg.className = 'message success';
        msg.innerText = 'Login Successful!';

        try {
          const userData = JSON.parse(result);
          const userRole = (userData.role || data.role).toUpperCase();

          // Unified system synchronization tags
          localStorage.setItem('user', JSON.stringify(userData));
          localStorage.setItem('token', userData.token || 'mock_session_token_string');

          // Normalization bridge mappings for multi-role structures
          if (userRole === 'DOCTOR') {
            const formattedDoctor = {
              id:             userData.id || userData.doctorId,
              doctorId:       userData.doctorId || userData.id,
              name:           userData.name || 'Doctor',
              role:           'DOCTOR',
              specialization: userData.specialization || 'Medical Specialist',
              email:          userData.email,
              phone:          userData.phone || 'N/A',
              experience:     userData.experience !== undefined ? userData.experience : '',
              startTime:      userData.startTime || userData.start,
              endTime:        userData.endTime || userData.end,
              availability:   userData.availability
            };
            localStorage.setItem('loggedInDoctor', JSON.stringify(formattedDoctor));
          } 
          else if (userRole === 'PATIENT') {
            localStorage.setItem('loggedInPatient', JSON.stringify(userData));
          } 
          else if (userRole === 'ADMIN') {
            localStorage.setItem('loggedInAdmin', JSON.stringify(userData));
          }

          // Page-routing state machine
          setTimeout(() => {
            if (userRole === 'ADMIN') {
              window.location.href = 'admin_dashboard.html';
            } else if (userRole === 'PATIENT') {
              window.location.href = 'patient_dashboard.html';
            } else {
              window.location.href = 'doctor_dashboard.html';
            }
          }, 1000);

        } catch (sessionError) {
          console.error('Session mapping extraction fault:', sessionError);
          msg.innerText = 'Error parsing profile mapping object from database.';
          msg.className = 'message error';
        }
      } else {
        try {
          const errorObj = JSON.parse(result);
          msg.innerText = errorObj.message || 'Login Failed!';
        } catch (jsonError) {
          msg.innerText = result || 'Login Failed!';
        }
        msg.className = 'message error';
      }
    } catch (e) {
      console.error('Login Error:', e);
      msg.innerText = 'Unable to connect to server. Please check your backend.';
      msg.className = 'message error';
    }
  });
}