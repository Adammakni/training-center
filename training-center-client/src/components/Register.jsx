import React, { useState, useEffect } from 'react';
import { authService, specialityService } from '../services/api';
import { Form, Button, Row, Col, Card, Alert, Spinner } from 'react-bootstrap';
import { useNavigate, Link } from 'react-router-dom';

const Register = () => {
    const [formData, setFormData] = useState({
        username: '',
        password: '',
        email: '',
        firstName: '',
        lastName: '',
        specialityId: ''
    });
    const [specialities, setSpecialities] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const navigate = useNavigate();

    useEffect(() => {
        specialityService.getAll()
            .then(res => {
                if (Array.isArray(res.data)) {
                    setSpecialities(res.data);
                } else {
                    console.error('Specialities data is not an array:', res.data);
                    setSpecialities([]);
                }
            })
            .catch(err => {
                console.error('Failed to fetch specialities:', err);
                setSpecialities([]);
            });
    }, []);

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError(null);
        try {
            await authService.register(formData);
            navigate('/login', { state: { message: 'Registration successful! Please login.' } });
        } catch (err) {
            setError(err.response?.data?.message || 'Registration failed. Check your details.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="container mt-5">
            <div className="row justify-content-center">
                <div className="col-lg-8 col-xl-6">
                    <div className="glass-card-react p-4 p-md-5 rounded-5 shadow-lg border-0">
                        <div className="text-center mb-4">
                            <div className="bg-primary text-white rounded-circle d-inline-flex align-items-center justify-content-center mb-3 shadow" style={{ width: '64px', height: '64px' }}>
                                <i className="bi bi-person-plus fs-2"></i>
                            </div>
                            <h2 className="fw-bold">Join the Academy</h2>
                            <p className="text-muted small">Create your student account to start learning</p>
                        </div>

                        {error && <Alert variant="danger" className="rounded-4">{error}</Alert>}

                        <Form onSubmit={handleSubmit}>
                            <h6 className="text-uppercase text-primary fw-bold small mb-3 border-bottom pb-2">Account Security</h6>
                            <Row>
                                <Col md={6}>
                                    <Form.Group className="mb-3">
                                        <Form.Label className="small fw-bold">Username</Form.Label>
                                        <Form.Control
                                            name="username"
                                            required
                                            className="rounded-pill px-3"
                                            onChange={handleChange}
                                            placeholder="jdoe2026"
                                        />
                                    </Form.Group>
                                </Col>
                                <Col md={6}>
                                    <Form.Group className="mb-3">
                                        <Form.Label className="small fw-bold">Password</Form.Label>
                                        <Form.Control
                                            type="password"
                                            name="password"
                                            required
                                            className="rounded-pill px-3"
                                            onChange={handleChange}
                                            placeholder="••••••••"
                                        />
                                    </Form.Group>
                                </Col>
                            </Row>

                            <h6 className="text-uppercase text-primary fw-bold small mb-3 border-bottom pb-2 mt-3">Personal Profile</h6>
                            <Row>
                                <Col md={6}>
                                    <Form.Group className="mb-3">
                                        <Form.Label className="small fw-bold">First Name</Form.Label>
                                        <Form.Control
                                            name="firstName"
                                            required
                                            className="rounded-pill px-3"
                                            onChange={handleChange}
                                            placeholder="John"
                                        />
                                    </Form.Group>
                                </Col>
                                <Col md={6}>
                                    <Form.Group className="mb-3">
                                        <Form.Label className="small fw-bold">Last Name</Form.Label>
                                        <Form.Control
                                            name="lastName"
                                            required
                                            className="rounded-pill px-3"
                                            onChange={handleChange}
                                            placeholder="Doe"
                                        />
                                    </Form.Group>
                                </Col>
                            </Row>

                            <Form.Group className="mb-3">
                                <Form.Label className="small fw-bold">Email Address</Form.Label>
                                <Form.Control
                                    type="email"
                                    name="email"
                                    required
                                    className="rounded-pill px-3"
                                    onChange={handleChange}
                                    placeholder="john.doe@example.com"
                                />
                            </Form.Group>

                            <Form.Group className="mb-4">
                                <Form.Label className="small fw-bold">Academic Path (Speciality)</Form.Label>
                                <Form.Select
                                    name="specialityId"
                                    required
                                    className="rounded-pill px-3"
                                    onChange={handleChange}
                                >
                                    <option value="">-- Choose your speciality --</option>
                                    {specialities.map(s => <option key={s.id} value={s.id}>{s.name} ({s.code})</option>)}
                                    console.log(specialities);
                                </Form.Select>
                            </Form.Group>

                            <Button type="submit" variant="primary" className="btn-lg w-100 rounded-pill shadow mb-3" disabled={loading}>
                                {loading && <Spinner size="sm" className="me-2" />}
                                Complete Registration
                            </Button>

                            <div className="text-center small">
                                <span className="text-muted">Already have an account? </span>
                                <Link to="/login" className="fw-bold text-decoration-none">Sign In</Link>
                            </div>
                        </Form>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Register;
