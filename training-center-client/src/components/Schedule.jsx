import React, { useState, useEffect } from 'react';
import { scheduleService } from '../services/api';
import { Row, Col, Card, Badge, Spinner, Alert } from 'react-bootstrap';

const Schedule = () => {
    const [sessions, setSessions] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        scheduleService.getMine()
            .then(res => {
                setSessions(res.data);
            })
            .catch(err => {
                console.error('Failed to fetch schedule:', err);
                setError('Could not load your timetable. Please try again later.');
            })
            .finally(() => setLoading(false));
    }, []);

    const days = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];

    // Group sessions by day
    const getSessionsForDay = (dayName) => {
        return sessions.filter(s => {
            const date = new Date(s.startTime);
            const day = date.toLocaleDateString('en-US', { weekday: 'long' });
            return day === dayName;
        }).sort((a, b) => a.startTime.localeCompare(b.startTime));
    };

    const formatTime = (isoString) => {
        const date = new Date(isoString);
        return date.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit', hour12: false });
    };

    if (loading) return <div className="text-center mt-5 py-5"><Spinner animation="border" variant="primary" /></div>;

    return (
        <div className="container mt-4 animate__animated animate__fadeIn">
            <div className="glass-card-react p-4 mb-5 rounded-4 shadow-sm border-0 bg-primary-gradient text-white">
                <div className="d-flex align-items-center">
                    <div className="bg-white bg-opacity-20 p-3 rounded-circle me-3">
                        <i className="bi bi-calendar3 fs-2"></i>
                    </div>
                    <div>
                        <h2 className="fw-bold mb-0">Academic Schedule</h2>
                        <p className="mb-0 opacity-75">Your weekly course sessions and room assignments</p>
                    </div>
                </div>
            </div>

            {error && <Alert variant="danger" className="rounded-4">{error}</Alert>}

            {sessions.length === 0 && !error ? (
                <div className="text-center py-5 glass-card-react rounded-4">
                    <i className="bi bi-calendar-x fs-1 opacity-25 mb-3 d-block"></i>
                    <h5 className="text-muted">No sessions scheduled for your enrolled courses yet.</h5>
                </div>
            ) : (
                <Row className="g-4">
                    {days.map(day => {
                        const daySessions = getSessionsForDay(day);
                        return (
                            <Col key={day} lg={4} md={6}>
                                <Card className="border-0 shadow-sm rounded-4 h-100 overflow-hidden">
                                    <div className="bg-light p-3 border-bottom d-flex justify-content-between align-items-center">
                                        <h5 className="fw-bold mb-0 text-dark">{day}</h5>
                                        <Badge bg="primary" pill>{daySessions.length} sessions</Badge>
                                    </div>
                                    <Card.Body className="p-0">
                                        {daySessions.length > 0 ? (
                                            <div className="list-group list-group-flush">
                                                {daySessions.map(s => (
                                                    <div key={s.id} className="list-group-item p-3 border-0 border-bottom">
                                                        <div className="d-flex justify-content-between mb-2">
                                                            <span className="badge bg-soft-primary text-primary rounded-pill small">
                                                                <i className="bi bi-clock me-1"></i>
                                                                {formatTime(s.startTime)} - {formatTime(s.endTime)}
                                                            </span>
                                                            <span className="small text-muted fw-bold">Room {s.room}</span>
                                                        </div>
                                                        <h6 className="fw-bold mb-1">{s.course?.title}</h6>
                                                        <p className="small text-muted mb-0 italic">
                                                            <i className="bi bi-info-circle me-1"></i>
                                                            {s.topic || 'General Lecture'}
                                                        </p>
                                                    </div>
                                                ))}
                                            </div>
                                        ) : (
                                            <div className="p-4 text-center text-muted small italic">
                                                No sessions today
                                            </div>
                                        )}
                                    </Card.Body>
                                </Card>
                            </Col>
                        );
                    })}
                </Row>
            )}
        </div>
    );
};

export default Schedule;
