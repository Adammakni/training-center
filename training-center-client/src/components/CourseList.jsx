import React, { useState, useEffect } from 'react';
import { courseService } from '../services/api';
import { Card, Button, Row, Col, Spinner, Badge } from 'react-bootstrap';

const CourseList = () => {
    const [courses, setCourses] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        courseService.getAll()
            .then(response => {
                console.log('Courses API response:', response.data);
                if (Array.isArray(response.data)) {
                    setCourses(response.data);
                } else {
                    console.error('Expected array but got:', typeof response.data);
                    setCourses([]);
                    setError('Unexpected data format from server.');
                }
                setLoading(false);
            })
            .catch(err => {
                console.error('Course fetch error:', err);
                setError('Failed to fetch courses. Is the backend running?');
                setLoading(false);
            });
    }, []);

    if (loading) return <div className="text-center mt-5"><Spinner animation="border" variant="primary" /></div>;
    if (error) return <div className="alert alert-danger mt-3">{error}</div>;

    if (!Array.isArray(courses) || courses.length === 0) {
        return <div className="container mt-4"><h2 className="mb-4">Explore Our Courses</h2><p>No courses available at the moment.</p></div>;
    }

    return (
        <div className="container mt-4">
            <h2 className="mb-4">Explore Our Courses</h2>
            <Row xs={1} md={2} lg={3} className="g-4">
                {courses.map(course => (
                    <Col key={course.id}>
                        <Card className="h-100 shadow-sm border-0 glass-card-react">
                            <Card.Body>
                                <div className="d-flex justify-content-between align-items-start mb-2">
                                    <Badge bg="primary">{course.code}</Badge>
                                    <small className="text-muted">{course.creditHours} Credits</small>
                                </div>
                                <Card.Title className="h5 fw-bold">{course.title}</Card.Title>
                                <Card.Text className="text-muted small">
                                    {course.description || 'No description available for this course.'}
                                </Card.Text>
                                <div className="mt-auto">
                                    <hr />
                                    <div className="d-flex align-items-center mb-3">
                                        <div className="avatar-sm bg-light rounded-circle text-center me-2" style={{ width: '32px', height: '32px', lineHeight: '32px' }}>
                                            <i className="bi bi-person-badge"></i>
                                        </div>
                                        <small className="fw-medium">{course.trainer?.fullName || 'TBA'}</small>
                                    </div>
                                    <Button variant="outline-primary" className="w-100 rounded-pill">View Details</Button>
                                </div>
                            </Card.Body>
                        </Card>
                    </Col>
                ))}
            </Row>
        </div>
    );
};

export default CourseList;
