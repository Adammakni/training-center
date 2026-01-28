import React, { useState } from 'react';
import { authService } from '../services/api';
import { Form, Button, Card, Alert, Spinner } from 'react-bootstrap';
import { useNavigate, useLocation, Link } from 'react-router-dom';

const Login = ({ onLogin }) => {
    const [credentials, setCredentials] = useState({ username: '', password: '' });
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const navigate = useNavigate();
    const location = useLocation();

    const handleChange = (e) => {
        setCredentials({ ...credentials, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError(null);
        try {
            const res = await authService.login(credentials.username, credentials.password);
            const user = res.data;
            localStorage.setItem('currentStudent', JSON.stringify(user));
            if (onLogin) onLogin(user);
            navigate('/portal');
        } catch (err) {
            setError(err.response?.data?.message || 'Invalid username or password.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="container mt-5">
            <div className="row justify-content-center">
                <div className="col-md-5">
                    <div className="glass-card-react p-5 rounded-5 shadow-lg border-0">
                        <div className="text-center mb-4">
                            <div className="bg-primary text-white rounded-circle d-inline-flex align-items-center justify-content-center mb-3 shadow" style={{ width: '64px', height: '64px' }}>
                                <i className="bi bi-shield-lock fs-2"></i>
                            </div>
                            <h2 className="fw-bold">Student Signature</h2>
                            <p className="text-muted small">Sign in to your academic dashboard</p>
                        </div>

                        {location.state?.message && <Alert variant="success" className="rounded-4 small">{location.state.message}</Alert>}
                        {error && <Alert variant="danger" className="rounded-4 small">{error}</Alert>}

                        <Form onSubmit={handleSubmit}>
                            <Form.Group className="mb-3">
                                <Form.Label className="small fw-bold">Username</Form.Label>
                                <Form.Control
                                    name="username"
                                    required
                                    className="rounded-pill px-3 border-0 bg-light"
                                    onChange={handleChange}
                                    placeholder="your_username"
                                />
                            </Form.Group>

                            <Form.Group className="mb-4">
                                <Form.Label className="small fw-bold">Password</Form.Label>
                                <Form.Control
                                    type="password"
                                    name="password"
                                    required
                                    className="rounded-pill px-3 border-0 bg-light"
                                    onChange={handleChange}
                                    placeholder="••••••••"
                                />
                            </Form.Group>

                            <Button type="submit" variant="primary" className="btn-lg w-100 rounded-pill shadow mb-4" disabled={loading}>
                                {loading && <Spinner size="sm" className="me-2" />}
                                Access Portal
                            </Button>

                            <div className="text-center small">
                                <span className="text-muted">New student? </span>
                                <Link to="/register" className="fw-bold text-decoration-none">Create Account</Link>
                            </div>
                        </Form>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Login;
