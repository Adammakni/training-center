import React, { useState, useEffect } from 'react';
import { studentService, enrollmentService, gradeService } from '../services/api';
import MyGrades from './MyGrades';
import { Row, Col, Card, Button, Badge, ListGroup, Nav, Spinner } from 'react-bootstrap';
import { Link, useNavigate } from 'react-router-dom';

const StudentDashboard = () => {
    const [student, setStudent] = useState(null);
    const [enrollments, setEnrollments] = useState([]);
    const [avgGrade, setAvgGrade] = useState(0);
    const [loading, setLoading] = useState(true);
    const [activeTab, setActiveTab] = useState('courses');
    const navigate = useNavigate();

    useEffect(() => {
        const savedStudent = localStorage.getItem('currentStudent');
        if (savedStudent) {
            const parsed = JSON.parse(savedStudent);
            fetchStudentData(parsed);
        } else {
            navigate('/login');
        }
    }, [navigate]);

    const fetchStudentData = async (studentObj) => {
        setStudent(studentObj);
        setLoading(true);
        try {
            const [enrollRes, avgRes] = await Promise.all([
                enrollmentService.getStudentEnrollments(studentObj.id),
                gradeService.getStudentAverage(studentObj.id)
            ]);

            if (Array.isArray(enrollRes.data)) {
                setEnrollments(enrollRes.data);
            } else {
                setEnrollments([]);
            }

            setAvgGrade(avgRes.data.average || 0);
        } catch (err) {
            console.error('Error fetching data:', err);
            setEnrollments([]);
        } finally {
            setLoading(false);
        }
    };

    const handleLogout = () => {
        localStorage.removeItem('currentStudent');
        setStudent(null);
        setEnrollments([]);
        setAvgGrade(0);
        navigate('/login');
    };

    if (loading || !student) {
        return (
            <div className="container mt-5 text-center py-5">
                <Spinner animation="border" variant="primary" />
                <p className="mt-3 text-muted fw-medium">Securing your session...</p>
            </div>
        );
    }

    return (
        <div className="container mt-4 animate__animated animate__fadeIn">
            {/* Header */}
            <div className="glass-card-react p-4 mb-4 rounded-4 shadow-sm border-0 d-flex justify-content-between align-items-center bg-primary-gradient">
                <div>
                    <h2 className="fw-bold mb-1">Welcome back, {student.firstName}! 👋</h2>
                    <p className="mb-0 opacity-75">Matricule: {student.matricule} | Speciality: {student.speciality?.name}</p>
                </div>
                <Button variant="light" className="rounded-pill px-4 shadow-sm" onClick={handleLogout}>
                    <i className="bi bi-box-arrow-right me-2"></i>Logout
                </Button>
            </div>

            {/* Quick Stats */}
            <Row className="mb-4 g-3">
                <Col md={4}>
                    <Card className="border-0 shadow-sm glass-card-react h-100 p-3">
                        <div className="d-flex align-items-center">
                            <div className="stat-icon bg-gradient-1 text-white rounded-4 p-3 me-3 shadow-sm">
                                <i className="bi bi-book fs-4"></i>
                            </div>
                            <div>
                                <div className="text-muted small fw-bold">ENROLLED COURSES</div>
                                <div className="h4 mb-0 fw-bold">{Array.isArray(enrollments) ? enrollments.length : 0}</div>
                            </div>
                        </div>
                    </Card>
                </Col>
                <Col md={4}>
                    <Card className="border-0 shadow-sm glass-card-react h-100 p-3">
                        <div className="d-flex align-items-center">
                            <div className="stat-icon bg-gradient-2 text-white rounded-4 p-3 me-3 shadow-sm">
                                <i className="bi bi-award fs-4"></i>
                            </div>
                            <div>
                                <div className="text-muted small fw-bold">CURRENT GPA</div>
                                <div className="h4 mb-0 fw-bold">{avgGrade.toFixed(2)} / 20</div>
                            </div>
                        </div>
                    </Card>
                </Col>
                <Col md={4}>
                    <Card className="border-0 shadow-sm glass-card-react h-100 p-3">
                        <div className="d-flex align-items-center">
                            <div className="stat-icon bg-gradient-4 text-white rounded-4 p-3 me-3 shadow-sm">
                                <i className="bi bi-calendar-check fs-4"></i>
                            </div>
                            <div>
                                <div className="text-muted small fw-bold">ACADEMIC STATUS</div>
                                <div className="h4 mb-0 fw-bold">In Good Standing</div>
                            </div>
                        </div>
                    </Card>
                </Col>
            </Row>

            <Nav variant="pills" className="mb-4 bg-white p-2 rounded-pill shadow-sm d-inline-flex border">
                <Nav.Item>
                    <Nav.Link
                        active={activeTab === 'courses'}
                        onClick={() => setActiveTab('courses')}
                        className="rounded-pill px-4 fw-bold cursor-pointer"
                    >
                        <i className="bi bi-journal-text me-2"></i>My Courses
                    </Nav.Link>
                </Nav.Item>
                <Nav.Item>
                    <Nav.Link
                        active={activeTab === 'grades'}
                        onClick={() => setActiveTab('grades')}
                        className="rounded-pill px-4 fw-bold cursor-pointer"
                    >
                        <i className="bi bi-mortarboard me-2"></i>My Grades
                    </Nav.Link>
                </Nav.Item>
            </Nav>

            <Row className="g-4">
                <Col lg={activeTab === 'courses' ? 8 : 12}>
                    <div className="glass-card-react p-4 rounded-4 shadow-sm border-0 h-100">
                        {activeTab === 'courses' ? (
                            <>
                                <div className="d-flex justify-content-between align-items-center mb-4">
                                    <h4 className="fw-bold mb-0">Academic Journey</h4>
                                    <Link to="/courses" className="btn btn-soft-primary btn-sm rounded-pill px-3">Browse More</Link>
                                </div>
                                <ListGroup variant="flush">
                                    {Array.isArray(enrollments) && enrollments.map(e => (
                                        <ListGroup.Item key={e.id} className="px-0 py-3 bg-transparent border-bottom">
                                            <div className="d-flex justify-content-between align-items-center">
                                                <div className="d-flex align-items-center">
                                                    <div className="avatar-sm bg-light text-primary rounded-circle me-3 text-center" style={{ width: '45px', height: '45px', lineHeight: '45px' }}>
                                                        <i className="bi bi-bookmark-star fs-5"></i>
                                                    </div>
                                                    <div>
                                                        <div className="fw-bold text-dark">{e.course.title}</div>
                                                        <div className="text-muted extra-small">{e.course.code} | {e.course.creditHours} Credits</div>
                                                    </div>
                                                </div>
                                                <Badge bg={e.status === 'ACTIVE' ? 'success' : 'secondary'} className="rounded-pill px-3 py-2">
                                                    {e.status}
                                                </Badge>
                                            </div>
                                        </ListGroup.Item>
                                    ))}
                                    {(!Array.isArray(enrollments) || enrollments.length === 0) && (
                                        <div className="text-center py-5">
                                            <div className="opacity-25 mb-2"><i className="bi bi-journal-x fs-1"></i></div>
                                            <p className="text-muted">You are not enrolled in any courses yet.</p>
                                        </div>
                                    )}
                                </ListGroup>
                            </>
                        ) : (
                            <MyGrades studentId={student.id} />
                        )}
                    </div>
                </Col>

                {activeTab === 'courses' && (
                    <Col lg={4}>
                        <div className="glass-card-react p-4 rounded-4 shadow-sm border-0 h-100">
                            <h4 className="fw-bold mb-4 text-dark"><i className="bi bi-lightning-charge me-2 text-primary"></i>Quick Actions</h4>
                            <div className="d-grid gap-3">
                                <Link to="/courses" className="btn btn-outline-primary rounded-pill py-2 border-2 d-flex align-items-center justify-content-center">
                                    <i className="bi bi-search me-2"></i> Browse Courses
                                </Link>
                                <Link to="/enroll" className="btn btn-outline-primary rounded-pill py-2 border-2 d-flex align-items-center justify-content-center">
                                    <i className="bi bi-plus-circle me-2"></i> Enroll in New Course
                                </Link>
                                <div className="p-4 bg-light bg-opacity-50 rounded-4 mt-3">
                                    <div className="small fw-bold text-muted text-uppercase mb-2">Academic Tip</div>
                                    <p className="small text-muted mb-0 italic">"Consistent attendance is the key to mastering your courses. Keep pushing forward!"</p>
                                </div>
                            </div>
                        </div>
                    </Col>
                )}
            </Row>
        </div>
    );
};

export default StudentDashboard;
