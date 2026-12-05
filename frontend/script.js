const $ = id => document.getElementById(id);

const API_BASE_URL = window.location.port === "8080"
    ? "/api"
    : "http://localhost:8080/api";

let student = null;

function getSavedStudent() {
    try {
        return JSON.parse(localStorage.getItem("campusStudent"));
    } catch {
        return null;
    }
}

function saveStudent() {
    localStorage.setItem("campusStudent", JSON.stringify(student));
}

function showPage(id) {
    ["loginPage", "registerPage", "dashboard"].forEach(page => {
        $(page).classList.add("hidden");
    });

    $(id).classList.remove("hidden");
}

function showLoading(callback) {
    $("loading").classList.remove("hidden");

    setTimeout(() => {
        $("loading").classList.add("hidden");
        callback();
    }, 600);
}

function safe(value) {
    return String(value ?? "").replace(/[&<>"']/g, c => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[c]);
}

function formatYear(year) {
    const labels = {
        1: "1st Year",
        2: "2nd Year",
        3: "3rd Year",
        4: "4th Year"
    };
    return labels[year] || (year ? String(year) : "Not provided");
}

function makeDetails(data) {
    return Object.entries(data).map(([key, value]) => `
        <div class="detail-item">
            <small>${safe(key)}</small>
            <b>${safe(value || "Not provided")}</b>
        </div>
    `).join("");
}

async function apiRequest(path, options = {}) {
    const response = await fetch(`${API_BASE_URL}${path}`, {
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        },
        ...options
    });

    const text = await response.text();
    let payload = null;
    try {
        payload = text ? JSON.parse(text) : null;
    } catch {
        payload = null;
    }

    if (!response.ok) {
        const message = (payload && payload.message) || `Request failed (${response.status})`;
        throw new Error(message);
    }

    return payload;
}

async function loadStudentDetails(studentId) {
    const [marks, attendance] = await Promise.all([
        apiRequest(`/academics/${encodeURIComponent(studentId)}`),
        apiRequest(`/attendance/${encodeURIComponent(studentId)}`)
    ]);
    student.marks = Array.isArray(marks) ? marks : [];
    student.attendance = Array.isArray(attendance) ? attendance : [];
    saveStudent();
}

function renderDashboard() {
    const displayId = student.studentId || student.id;
    $("topName").textContent = student.name;
    $("welcomeName").textContent = student.name.split(" ")[0];
    $("avatar").textContent = student.name.charAt(0).toUpperCase();

    const personal = {
        "Student ID": displayId,
        "Full Name": student.name,
        "Email": student.email,
        "Phone": student.phone,
        "Date of Birth": student.dob,
        "Gender": student.gender,
        "City": student.city,
        "College": student.college
    };

    $("overviewInfo").innerHTML = makeDetails(personal);
    $("profileInfo").innerHTML = makeDetails(personal);

    $("academicInfo").innerHTML = makeDetails({
        "College": student.college,
        "Department": student.department,
        "Course": student.course,
        "Current Year": formatYear(student.year),
        "Student ID": displayId
    });

    const marks = Array.isArray(student.marks) ? student.marks : [];
    const avgMark = marks.length
        ? Math.round(marks.reduce((sum, m) => sum + Number(m.marks ?? m.score ?? 0), 0) / marks.length)
        : 0;

    $("academicProgressStat").textContent = `${avgMark}%`;
    $("academicProgressDesc").textContent = marks.length
        ? (avgMark >= 50 ? "On track" : "Needs attention")
        : "No marks added";
    $("academicSummary").textContent = marks.length
        ? `Academic progress: ${avgMark}% (average of ${marks.length} subject${marks.length > 1 ? "s" : ""})`
        : "Academic progress: 0% (no marks added yet)";

    $("marksInfo").innerHTML = marks.length
        ? `
            <table class="marks-table">
                <thead>
                    <tr><th>Subject</th><th>Marks (out of 100)</th></tr>
                </thead>
                <tbody>
                    ${marks.map(mark => `
                        <tr>
                            <td>${safe(mark.subject || "Not provided")}</td>
                            <td>${safe(mark.marks ?? mark.score)} / 100</td>
                        </tr>
                    `).join("")}
                </tbody>
            </table>
        `
        : '<p class="empty-marks">No academic marks added yet.</p>';

    const attendance = Array.isArray(student.attendance) ? student.attendance : [];
    const totalDays = attendance.length;
    const presentCount = attendance.filter(a => String(a.status || "").toLowerCase() === "present").length;
    const absentCount = totalDays - presentCount;
    const attendancePct = totalDays ? Math.round((presentCount / totalDays) * 100) : 0;

    $("attendanceStat").textContent = `${attendancePct}%`;
    $("attendanceDesc").textContent = totalDays
        ? (attendancePct >= 75 ? "Good standing" : "Low attendance")
        : "No records yet";
    $("attendancePercent").textContent = `${attendancePct}%`;
    $("attendanceProgressBar").style.width = `${attendancePct}%`;
    $("attendanceNote").textContent = totalDays
        ? "Overall attendance"
        : "No attendance records yet";
    $("presentDays").textContent = `Present: ${presentCount} days`;
    $("absentDays").textContent = `Absent: ${absentCount} days`;
    $("workingDays").textContent = `Working Days: ${totalDays} days`;

    $("admissionInfo").innerHTML = makeDetails({
        "Student ID": displayId,
        "Student Name": student.name,
        "College": student.college,
        "Department": student.department,
        "Course": student.course,
        "Admission Status": "Registered"
    });
}

function openDashboard() {
    showPage("dashboard");
    renderDashboard();
    navigate("overview");
}

// LOGIN

$("loginForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const id = $("loginId").value.trim().toUpperCase();
    const password = $("loginPassword").value;

    $("loginError").textContent = "";

    try {
        const loggedIn = await apiRequest("/auth/login", {
            method: "POST",
            body: JSON.stringify({ studentId: id, password })
        });

        student = loggedIn;
        await loadStudentDetails(student.studentId);
        showLoading(openDashboard);
    } catch (err) {
        $("loginError").textContent = err.message || "Invalid Student ID or Password.";
    }
});

