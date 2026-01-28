import React, { useState, useEffect } from 'react';
import { studentService } from '../services/api';
import { Table, Spinner, Badge } from 'react-bootstrap';

const StudentList = () => {
    const [students, setStudents] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        studentService.getAll()
            .then(response => {
                console.log('Students API response:', response.data);
                if (Array.isArray(response.data)) {
                    setStudents(response.data);
                } else {
                    console.error('Expected array for students, got:', typeof response.data);
                    setStudents([]);
                    setError('Unexpected data format for students directory.');
                }
                setLoading(false);
            })
            .catch(err => {
                console.error('Student fetch error:', err);
                setError('Failed to fetch students. Note: You might need to be logged in.');
                setLoading(false);
            });
    }, []);

    if (loading) return <div className="text-center mt-5"><Spinner animation="border" variant="primary" /></div>;
    if (error) return <div className="alert alert-danger mt-3">{error}</div>;

    if (!Array.isArray(students) || students.length === 0) {
        return (
            <div className="container mt-4">
                <h2 className="mb-4">Student Directory</h2>
                <div className="alert alert-info py-4 text-center glass-card-react border-0">
                    <i className="bi bi-info-circle fs-2 mb-3 d-block"></i>
                    No students currently registered in the system.
                </div>
            </div>
        );
    }

    return (
        <div className="container mt-4">
            <h2 className="mb-4">Student Directory</h2>
            <div className="bg-white p-4 rounded-4 shadow-sm">
                <Table hover responsive borderless className="align-middle">
                    <thead className="table-light">
                        <tr>
                            <th>Matricule</th>
                            <th>Full Name</th>
                            <th>Email</th>
                            <th>Speciality</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        {students.map(student => (
                            <tr key={student.id}>
                                <td className="fw-bold text-primary">{student.matricule}</td>
                                <td>{student.firstName} {student.lastName}</td>
                                <td>{student.email}</td>
                                <td>{student.speciality?.name || 'N/A'}</td>
                                <td><Badge bg="success" className="rounded-pill">Active</Badge></td>
                            </tr>
                        ))}
                    </tbody>
                </Table>
            </div>
        </div>
    );
};

export default StudentList;
