import React, { useState, useEffect } from 'react';
import { courseService, enrollmentService } from '../services/api';
import { Form, Button, Alert, Row, Col, Card } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';

const EnrollmentUI = () => {
    const [courses, setCourses] = useState([]);
    const [currentStudent, setCurrentStudent] = useState(null);
    const [selectedCourse, setSelectedCourse] = useState('');
    const [message, setMessage] = useState(null);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    useEffect(() => {
        // Load student from session
        const savedStudent = localStorage.getItem('currentStudent');
        if (savedStudent) {
            setCurrentStudent(JSON.parse(savedStudent));
        } else {
            navigate('/login');
        }

        // Load courses
        courseService.getAll().then(res => {
            if (Array.isArray(res.data)) setCourses(res.data);
            else console.error('Courses data is not an array:', res.data);
        }).catch(err => console.error('Failed to fetch courses:', err));
    }, [navigate]);

    const handleEnroll = (e) => {
        e.preventDefault();
        if (!currentStudent || !selectedCourse) return;

        setLoading(true);
        setMessage(null);
        setError(null);

        enrollmentService.enroll(currentStudent.id, selectedCourse)
            .then(() => {
                const course = courses.find(c => c.id == selectedCourse);
                setMessage(`Successfully enrolled in ${course?.title}! ✨ Check your portal for updates.`);
                setSelectedCourse('');
            })
            .catch(err => {
                setError(err.response?.data?.message || 'Enrollment failed. You might already be enrolled in this course.');
            })
            .finally(() => setLoading(false));
    };

    if (!currentStudent) return null;

    return (
        <div className="container mt-4 animate__animated animate__fadeIn">
            <Row className="justify-content-center">
                <Col lg={8}>
                    <Card className="glass-card-react p-4 p-md-5 rounded-5 shadow-lg border-0 bg-white">
                        <div className="text-center mb-5">
                            <div className="bg-primary text-white rounded-circle d-inline-flex align-items-center justify-content-center mb-3 shadow" style={{ width: '70px', height: '70px' }}>
                                <i className="bi bi-journal-plus fs-2"></i>
                            </div>
                            <h2 className="fw-bold">Course Enrollment</h2>
                            <p className="text-muted">Register for your next academic challenge, <strong>{currentStudent.firstName}</strong>!</p>
                        </div>

                        {message && <Alert variant="success" className="rounded-4 mb-4 shadow-sm animate__animated animate__headShake">{message}</Alert>}
                        {error && <Alert variant="danger" className="rounded-4 mb-4 shadow-sm">{error}</Alert>}

                        <div className="bg-light bg-opacity-50 p-4 rounded-4 mb-5 border">
                            <h6 className="text-uppercase text-primary fw-bold small mb-3">Student Context</h6>
                            <div className="d-flex align-items-center">
                                <div className="avatar-sm bg-primary text-white rounded-pill px-3 py-1 me-3 small fw-bold">
                                    {currentStudent.matricule}
                                </div>
                                <div className="fw-bold text-dark">{currentStudent.firstName} {currentStudent.lastName}</div>
                            </div>
                        </div>

                        <Form onSubmit={handleEnroll}>
                            <Form.Group className="mb-4">
                                <Form.Label className="small fw-bold text-muted text-uppercase">Select Your Course</Form.Label>
                                <Form.Select
                                    size="lg"
                                    value={selectedCourse}
                                    onChange={e => setSelectedCourse(e.target.value)}
                                    className="rounded-pill px-4 border-2"
                                    required
                                >
                                    <option value="">-- Click to choose a course --</option>
                                    {courses.map(c => (
                                        <option key={c.id} value={c.id}>
                                            {c.title} ({c.code}) - {c.creditHours} Credits
                                        </option>
                                    ))}
                                </Form.Select>
                            </Form.Group>

                            <Button
                                type="submit"
                                variant="primary"
                                className="btn-lg w-100 rounded-pill shadow-lg py-3 fw-bold"
                                disabled={!selectedCourse || loading}
                            >
                                {loading ? 'Processing...' : 'Confirm Enrollment'}
                            </Button>
                        </Form>
                    </Card>
                </Col>
            </Row>
        </div>
    );
};

export default EnrollmentUI;
