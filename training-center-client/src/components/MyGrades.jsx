import React, { useState, useEffect } from 'react';
import { gradeService } from '../services/api';
import { Card, Table, Spinner, Badge, ProgressBar } from 'react-bootstrap';

const MyGrades = ({ studentId }) => {
    const [grades, setGrades] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        if (!studentId) return;

        gradeService.getStudentGrades(studentId)
            .then(res => {
                if (Array.isArray(res.data)) setGrades(res.data);
                else {
                    console.error('Grades is not an array:', res.data);
                    setGrades([]);
                }
            })
            .catch(err => {
                console.error('Grade fetch error:', err);
                setError('Could not load grades.');
            })
            .finally(() => setLoading(false));
    }, [studentId]);

    const getGradeColor = (val) => {
        if (val >= 16) return 'success';
        if (val >= 12) return 'info';
        if (val >= 10) return 'warning';
        return 'danger';
    };

    if (loading) return <Spinner animation="border" className="d-block mx-auto mt-5" />;

    return (
        <div className="animate__animated animate__fadeIn">
            <h4 className="fw-bold mb-4 d-flex align-items-center">
                <i className="bi bi-mortarboard me-3 text-primary"></i>
                Academic Transcript
            </h4>

            <div className="glass-card-react p-0 overflow-hidden rounded-4 border-0 shadow-sm">
                <Table hover responsive className="mb-0 align-middle">
                    <thead className="bg-light">
                        <tr>
                            <th className="ps-4 border-0">COURSE</th>
                            <th className="border-0 text-center">CREDITS</th>
                            <th className="border-0 text-center">SCORE / 20</th>
                            <th className="border-0">PERFORMANCE</th>
                            <th className="pe-4 border-0 text-end">STATUS</th>
                        </tr>
                    </thead>
                    <tbody>
                        {Array.isArray(grades) && grades.map(g => (
                            <tr key={g.id}>
                                <td className="ps-4 py-3">
                                    <div className="fw-bold">{g.course.title}</div>
                                    <div className="extra-small text-muted">{g.course.code}</div>
                                </td>
                                <td className="text-center fw-medium">{g.course.creditHours}</td>
                                <td className="text-center">
                                    <div className={`h5 mb-0 fw-bold text-${getGradeColor(g.value)}`}>
                                        {g.value.toFixed(1)}
                                    </div>
                                </td>
                                <td style={{ minWidth: '150px' }}>
                                    <ProgressBar
                                        now={g.value * 5}
                                        variant={getGradeColor(g.value)}
                                        className="rounded-pill shadow-sm"
                                        style={{ height: '8px' }}
                                    />
                                </td>
                                <td className="pe-4 text-end">
                                    <Badge bg={g.value >= 10 ? 'soft-success' : 'soft-danger'} className={`px-3 py-2 rounded-pill ${g.value >= 10 ? 'text-success' : 'text-danger'} border-0`}>
                                        {g.value >= 10 ? 'Passed' : 'Failed'}
                                    </Badge>
                                </td>
                            </tr>
                        ))}
                        {grades.length === 0 && (
                            <tr>
                                <td colSpan="5" className="text-center py-5 text-muted fst-italic">
                                    No grades have been posted yet for your transcript.
                                </td>
                            </tr>
                        )}
                    </tbody>
                </Table>
            </div>
        </div>
    );
};

export default MyGrades;
