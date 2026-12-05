
import { useEffect, useState } from "react";
import { getStudents } from "./api";

function App() {
    const [students, setStudents] = useState([]);
    const [error, setError] = useState("");

    useEffect(() => {
        getStudents()
            .then(data => {
                setStudents(data);
            })
            .catch(err => {
                setError(err.message);
            });
    }, []);

    return (
        <div>
            <h1>Student Registration Portal</h1>

            <h2>Backend Connection Test</h2>

            {error && <p>{error}</p>}

            {students.map((student, index) => (
                <p key={index}>
                    {JSON.stringify(student)}
                </p>
            ))}

            {!error && students.length === 0 &&
                <p>Connected! No students found yet.</p>
            }
        </div>
    );
}

export default App;