// SHOW REGISTRATION

$("showRegister").addEventListener("click", function(event) {
    event.preventDefault();
    $("registerError").textContent = "";
    showPage("registerPage");
});

// BACK TO LOGIN

$("showLogin").addEventListener("click", function(event) {
    event.preventDefault();
    $("loginError").textContent = "";
    showPage("loginPage");
});

function addMarkRow() {
    const row = document.createElement("div");
    row.className = "mark-row";
    row.innerHTML = `
        <div>
            <label>Subject</label>
            <input class="mark-subject" type="text" required>
        </div>
        <div>
            <label>Mark (0-100)</label>
            <input class="mark-score" type="number" min="0" max="100"
                   step="1" required>
        </div>
        <button type="button" class="remove-mark-btn">Remove</button>
    `;
    $("marksList").appendChild(row);
}

$("addMarkBtn").addEventListener("click", addMarkRow);

$("marksList").addEventListener("click", function(event) {
    const removeButton = event.target.closest(".remove-mark-btn");
    if (removeButton) {
        removeButton.closest(".mark-row").remove();
    }
});

$("academicMarksForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        await apiRequest(`/academics/${encodeURIComponent(student.studentId)}`, {
            method: "POST",
            body: JSON.stringify({
                subject: $("academicSubject").value.trim(),
                marks: Math.round(Number($("academicScore").value)),
                semester: 1
            })
        });

        await loadStudentDetails(student.studentId);
        this.reset();
        renderDashboard();
    } catch (err) {
        alert(err.message || "Failed to add academic mark.");
    }
});

// REGISTER STUDENT

$("registerForm").addEventListener("submit", async function(event) {
    event.preventDefault();
    $("registerError").textContent = "";

    const marks = Array.from(document.querySelectorAll(".mark-row")).map(row => ({
        subject: row.querySelector(".mark-subject").value.trim(),
        marks: Math.round(Number(row.querySelector(".mark-score").value)),
        semester: 1
    }));

    const payload = {
        password: $("regPassword").value,
        name: $("name").value.trim(),
        email: $("email").value.trim(),
        phone: $("phone").value.trim(),
        dob: $("dob").value,
        gender: $("gender").value,
        college: $("college").value.trim(),
        department: $("department").value,
        course: $("course").value,
        year: parseInt($("year").value, 10) || 1,
        city: $("city").value.trim(),
        marks
    };

    try {
        const created = await apiRequest("/students/register", {
            method: "POST",
            body: JSON.stringify(payload)
        });

        student = created;
        await loadStudentDetails(student.studentId);

        this.reset();
        $("marksList").innerHTML = "";

        alert("Registration successful!\nYour Student ID: " + student.studentId);
        showLoading(openDashboard);
    } catch (err) {
        $("registerError").textContent = err.message || "Registration failed.";
    }
});

// NAVIGATION

function navigate(page) {
    document.querySelectorAll(".content-page").forEach(section => {
        section.classList.add("hidden");
    });

    $(page).classList.remove("hidden");

    document.querySelectorAll(".nav-btn").forEach(button => {
        button.classList.remove("active");

        if (button.dataset.page === page) {
            button.classList.add("active");
        }
    });

    const titles = {
        overview: "Overview",
        profile: "My Profile",
        academics: "Academics",
        attendance: "Attendance",
        admission: "Admission Details"
    };

    $("pageTitle").textContent = titles[page];
}

document.querySelectorAll(".nav-btn").forEach(button => {
    button.addEventListener("click", function() {
        navigate(this.dataset.page);
    });
});

// EDIT PROFILE

$("editProfileBtn").addEventListener("click", function() {
    $("editName").value = student.name || "";
    $("editEmail").value = student.email || "";
    $("editPhone").value = student.phone || "";
    $("editCity").value = student.city || "";

    $("editProfileForm").classList.remove("hidden");
});

$("cancelEdit").addEventListener("click", function() {
    $("editProfileForm").classList.add("hidden");
});

$("editProfileForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const updated = await apiRequest(`/students/${encodeURIComponent(student.studentId)}`, {
            method: "PUT",
            body: JSON.stringify({
                name: $("editName").value.trim(),
                email: $("editEmail").value.trim(),
                phone: $("editPhone").value.trim(),
                city: $("editCity").value.trim()
            })
        });

        student = { ...student, ...updated };
        saveStudent();
        renderDashboard();

        $("editProfileForm").classList.add("hidden");
        alert("Profile updated successfully!");
    } catch (err) {
        alert(err.message || "Failed to update profile.");
    }
});

// LOGOUT

$("logoutBtn").addEventListener("click", function() {
    student = null;

    $("loginForm").reset();
    $("loginError").textContent = "";

    showPage("loginPage");
});

const initialSaved = getSavedStudent();
if (initialSaved && initialSaved.studentId) {
    $("loginId").value = initialSaved.studentId;
}
showPage(initialSaved ? "loginPage" : "registerPage");
