
const API_BASE_URL = "http://localhost:8080/api";

export async function getStudents() {
    const response = await fetch(`${API_BASE_URL}/students`);

    if (!response.ok) {
        throw new Error("Failed to fetch students");
    }

    return await response.json();
}

export async function registerStudent(studentData) {
    const response = await fetch(`${API_BASE_URL}/students/register`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(studentData)
    });

    if (!response.ok) {
        throw new Error("Student registration failed");
    }

    return await response.json();
}
